<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <div class="stats-cards">
      <div class="stat-card" v-for="stat in statsCards" :key="stat.title">
        <div class="stat-icon" :style="{ background: stat.gradient }">
          <el-icon><component :is="stat.icon" /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stat.value }}</div>
          <div class="stat-title">{{ stat.title }}</div>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="charts-row">
      <div class="chart-card">
        <div class="card-header">
          <h3>播放趋势</h3>
          <el-radio-group v-model="trendDays" size="small" @change="loadPlayTrend">
            <el-radio-button :value="7">7天</el-radio-button>
            <el-radio-button :value="14">14天</el-radio-button>
            <el-radio-button :value="30">30天</el-radio-button>
          </el-radio-group>
        </div>
        <div ref="playTrendChart" class="chart"></div>
      </div>
      
      <div class="chart-card">
        <div class="card-header">
          <h3>用户增长</h3>
        </div>
        <div ref="userGrowthChart" class="chart"></div>
      </div>
    </div>

    <!-- 排行榜 -->
    <div class="rankings-row">
      <div class="ranking-card">
        <div class="card-header">
          <h3>🔥 热门歌曲 TOP 10</h3>
        </div>
        <div class="ranking-list">
          <div 
            v-for="(song, index) in topSongs" 
            :key="song.id"
            class="ranking-item"
          >
            <div class="rank" :class="{ top3: index < 3 }">{{ index + 1 }}</div>
            <img :src="song.cover || '/default-cover.png'" class="cover" />
            <div class="info">
              <div class="title">{{ song.title }}</div>
              <div class="artist">{{ song.artistName || '未知歌手' }}</div>
            </div>
            <div class="play-count">
              <el-icon><Headset /></el-icon>
              {{ formatNumber(song.playCount) }}
            </div>
          </div>
          <el-empty v-if="topSongs.length === 0" description="暂无数据" :image-size="60" />
        </div>
      </div>
      
      <div class="ranking-card">
        <div class="card-header">
          <h3>⭐ 热门歌手 TOP 10</h3>
        </div>
        <div class="ranking-list">
          <div 
            v-for="(artist, index) in topArtists" 
            :key="artist.id"
            class="ranking-item"
          >
            <div class="rank" :class="{ top3: index < 3 }">{{ index + 1 }}</div>
            <el-avatar :size="40" class="avatar">
              {{ artist.name?.charAt(0) }}
            </el-avatar>
            <div class="info">
              <div class="title">{{ artist.name }}</div>
              <div class="artist">{{ artist.songCount || 0 }} 首歌曲</div>
            </div>
            <div class="play-count">
              <el-icon><Headset /></el-icon>
              {{ formatNumber(artist.totalPlays) }}
            </div>
          </div>
          <el-empty v-if="topArtists.length === 0" description="暂无数据" :image-size="60" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, computed } from 'vue'
import * as echarts from 'echarts'
import { getStatsOverview, getTopSongs, getTopArtists, getRecentUsers, getPlayTrend } from '../api'

const overview = ref({})
const topSongs = ref([])
const topArtists = ref([])
const trendDays = ref(7)

const playTrendChart = ref(null)
const userGrowthChart = ref(null)
let playTrendInstance = null
let userGrowthInstance = null

const statsCards = computed(() => [
  { title: '总用户数', value: overview.value.totalUsers || 0, icon: 'User', gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  { title: '总歌曲数', value: overview.value.totalSongs || 0, icon: 'Headset', gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
  { title: '总歌手数', value: overview.value.totalArtists || 0, icon: 'Star', gradient: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
  { title: '总播放量', value: formatNumber(overview.value.totalPlays || 0), icon: 'VideoPlay', gradient: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' },
  { title: '总专辑数', value: overview.value.totalAlbums || 0, icon: 'Collection', gradient: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)' },
  { title: '总歌单数', value: overview.value.totalPlaylists || 0, icon: 'FolderOpened', gradient: 'linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)' },
])

const formatNumber = (num) => {
  if (!num) return '0'
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + '万'
  }
  return num.toString()
}

const loadData = async () => {
  try {
    const [overviewRes, songsRes, artistsRes] = await Promise.all([
      getStatsOverview(),
      getTopSongs(10),
      getTopArtists(10)
    ])
    overview.value = overviewRes
    topSongs.value = songsRes
    topArtists.value = artistsRes
  } catch (e) {
    console.error(e)
  }
}

const loadPlayTrend = async () => {
  try {
    const data = await getPlayTrend(trendDays.value)
    renderPlayTrendChart(data)
  } catch (e) {
    console.error(e)
  }
}

const loadUserGrowth = async () => {
  try {
    const data = await getRecentUsers(14)
    renderUserGrowthChart(data)
  } catch (e) {
    console.error(e)
  }
}

const renderPlayTrendChart = (data) => {
  if (!playTrendInstance) {
    playTrendInstance = echarts.init(playTrendChart.value)
  }
  
  const option = {
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '10%', containLabel: true },
    xAxis: {
      type: 'category',
      data: data.map(d => d.date),
      axisLine: { lineStyle: { color: '#e0e0e0' } },
      axisLabel: { color: '#888' }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisLabel: { color: '#888' },
      splitLine: { lineStyle: { color: '#f0f0f0' } }
    },
    series: [{
      data: data.map(d => d.count),
      type: 'line',
      smooth: true,
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(29, 185, 84, 0.3)' },
          { offset: 1, color: 'rgba(29, 185, 84, 0.02)' }
        ])
      },
      lineStyle: { color: '#1DB954', width: 3 },
      itemStyle: { color: '#1DB954' }
    }]
  }
  playTrendInstance.setOption(option)
}

const renderUserGrowthChart = (data) => {
  if (!userGrowthInstance) {
    userGrowthInstance = echarts.init(userGrowthChart.value)
  }
  
  const option = {
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '10%', containLabel: true },
    xAxis: {
      type: 'category',
      data: data.map(d => d.date),
      axisLine: { lineStyle: { color: '#e0e0e0' } },
      axisLabel: { color: '#888' }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisLabel: { color: '#888' },
      splitLine: { lineStyle: { color: '#f0f0f0' } }
    },
    series: [{
      data: data.map(d => d.count),
      type: 'bar',
      barWidth: '60%',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#1DB954' },
          { offset: 1, color: '#1ed760' }
        ]),
        borderRadius: [4, 4, 0, 0]
      }
    }]
  }
  userGrowthInstance.setOption(option)
}

onMounted(async () => {
  await loadData()
  await nextTick()
  loadPlayTrend()
  loadUserGrowth()
  
  window.addEventListener('resize', () => {
    playTrendInstance?.resize()
    userGrowthInstance?.resize()
  })
})
</script>

<style lang="scss" scoped>
.dashboard {
  padding: 0;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  transition: all 0.3s;
  
  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 25px rgba(0, 0, 0, 0.08);
  }
  
  .stat-icon {
    width: 56px;
    height: 56px;
    border-radius: 14px;
    display: flex;
    align-items: center;
    justify-content: center;
    
    .el-icon {
      font-size: 26px;
      color: #fff;
    }
  }
  
  .stat-info {
    .stat-value {
      font-size: 28px;
      font-weight: 700;
      color: #1a1a2e;
    }
    
    .stat-title {
      font-size: 13px;
      color: #888;
      margin-top: 4px;
    }
  }
}

.charts-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: 24px;
}

.chart-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    
    h3 {
      font-size: 16px;
      font-weight: 600;
      color: #1a1a2e;
      margin: 0;
    }
  }
  
  .chart {
    height: 280px;
  }
}

.rankings-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.ranking-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  
  .card-header {
    margin-bottom: 16px;
    
    h3 {
      font-size: 16px;
      font-weight: 600;
      color: #1a1a2e;
      margin: 0;
    }
  }
}

.ranking-list {
  .ranking-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px 0;
    border-bottom: 1px solid #f0f0f0;
    
    &:last-child {
      border-bottom: none;
    }
    
    .rank {
      width: 28px;
      height: 28px;
      border-radius: 8px;
      background: #f5f5f5;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 13px;
      font-weight: 600;
      color: #888;
      
      &.top3 {
        background: linear-gradient(135deg, #1DB954 0%, #1ed760 100%);
        color: #fff;
      }
    }
    
    .cover {
      width: 44px;
      height: 44px;
      border-radius: 8px;
      object-fit: cover;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    }
    
    .avatar {
      background: linear-gradient(135deg, #1DB954 0%, #1ed760 100%);
      color: #fff;
      font-weight: 600;
    }
    
    .info {
      flex: 1;
      min-width: 0;
      
      .title {
        font-size: 14px;
        font-weight: 500;
        color: #333;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }
      
      .artist {
        font-size: 12px;
        color: #888;
        margin-top: 2px;
      }
    }
    
    .play-count {
      display: flex;
      align-items: center;
      gap: 4px;
      font-size: 13px;
      color: #888;
      
      .el-icon {
        font-size: 14px;
        color: #1DB954;
      }
    }
  }
}

@media (max-width: 1400px) {
  .stats-cards {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 1000px) {
  .stats-cards {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .charts-row, .rankings-row {
    grid-template-columns: 1fr;
  }
}
</style>

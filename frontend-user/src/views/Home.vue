<template>
  <div class="home">
    <!-- Hero Banner -->
    <div class="hero-banner">
      <div class="hero-bg">
        <div class="gradient-orb orb-1"></div>
        <div class="gradient-orb orb-2"></div>
        <div class="gradient-orb orb-3"></div>
      </div>
      <div class="hero-content">
        <div class="hero-text">
          <span class="hero-tag">🎧 发现新音乐</span>
          <h1>探索无限音乐世界</h1>
          <p>数百万首歌曲，等你来发现</p>
        </div>
        <div class="hero-visual">
          <div class="floating-cards">
            <div class="float-card card-1">
              <el-icon><Headset /></el-icon>
            </div>
            <div class="float-card card-2">
              <el-icon><Star /></el-icon>
            </div>
            <div class="float-card card-3">
              <el-icon><VideoPlay /></el-icon>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Quick Actions -->
    <div class="quick-actions">
      <div 
        class="action-card" 
        v-for="action in quickActions" 
        :key="action.title"
        @click="handleAction(action.action)"
      >
        <div class="action-icon" :style="{ background: action.gradient }">
          <el-icon><component :is="action.icon" /></el-icon>
        </div>
        <div class="action-info">
          <span class="action-title">{{ action.title }}</span>
          <span class="action-desc">{{ action.desc }}</span>
        </div>
      </div>
    </div>

    <!-- Song List Section -->
    <div class="section">
      <div class="section-header">
        <div class="section-title">
          <h2>全部歌曲</h2>
          <span class="song-count">共 {{ total }} 首</span>
        </div>
      </div>
      
      <div class="loading-state" v-if="loading">
        <el-icon class="is-loading"><Loading /></el-icon>
        <span>加载中...</span>
      </div>
      
      <SongList v-else :songs="songs" @refresh="loadSongs" @needLogin="showLoginDialog" />
      
      <div class="pagination" v-if="total > pageSize">
        <el-pagination
          v-model:current-page="page"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          @current-change="loadSongs"
          background
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getSongs } from '../api'
import { usePlayerStore } from '../stores/player'
import { useUserStore } from '../stores/user'
import SongList from '../components/SongList.vue'
import { Discount, Clock, TrendCharts, Star, Loading } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const playerStore = usePlayerStore()
const userStore = useUserStore()

const songs = ref([])
const page = ref(1)
const pageSize = ref(20)
const total = ref(0)
const loading = ref(false)

const quickActions = [
  { title: '专辑', desc: '精选专辑', icon: 'Discount', gradient: 'linear-gradient(135deg, #ff6b6b 0%, #ee5a5a 100%)', action: 'albums' },
  { title: '最新上架', desc: '新鲜出炉', icon: 'Clock', gradient: 'linear-gradient(135deg, #feca57 0%, #f9a826 100%)', action: 'latest' },
  { title: '热门推荐', desc: '大家都在听', icon: 'TrendCharts', gradient: 'linear-gradient(135deg, #48dbfb 0%, #0abde3 100%)', action: 'hot' },
  { title: '我的收藏', desc: '私人歌单', icon: 'Star', gradient: 'linear-gradient(135deg, #ff9ff3 0%, #f368e0 100%)', action: 'favorites' },
]

const loadSongs = async () => {
  loading.value = true
  try {
    const keyword = route.query.keyword || ''
    const res = await getSongs({ page: page.value, size: pageSize.value, keyword })
    songs.value = res.records
    total.value = res.total
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleAction = async (action) => {
  if (action === 'albums') {
    router.push('/albums')
  } else if (action === 'latest') {
    router.push('/latest')
  } else if (action === 'hot') {
    router.push('/hot')
  } else if (action === 'favorites') {
    if (!userStore.isLoggedIn) {
      showLoginDialog()
      return
    }
    router.push('/favorites')
  }
}

const showLoginDialog = () => {
  window.dispatchEvent(new CustomEvent('showLogin'))
}

watch(() => route.query.keyword, () => {
  page.value = 1
  loadSongs()
})

onMounted(() => {
  loadSongs()
})
</script>

<style lang="scss" scoped>
.home {
  padding-bottom: 32px;
}

.hero-banner {
  position: relative;
  height: 280px;
  border-radius: 24px;
  overflow: hidden;
  margin-bottom: 32px;
  
  .hero-bg {
    position: absolute;
    inset: 0;
    background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
    
    .gradient-orb {
      position: absolute;
      border-radius: 50%;
      filter: blur(60px);
      opacity: 0.6;
    }
    
    .orb-1 {
      width: 300px;
      height: 300px;
      background: #ff6b6b;
      top: -100px;
      right: 10%;
      animation: float 8s ease-in-out infinite;
    }
    
    .orb-2 {
      width: 200px;
      height: 200px;
      background: #feca57;
      bottom: -50px;
      right: 30%;
      animation: float 6s ease-in-out infinite reverse;
    }
    
    .orb-3 {
      width: 150px;
      height: 150px;
      background: #48dbfb;
      top: 50%;
      left: 10%;
      animation: float 10s ease-in-out infinite;
    }
  }
  
  .hero-content {
    position: relative;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 48px;
  }
  
  .hero-text {
    .hero-tag {
      display: inline-block;
      padding: 8px 16px;
      background: rgba(255, 255, 255, 0.1);
      border-radius: 20px;
      font-size: 13px;
      color: rgba(255, 255, 255, 0.9);
      margin-bottom: 16px;
      backdrop-filter: blur(10px);
    }
    
    h1 {
      font-size: 42px;
      font-weight: 800;
      color: #fff;
      margin: 0 0 12px;
      letter-spacing: -1px;
    }
    
    p {
      font-size: 16px;
      color: rgba(255, 255, 255, 0.6);
      margin: 0;
    }
  }
  
  .hero-visual {
    .floating-cards {
      position: relative;
      width: 200px;
      height: 200px;
      
      .float-card {
        position: absolute;
        width: 64px;
        height: 64px;
        border-radius: 16px;
        display: flex;
        align-items: center;
        justify-content: center;
        box-shadow: 0 10px 30px rgba(0, 0, 0, 0.3);
        
        .el-icon {
          font-size: 28px;
          color: #fff;
        }
        
        &.card-1 {
          background: linear-gradient(135deg, #ff6b6b 0%, #ee5a5a 100%);
          top: 20px;
          left: 0;
          animation: floatCard 4s ease-in-out infinite;
        }
        
        &.card-2 {
          background: linear-gradient(135deg, #feca57 0%, #f9a826 100%);
          top: 60px;
          right: 20px;
          animation: floatCard 5s ease-in-out infinite 0.5s;
        }
        
        &.card-3 {
          background: linear-gradient(135deg, #48dbfb 0%, #0abde3 100%);
          bottom: 20px;
          left: 40px;
          animation: floatCard 6s ease-in-out infinite 1s;
        }
      }
    }
  }
}

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-20px) rotate(3deg); }
}

@keyframes floatCard {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-15px); }
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 40px;
  
  .action-card {
    display: flex;
    align-items: center;
    gap: 14px;
    padding: 18px 20px;
    background: rgba(255, 255, 255, 0.04);
    border-radius: 16px;
    cursor: pointer;
    transition: all 0.3s ease;
    border: 1px solid transparent;
    
    &:hover {
      background: rgba(255, 255, 255, 0.08);
      border-color: rgba(255, 255, 255, 0.08);
      transform: translateY(-2px);
    }
    
    &:active {
      transform: translateY(0);
    }
    
    .action-icon {
      width: 48px;
      height: 48px;
      border-radius: 14px;
      display: flex;
      align-items: center;
      justify-content: center;
      flex-shrink: 0;
      
      .el-icon {
        font-size: 22px;
        color: #fff;
      }
    }
    
    .action-info {
      display: flex;
      flex-direction: column;
      
      .action-title {
        font-size: 14px;
        font-weight: 600;
        color: #fff;
      }
      
      .action-desc {
        font-size: 12px;
        color: rgba(255, 255, 255, 0.45);
        margin-top: 2px;
      }
    }
  }
}

.section {
  margin-bottom: 32px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  
  .section-title {
    display: flex;
    align-items: baseline;
    gap: 12px;
    
    h2 {
      font-size: 24px;
      font-weight: 700;
      color: #fff;
      margin: 0;
    }
    
    .song-count {
      font-size: 13px;
      color: rgba(255, 255, 255, 0.4);
    }
  }
}

.loading-state {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 60px 0;
  color: rgba(255, 255, 255, 0.5);
  
  .el-icon {
    font-size: 24px;
  }
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 32px;
  
  :deep(.el-pagination) {
    --el-pagination-bg-color: rgba(255, 255, 255, 0.06);
    --el-pagination-button-bg-color: rgba(255, 255, 255, 0.06);
    --el-pagination-hover-color: #ff6b6b;
    
    .el-pager li {
      background: rgba(255, 255, 255, 0.06);
      color: rgba(255, 255, 255, 0.6);
      border-radius: 8px;
      
      &.is-active {
        background: linear-gradient(135deg, #ff6b6b 0%, #feca57 100%);
        color: #fff;
      }
    }
    
    .btn-prev, .btn-next {
      background: rgba(255, 255, 255, 0.06);
      color: rgba(255, 255, 255, 0.6);
      border-radius: 8px;
    }
  }
}
</style>

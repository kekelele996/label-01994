<template>
  <div class="latest-page">
    <div class="header">
      <div class="cover-wrapper">
        <div class="cover gradient-cover">
          <el-icon :size="72"><Clock /></el-icon>
        </div>
        <div class="cover-glow"></div>
      </div>
      <div class="info">
        <span class="type-badge">新歌</span>
        <h1 class="name">最新上架</h1>
        <p class="description">新鲜出炉的音乐，第一时间聆听</p>
        <div class="meta">
          <span class="count">{{ total }} 首歌曲</span>
        </div>
      </div>
    </div>
    
    <div class="song-section" v-if="songs.length > 0">
      <SongList :songs="songs" @refresh="loadSongs" @needLogin="showLoginDialog" />
    </div>
    
    <div class="loading-state" v-if="loading">
      <el-icon class="is-loading"><Loading /></el-icon>
      <span>加载中...</span>
    </div>
    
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
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getSongs } from '../api'
import SongList from '../components/SongList.vue'
import { Clock, Loading } from '@element-plus/icons-vue'

const songs = ref([])
const page = ref(1)
const pageSize = ref(20)
const total = ref(0)
const loading = ref(false)

const loadSongs = async () => {
  loading.value = true
  try {
    const res = await getSongs({ page: page.value, size: pageSize.value, sort: 'latest' })
    songs.value = res.records
    total.value = res.total
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const showLoginDialog = () => {
  window.dispatchEvent(new CustomEvent('showLogin'))
}

onMounted(() => {
  loadSongs()
})
</script>

<style lang="scss" scoped>
.latest-page {
  padding-bottom: 32px;
}

.header {
  display: flex;
  gap: 32px;
  margin-bottom: 40px;
  padding: 40px;
  background: linear-gradient(180deg, rgba(254, 202, 87, 0.15) 0%, transparent 100%);
  border-radius: 24px;
  
  .cover-wrapper {
    position: relative;
    flex-shrink: 0;
    
    .cover {
      width: 220px;
      height: 220px;
      border-radius: 16px;
      position: relative;
      z-index: 1;
      
      &.gradient-cover {
        background: linear-gradient(135deg, #feca57 0%, #f9a826 50%, #ff9f43 100%);
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
        box-shadow: 0 20px 50px rgba(254, 202, 87, 0.4);
      }
    }
    
    .cover-glow {
      position: absolute;
      inset: 20px;
      background: linear-gradient(135deg, #feca57 0%, #f9a826 100%);
      filter: blur(40px);
      opacity: 0.5;
      z-index: 0;
    }
  }
  
  .info {
    display: flex;
    flex-direction: column;
    justify-content: center;
    
    .type-badge {
      display: inline-block;
      padding: 6px 14px;
      background: rgba(254, 202, 87, 0.2);
      border-radius: 20px;
      font-size: 12px;
      font-weight: 600;
      color: #feca57;
      width: fit-content;
      margin-bottom: 16px;
    }
    
    .name {
      font-size: 48px;
      font-weight: 800;
      color: #fff;
      margin: 0 0 8px;
      letter-spacing: -1px;
    }
    
    .description {
      font-size: 15px;
      color: rgba(255, 255, 255, 0.6);
      margin: 0 0 16px;
    }
    
    .meta {
      font-size: 14px;
      color: rgba(255, 255, 255, 0.5);
    }
  }
}

.song-section {
  margin-top: 16px;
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
    --el-pagination-hover-color: #feca57;
    
    .el-pager li {
      background: rgba(255, 255, 255, 0.06);
      color: rgba(255, 255, 255, 0.6);
      border-radius: 8px;
      
      &.is-active {
        background: linear-gradient(135deg, #feca57 0%, #f9a826 100%);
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

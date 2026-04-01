<template>
  <div class="favorites-page">
    <div class="header">
      <div class="cover-wrapper">
        <div class="cover gradient-cover">
          <el-icon :size="72"><StarFilled /></el-icon>
        </div>
        <div class="cover-glow"></div>
      </div>
      <div class="info">
        <span class="type-badge">收藏</span>
        <h1 class="name">我喜欢的音乐</h1>
        <p class="description">你收藏的所有歌曲都在这里</p>
        <div class="meta">
          <span class="count">{{ total }} 首歌曲</span>
        </div>
        <div class="actions">
          <el-button type="primary" round size="large" @click="playAll" :disabled="songs.length === 0">
            <el-icon><VideoPlay /></el-icon>
            播放全部
          </el-button>
          <el-button round size="large" @click="shufflePlay" :disabled="songs.length === 0">
            <el-icon><Refresh /></el-icon>
            随机播放
          </el-button>
        </div>
      </div>
    </div>
    
    <div class="song-section" v-if="songs.length > 0">
      <SongList :songs="songs" @refresh="loadFavorites" />
    </div>
    
    <div class="empty-state" v-else-if="!loading">
      <div class="empty-icon">
        <el-icon><Star /></el-icon>
      </div>
      <h3>还没有收藏</h3>
      <p>点击歌曲旁边的 ❤️ 来收藏喜欢的音乐</p>
    </div>
    
    <div class="pagination" v-if="total > pageSize">
      <el-pagination
        v-model:current-page="page"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next"
        @current-change="loadFavorites"
        background
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getFavorites } from '../api'
import { usePlayerStore } from '../stores/player'
import SongList from '../components/SongList.vue'

const playerStore = usePlayerStore()

const songs = ref([])
const page = ref(1)
const pageSize = ref(50)
const total = ref(0)
const loading = ref(true)

const loadFavorites = async () => {
  loading.value = true
  try {
    const res = await getFavorites({ page: page.value, size: pageSize.value })
    songs.value = res.records
    total.value = res.total
  } catch (e) {
    // handled
  } finally {
    loading.value = false
  }
}

const playAll = () => {
  if (songs.value.length > 0) {
    playerStore.setPlaylist(songs.value, 0)
    playerStore.playSong(songs.value[0])
  }
}

const shufflePlay = () => {
  if (songs.value.length > 0) {
    const shuffled = [...songs.value].sort(() => Math.random() - 0.5)
    playerStore.setPlaylist(shuffled, 0)
    playerStore.playSong(shuffled[0])
  }
}

onMounted(() => {
  loadFavorites()
})
</script>

<style lang="scss" scoped>
.favorites-page {
  padding-bottom: 32px;
}

.header {
  display: flex;
  gap: 32px;
  margin-bottom: 40px;
  padding: 40px;
  background: linear-gradient(180deg, rgba(255, 107, 107, 0.15) 0%, transparent 100%);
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
        background: linear-gradient(135deg, #ff6b6b 0%, #feca57 50%, #ff9ff3 100%);
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
        box-shadow: 0 20px 50px rgba(255, 107, 107, 0.4);
      }
    }
    
    .cover-glow {
      position: absolute;
      inset: 20px;
      background: linear-gradient(135deg, #ff6b6b 0%, #feca57 100%);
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
      background: rgba(255, 107, 107, 0.2);
      border-radius: 20px;
      font-size: 12px;
      font-weight: 600;
      color: #ff6b6b;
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
      margin-bottom: 24px;
    }
    
    .actions {
      display: flex;
      gap: 12px;
      
      .el-button--primary {
        background: linear-gradient(90deg, #ff6b6b 0%, #feca57 100%);
        border: none;
        padding: 0 28px;
      }
      
      .el-button:not(.el-button--primary) {
        background: rgba(255, 255, 255, 0.1);
        border: none;
        color: #fff;
        
        &:hover {
          background: rgba(255, 255, 255, 0.15);
        }
      }
    }
  }
}

.song-section {
  margin-top: 16px;
}

.empty-state {
  text-align: center;
  padding: 80px 20px;
  
  .empty-icon {
    width: 100px;
    height: 100px;
    background: rgba(255, 255, 255, 0.05);
    border-radius: 24px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 24px;
    
    .el-icon {
      font-size: 48px;
      color: rgba(255, 255, 255, 0.3);
    }
  }
  
  h3 {
    font-size: 20px;
    font-weight: 600;
    color: #fff;
    margin: 0 0 8px;
  }
  
  p {
    font-size: 14px;
    color: rgba(255, 255, 255, 0.5);
    margin: 0;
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

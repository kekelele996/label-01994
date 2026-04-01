<template>
  <div class="playlists-page">
    <div class="page-header">
      <div class="header-content">
        <h1>歌单广场</h1>
        <p>发现精彩歌单，找到你的音乐品味</p>
      </div>
      <div class="header-decoration">
        <div class="deco-circle c1"></div>
        <div class="deco-circle c2"></div>
        <div class="deco-circle c3"></div>
      </div>
    </div>
    
    <div class="playlist-grid">
      <div 
        v-for="playlist in playlists" 
        :key="playlist.id"
        class="playlist-card"
        @click="goToDetail(playlist.id)"
      >
        <div class="card-cover">
          <img v-if="playlist.cover" :src="playlist.cover" alt="cover" />
          <div v-else class="default-cover">
            <el-icon><Headset /></el-icon>
          </div>
          <div class="cover-overlay">
            <button class="play-btn">
              <el-icon><VideoPlay /></el-icon>
            </button>
          </div>
          <div class="song-badge">
            <el-icon><Headset /></el-icon>
            <span>{{ playlist.songCount || 0 }}</span>
          </div>
        </div>
        <div class="card-content">
          <h3 class="card-title">{{ playlist.name }}</h3>
          <div class="card-meta">
            <el-avatar :size="20" class="creator-avatar">
              {{ playlist.username?.charAt(0) || 'U' }}
            </el-avatar>
            <span class="creator-name">{{ playlist.username }}</span>
          </div>
        </div>
      </div>
    </div>
    
    <el-empty v-if="playlists.length === 0" description="暂无公开歌单" :image-size="140">
      <template #description>
        <p style="color: rgba(255,255,255,0.5)">暂无公开歌单</p>
      </template>
    </el-empty>
    
    <div class="pagination" v-if="total > 0">
      <el-pagination
        v-model:current-page="page"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next"
        @current-change="loadPlaylists"
        background
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getPublicPlaylists } from '../api'

const router = useRouter()

const playlists = ref([])
const page = ref(1)
const pageSize = ref(20)
const total = ref(0)

const loadPlaylists = async () => {
  try {
    const res = await getPublicPlaylists({ page: page.value, size: pageSize.value })
    playlists.value = res.records
    total.value = res.total
  } catch (e) {
    // handled
  }
}

const goToDetail = (id) => {
  router.push(`/playlist/${id}`)
}

onMounted(() => {
  loadPlaylists()
})
</script>

<style lang="scss" scoped>
.playlists-page {
  padding-bottom: 32px;
}

.page-header {
  position: relative;
  padding: 40px;
  background: linear-gradient(135deg, rgba(255, 107, 107, 0.12) 0%, rgba(254, 202, 87, 0.08) 50%, rgba(72, 219, 251, 0.06) 100%);
  border-radius: 24px;
  margin-bottom: 40px;
  overflow: hidden;
  
  .header-content {
    position: relative;
    z-index: 1;
    
    h1 {
      font-size: 36px;
      font-weight: 800;
      color: #fff;
      margin: 0 0 8px;
    }
    
    p {
      font-size: 15px;
      color: rgba(255, 255, 255, 0.6);
      margin: 0;
    }
  }
  
  .header-decoration {
    position: absolute;
    right: 40px;
    top: 50%;
    transform: translateY(-50%);
    
    .deco-circle {
      position: absolute;
      border-radius: 50%;
      
      &.c1 {
        width: 120px;
        height: 120px;
        background: linear-gradient(135deg, #ff6b6b 0%, #ee5a5a 100%);
        opacity: 0.3;
        right: 0;
        top: -60px;
      }
      
      &.c2 {
        width: 80px;
        height: 80px;
        background: linear-gradient(135deg, #feca57 0%, #f9a826 100%);
        opacity: 0.4;
        right: 100px;
        top: -20px;
      }
      
      &.c3 {
        width: 60px;
        height: 60px;
        background: linear-gradient(135deg, #48dbfb 0%, #0abde3 100%);
        opacity: 0.5;
        right: 60px;
        top: 40px;
      }
    }
  }
}

.playlist-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 28px;
}

.playlist-card {
  cursor: pointer;
  transition: transform 0.3s ease;
  
  &:hover {
    transform: translateY(-8px);
    
    .cover-overlay {
      opacity: 1;
    }
    
    .card-cover img {
      transform: scale(1.08);
    }
    
    .play-btn {
      transform: scale(1);
      opacity: 1;
    }
  }
  
  .card-cover {
    position: relative;
    aspect-ratio: 1;
    border-radius: 16px;
    overflow: hidden;
    background: rgba(255, 255, 255, 0.05);
    box-shadow: 0 8px 30px rgba(0, 0, 0, 0.3);
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      transition: transform 0.4s ease;
    }
    
    .default-cover {
      width: 100%;
      height: 100%;
      background: linear-gradient(135deg, rgba(255, 107, 107, 0.4) 0%, rgba(254, 202, 87, 0.4) 100%);
      display: flex;
      align-items: center;
      justify-content: center;
      
      .el-icon {
        font-size: 64px;
        color: rgba(255, 255, 255, 0.6);
      }
    }
    
    .cover-overlay {
      position: absolute;
      inset: 0;
      background: linear-gradient(180deg, transparent 40%, rgba(0, 0, 0, 0.7) 100%);
      opacity: 0;
      transition: opacity 0.3s ease;
      display: flex;
      align-items: center;
      justify-content: center;
    }
    
    .play-btn {
      width: 56px;
      height: 56px;
      background: linear-gradient(135deg, #ff6b6b 0%, #feca57 100%);
      border: none;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      cursor: pointer;
      transform: scale(0.8);
      opacity: 0;
      transition: all 0.3s ease;
      box-shadow: 0 8px 25px rgba(255, 107, 107, 0.4);
      
      .el-icon {
        font-size: 26px;
        color: #fff;
        margin-left: 3px;
      }
    }
    
    .song-badge {
      position: absolute;
      top: 12px;
      right: 12px;
      display: flex;
      align-items: center;
      gap: 4px;
      padding: 6px 10px;
      background: rgba(0, 0, 0, 0.6);
      backdrop-filter: blur(10px);
      border-radius: 20px;
      font-size: 12px;
      color: #fff;
      
      .el-icon {
        font-size: 12px;
      }
    }
  }
  
  .card-content {
    padding: 16px 4px 0;
    
    .card-title {
      font-size: 15px;
      font-weight: 600;
      color: #fff;
      margin: 0 0 10px;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
      line-height: 1.4;
    }
    
    .card-meta {
      display: flex;
      align-items: center;
      gap: 8px;
      
      .creator-avatar {
        background: linear-gradient(135deg, rgba(255, 107, 107, 0.3) 0%, rgba(254, 202, 87, 0.3) 100%);
        color: #fff;
        font-size: 10px;
        font-weight: 600;
      }
      
      .creator-name {
        font-size: 12px;
        color: rgba(255, 255, 255, 0.5);
      }
    }
  }
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 48px;
  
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

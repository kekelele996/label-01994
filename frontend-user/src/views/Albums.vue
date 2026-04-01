<template>
  <div class="albums-page">
    <div class="header">
      <div class="cover-wrapper">
        <div class="cover gradient-cover">
          <el-icon :size="72"><Discount /></el-icon>
        </div>
        <div class="cover-glow"></div>
      </div>
      <div class="info">
        <span class="type-badge">专辑</span>
        <h1 class="name">全部专辑</h1>
        <p class="description">探索精选音乐专辑</p>
        <div class="meta">
          <span class="count">{{ total }} 张专辑</span>
        </div>
      </div>
    </div>
    
    <div class="album-grid" v-if="albums.length > 0">
      <div 
        v-for="album in albums" 
        :key="album.id"
        class="album-card"
        @click="goToDetail(album.id)"
      >
        <div class="card-cover">
          <img v-if="album.cover" :src="album.cover" alt="cover" />
          <div v-else class="default-cover">
            <el-icon><Discount /></el-icon>
          </div>
          <div class="cover-overlay">
            <button class="play-btn" @click.stop="playAlbum(album)">
              <el-icon><VideoPlay /></el-icon>
            </button>
          </div>
          <div class="song-badge">
            <el-icon><Headset /></el-icon>
            <span>{{ album.songCount || 0 }}</span>
          </div>
        </div>
        <div class="card-info">
          <h3 class="album-name">{{ album.name }}</h3>
          <p class="artist-name">{{ album.artistName || '未知歌手' }}</p>
          <p class="release-date" v-if="album.releaseDate">{{ album.releaseDate }}</p>
        </div>
      </div>
    </div>
    
    <div class="loading-state" v-if="loading">
      <el-icon class="is-loading"><Loading /></el-icon>
      <span>加载中...</span>
    </div>
    
    <el-empty v-if="!loading && albums.length === 0" description="暂无专辑" />
    
    <div class="pagination" v-if="total > pageSize">
      <el-pagination
        v-model:current-page="page"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next"
        @current-change="loadAlbums"
        background
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getAlbums, getSongs } from '../api'
import { usePlayerStore } from '../stores/player'
import { useUserStore } from '../stores/user'
import { Discount, Loading, Headset } from '@element-plus/icons-vue'

const router = useRouter()
const playerStore = usePlayerStore()
const userStore = useUserStore()

const albums = ref([])
const page = ref(1)
const pageSize = ref(20)
const total = ref(0)
const loading = ref(false)

const loadAlbums = async () => {
  loading.value = true
  try {
    const res = await getAlbums({ page: page.value, size: pageSize.value })
    albums.value = res.records
    total.value = res.total
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const goToDetail = (id) => {
  router.push(`/album/${id}`)
}

const playAlbum = async (album) => {
  if (!userStore.isLoggedIn) {
    window.dispatchEvent(new CustomEvent('showLogin'))
    return
  }
  
  try {
    const res = await getSongs({ page: 1, size: 100, albumId: album.id })
    if (res.records.length > 0) {
      playerStore.setPlaylist(res.records)
      playerStore.playSong(res.records[0])
    }
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  loadAlbums()
})
</script>

<style lang="scss" scoped>
.albums-page {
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
        background: linear-gradient(135deg, #ff6b6b 0%, #ee5a5a 50%, #feca57 100%);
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
    }
  }
}

.album-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 24px;
}

.album-card {
  cursor: pointer;
  transition: transform 0.3s ease;
  
  &:hover {
    transform: translateY(-6px);
    
    .cover-overlay {
      opacity: 1;
    }
    
    .play-btn {
      transform: scale(1);
      opacity: 1;
    }
    
    img {
      transform: scale(1.05);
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
      background: rgba(0, 0, 0, 0.4);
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
  
  .card-info {
    padding: 14px 4px 0;
    
    .album-name {
      font-size: 15px;
      font-weight: 600;
      color: #fff;
      margin: 0 0 4px;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }
    
    .artist-name {
      font-size: 13px;
      color: rgba(255, 255, 255, 0.5);
      margin: 0 0 2px;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }
    
    .release-date {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.35);
      margin: 0;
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

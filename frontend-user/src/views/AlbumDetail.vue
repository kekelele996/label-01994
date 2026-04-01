<template>
  <div class="album-detail-page" v-if="album">
    <div class="header">
      <div class="cover-wrapper">
        <div class="cover">
          <img v-if="album.cover" :src="album.cover" alt="cover" />
          <div v-else class="default-cover">
            <el-icon :size="72"><Discount /></el-icon>
          </div>
        </div>
        <div class="cover-glow" :style="{ background: album.cover ? '' : 'linear-gradient(135deg, #ff6b6b 0%, #feca57 100%)' }"></div>
      </div>
      <div class="info">
        <span class="type-badge">专辑</span>
        <h1 class="name">{{ album.name }}</h1>
        <p class="artist" v-if="album.artistName">
          <el-icon><User /></el-icon>
          {{ album.artistName }}
        </p>
        <p class="description" v-if="album.description">{{ album.description }}</p>
        <div class="meta">
          <span v-if="album.releaseDate">
            <el-icon><Calendar /></el-icon>
            {{ album.releaseDate }}
          </span>
          <span>
            <el-icon><Headset /></el-icon>
            {{ songs.length }} 首歌曲
          </span>
        </div>
        <div class="actions">
          <el-button type="primary" round size="large" @click="playAll">
            <el-icon><VideoPlay /></el-icon>
            播放全部
          </el-button>
        </div>
      </div>
    </div>
    
    <div class="song-section" v-if="songs.length > 0">
      <h3 class="section-title">歌曲列表</h3>
      <SongList :songs="songs" @refresh="loadAlbum" @needLogin="showLoginDialog" />
    </div>
    
    <el-empty v-if="!loading && songs.length === 0" description="该专辑暂无歌曲" />
    
    <div class="loading-state" v-if="loading">
      <el-icon class="is-loading"><Loading /></el-icon>
      <span>加载中...</span>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { getAlbums, getSongs } from '../api'
import { usePlayerStore } from '../stores/player'
import { useUserStore } from '../stores/user'
import SongList from '../components/SongList.vue'
import { Discount, Loading, User, Calendar, Headset } from '@element-plus/icons-vue'

const route = useRoute()
const playerStore = usePlayerStore()
const userStore = useUserStore()

const album = ref(null)
const songs = ref([])
const loading = ref(false)

const loadAlbum = async () => {
  loading.value = true
  try {
    const albumId = route.params.id
    
    // 获取专辑信息
    const albumRes = await getAlbums({ page: 1, size: 1, keyword: '' })
    // 从列表中找到对应专辑（因为没有单独的获取专辑详情接口）
    const allAlbums = await getAlbums({ page: 1, size: 100 })
    album.value = allAlbums.records.find(a => a.id == albumId)
    
    // 获取专辑歌曲
    const songsRes = await getSongs({ page: 1, size: 100, albumId })
    songs.value = songsRes.records
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const playAll = () => {
  if (!userStore.isLoggedIn) {
    showLoginDialog()
    return
  }
  
  if (songs.value.length > 0) {
    playerStore.setPlaylist(songs.value)
    playerStore.playSong(songs.value[0])
  }
}

const showLoginDialog = () => {
  window.dispatchEvent(new CustomEvent('showLogin'))
}

watch(() => route.params.id, () => {
  if (route.params.id) {
    loadAlbum()
  }
})

onMounted(() => {
  loadAlbum()
})
</script>

<style lang="scss" scoped>
.album-detail-page {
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
      width: 240px;
      height: 240px;
      border-radius: 16px;
      overflow: hidden;
      position: relative;
      z-index: 1;
      box-shadow: 0 20px 50px rgba(0, 0, 0, 0.4);
      
      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }
      
      .default-cover {
        width: 100%;
        height: 100%;
        background: linear-gradient(135deg, rgba(255, 107, 107, 0.6) 0%, rgba(254, 202, 87, 0.6) 100%);
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
      }
    }
    
    .cover-glow {
      position: absolute;
      inset: 20px;
      filter: blur(40px);
      opacity: 0.5;
      z-index: 0;
      background: linear-gradient(135deg, #ff6b6b 0%, #feca57 100%);
    }
  }
  
  .info {
    display: flex;
    flex-direction: column;
    justify-content: center;
    flex: 1;
    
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
      font-size: 42px;
      font-weight: 800;
      color: #fff;
      margin: 0 0 12px;
      letter-spacing: -1px;
    }
    
    .artist {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 16px;
      color: rgba(255, 255, 255, 0.8);
      margin: 0 0 8px;
      
      .el-icon {
        font-size: 16px;
      }
    }
    
    .description {
      font-size: 14px;
      color: rgba(255, 255, 255, 0.5);
      margin: 0 0 16px;
      line-height: 1.6;
    }
    
    .meta {
      display: flex;
      gap: 20px;
      font-size: 14px;
      color: rgba(255, 255, 255, 0.5);
      margin-bottom: 24px;
      
      span {
        display: flex;
        align-items: center;
        gap: 6px;
        
        .el-icon {
          font-size: 14px;
        }
      }
    }
    
    .actions {
      .el-button {
        background: linear-gradient(135deg, #ff6b6b 0%, #feca57 100%);
        border: none;
        padding: 12px 32px;
        font-weight: 600;
        
        .el-icon {
          margin-right: 6px;
        }
      }
    }
  }
}

.song-section {
  .section-title {
    font-size: 20px;
    font-weight: 700;
    color: #fff;
    margin: 0 0 20px;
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
</style>

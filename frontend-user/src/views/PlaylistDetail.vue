<template>
  <div class="playlist-detail" v-if="playlist">
    <div class="header">
      <div class="cover">
        <img v-if="playlist.cover" :src="playlist.cover" alt="cover" />
        <div v-else class="default-cover">
          <el-icon><Headset /></el-icon>
        </div>
      </div>
      <div class="info">
        <div class="type">歌单</div>
        <h1 class="name">{{ playlist.name }}</h1>
        <div class="meta">
          <span class="creator">{{ playlist.username }}</span>
          <span class="dot">·</span>
          <span class="count">{{ playlist.songCount || 0 }} 首歌曲</span>
        </div>
        <p class="description" v-if="playlist.description">{{ playlist.description }}</p>
        <div class="actions">
          <el-button type="primary" round @click="playAll">
            <el-icon><VideoPlay /></el-icon>
            播放全部
          </el-button>
        </div>
      </div>
    </div>
    
    <div class="song-section">
      <SongList :songs="playlist.songs || []" :show-playlist-action="false" @needLogin="showLoginDialog" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { getPlaylistById } from '../api'
import { usePlayerStore } from '../stores/player'
import { useUserStore } from '../stores/user'
import SongList from '../components/SongList.vue'

const route = useRoute()
const playerStore = usePlayerStore()
const userStore = useUserStore()

const playlist = ref(null)

const loadPlaylist = async () => {
  try {
    playlist.value = await getPlaylistById(route.params.id)
  } catch (e) {
    // handled
  }
}

const playAll = () => {
  if (!userStore.isLoggedIn) {
    showLoginDialog()
    return
  }
  if (playlist.value?.songs?.length > 0) {
    playerStore.setPlaylist(playlist.value.songs, 0)
    playerStore.playSong(playlist.value.songs[0])
  }
}

const showLoginDialog = () => {
  window.dispatchEvent(new CustomEvent('showLogin'))
}

watch(() => route.params.id, () => {
  loadPlaylist()
})

onMounted(() => {
  loadPlaylist()
})
</script>

<style lang="scss" scoped>
.playlist-detail {
  padding-bottom: 32px;
}

.header {
  display: flex;
  gap: 24px;
  margin-bottom: 32px;
  
  .cover {
    width: 232px;
    height: 232px;
    border-radius: 8px;
    overflow: hidden;
    box-shadow: 0 4px 60px rgba(0, 0, 0, 0.5);
    flex-shrink: 0;
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
    
    .default-cover {
      width: 100%;
      height: 100%;
      background: linear-gradient(135deg, rgba(255, 107, 107, 0.4) 0%, rgba(254, 202, 87, 0.4) 100%);
      display: flex;
      align-items: center;
      justify-content: center;
      
      .el-icon {
        font-size: 80px;
        color: rgba(255, 255, 255, 0.6);
      }
    }
  }
  
  .info {
    display: flex;
    flex-direction: column;
    justify-content: flex-end;
    
    .type {
      font-size: 12px;
      font-weight: 600;
      text-transform: uppercase;
    }
    
    .name {
      font-size: 48px;
      font-weight: 700;
      margin: 8px 0 16px;
      line-height: 1.2;
    }
    
    .meta {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 14px;
      color: #b3b3b3;
      
      .dot {
        font-size: 8px;
      }
    }
    
    .description {
      margin-top: 8px;
      font-size: 14px;
      color: #b3b3b3;
      max-width: 600px;
    }
    
    .actions {
      margin-top: 24px;
    }
  }
}

.song-section {
  margin-top: 16px;
}
</style>

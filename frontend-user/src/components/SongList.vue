<template>
  <div class="song-list">
    <!-- 歌曲网格 -->
    <div class="song-grid">
      <div 
        v-for="song in songs" 
        :key="song.id"
        class="song-card"
        :class="{ active: playerStore.currentSong?.id === song.id }"
      >
        <div class="card-cover" @click="handlePlayClick(song)">
          <img :src="song.cover || '/default-cover.png'" alt="cover" />
          <div class="play-overlay">
            <div class="play-btn">
              <el-icon v-if="playerStore.currentSong?.id === song.id && playerStore.isPlaying">
                <VideoPause />
              </el-icon>
              <el-icon v-else><VideoPlay /></el-icon>
            </div>
          </div>
          <div class="duration-badge">{{ formatDuration(song.duration) }}</div>
          <div class="play-count-badge">
            <el-icon><Headset /></el-icon>
            {{ formatPlayCount(song.playCount) }}
          </div>
          <!-- 标签显示 -->
          <div v-if="song.tag" class="tag-badge" :class="song.tag">
            {{ getTagText(song.tag) }}
          </div>
        </div>
        <div class="card-info">
          <div class="song-title">{{ song.title }}</div>
          <div class="song-artist">{{ song.artistName || '未知歌手' }}</div>
        </div>
        <div class="card-actions">
          <button 
            class="action-btn"
            :class="{ active: song.isFavorite }"
            @click.stop="toggleFavorite(song)"
            title="收藏"
          >
            <el-icon>
              <StarFilled v-if="song.isFavorite" />
              <Star v-else />
            </el-icon>
          </button>
          <button 
            v-if="showPlaylistAction && !isInCurrentPlaylist(song.id)"
            class="action-btn"
            @click.stop="openAddToPlaylist(song)"
            title="添加到歌单"
          >
            <el-icon><Plus /></el-icon>
          </button>
        </div>
      </div>
    </div>
    
    <el-empty v-if="songs.length === 0" description="暂无歌曲" :image-size="120" />
    
    <!-- 添加到歌单对话框 -->
    <el-dialog v-model="showPlaylistDialog" title="添加到歌单" width="420px" class="playlist-dialog">
      <div class="playlist-select">
        <div 
          v-for="playlist in sortedPlaylists" 
          :key="playlist.id"
          class="playlist-option"
          :class="{ added: playlist.hasSong }"
          @click="!playlist.hasSong && addToPlaylist(playlist.id)"
        >
          <div class="playlist-cover">
            <img v-if="playlist.cover" :src="playlist.cover" alt="" />
            <el-icon v-else class="default-icon"><Headset /></el-icon>
          </div>
          <div class="playlist-info">
            <span class="name">{{ playlist.name }}</span>
            <span class="count">{{ playlist.songCount || 0 }} 首歌曲</span>
          </div>
          <span v-if="playlist.hasSong" class="added-text">已添加</span>
          <el-icon v-else class="add-icon"><Plus /></el-icon>
        </div>
        <el-empty v-if="sortedPlaylists.length === 0" description="暂无歌单" :image-size="80" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { usePlayerStore } from '../stores/player'
import { useUserStore } from '../stores/user'
import { addFavorite, removeFavorite, getMyPlaylists, addSongToPlaylist, getPlaylistById, checkSongInPlaylists } from '../api'
import { ElMessage } from 'element-plus'

const props = defineProps({
  songs: {
    type: Array,
    default: () => []
  },
  showPlaylistAction: {
    type: Boolean,
    default: true
  },
  currentPlaylistId: {
    type: [Number, String],
    default: null
  }
})

const emit = defineEmits(['refresh', 'needLogin'])

const playerStore = usePlayerStore()
const userStore = useUserStore()

const showPlaylistDialog = ref(false)
const myPlaylists = ref([])
const selectedSong = ref(null)
const currentPlaylistSongIds = ref([])
const playlistSongStatus = ref({}) // 记录每个歌单是否包含当前歌曲

// 排序后的歌单列表：未添加的在前面
const sortedPlaylists = computed(() => {
  return [...myPlaylists.value].sort((a, b) => {
    const aHas = a.hasSong ? 1 : 0
    const bHas = b.hasSong ? 1 : 0
    return aHas - bHas
  })
})

// 检查歌曲是否在当前歌单中
const isInCurrentPlaylist = (songId) => {
  if (!props.currentPlaylistId) return false
  return currentPlaylistSongIds.value.includes(songId)
}

// 获取标签文本
const getTagText = (tag) => {
  const tagMap = {
    'new': '上新',
    'hot': '最热',
    'recommend': '推荐'
  }
  return tagMap[tag] || tag
}

const handlePlayClick = (song) => {
  if (!userStore.isLoggedIn) {
    emit('needLogin')
    return
  }
  if (playerStore.currentSong?.id === song.id) {
    playerStore.togglePlay()
  } else {
    playerStore.setPlaylist(props.songs)
    playerStore.playSong(song)
  }
}

const toggleFavorite = async (song) => {
  if (!userStore.isLoggedIn) {
    emit('needLogin')
    return
  }
  
  try {
    if (song.isFavorite) {
      await removeFavorite(song.id)
      song.isFavorite = false
      ElMessage.success('已取消收藏')
    } else {
      await addFavorite(song.id)
      song.isFavorite = true
      ElMessage.success('收藏成功')
    }
    emit('refresh')
  } catch (e) {
    // handled
  }
}

const openAddToPlaylist = async (song) => {
  if (!userStore.isLoggedIn) {
    emit('needLogin')
    return
  }
  
  selectedSong.value = song
  try {
    const res = await getMyPlaylists({ page: 1, size: 100 })
    // 检查每个歌单是否已包含该歌曲
    const playlists = res.records
    const statusRes = await checkSongInPlaylists(song.id)
    const addedPlaylistIds = statusRes || []
    
    myPlaylists.value = playlists.map(p => ({
      ...p,
      hasSong: addedPlaylistIds.includes(p.id)
    }))
    showPlaylistDialog.value = true
  } catch (e) {
    // handled
  }
}

const addToPlaylist = async (playlistId) => {
  try {
    await addSongToPlaylist(playlistId, selectedSong.value.id)
    // 更新状态
    const playlist = myPlaylists.value.find(p => p.id === playlistId)
    if (playlist) {
      playlist.hasSong = true
      playlist.songCount = (playlist.songCount || 0) + 1
    }
    ElMessage.success('添加成功')
  } catch (e) {
    // handled
  }
}

const formatDuration = (seconds) => {
  if (!seconds) return '-'
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins}:${secs.toString().padStart(2, '0')}`
}

const formatPlayCount = (count) => {
  if (!count) return '0'
  if (count >= 10000) {
    return (count / 10000).toFixed(1) + '万'
  }
  return count.toString()
}
</script>

<style lang="scss" scoped>
.song-list {
  width: 100%;
}

.song-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 24px;
}

.song-card {
  background: rgba(255, 255, 255, 0.03);
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s ease;
  
  &:hover {
    background: rgba(255, 255, 255, 0.06);
    transform: translateY(-4px);
    
    .play-overlay {
      background: rgba(0, 0, 0, 0.5);
    }
    
    .play-btn {
      transform: scale(1.1);
    }
  }
  
  &.active {
    background: linear-gradient(135deg, rgba(255, 107, 107, 0.15) 0%, rgba(254, 202, 87, 0.1) 100%);
    
    .song-title {
      color: #ff6b6b;
    }
  }
}

.card-cover {
  position: relative;
  aspect-ratio: 1;
  cursor: pointer;
  
  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
  
  .play-overlay {
    position: absolute;
    inset: 0;
    background: rgba(0, 0, 0, 0.3);
    display: flex;
    align-items: center;
    justify-content: center;
    transition: background 0.3s;
  }
  
  .play-btn {
    width: 50px;
    height: 50px;
    background: linear-gradient(135deg, #ff6b6b 0%, #feca57 100%);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: 0 4px 20px rgba(255, 107, 107, 0.4);
    transition: transform 0.2s;
    
    &:hover {
      transform: scale(1.1);
    }
    
    .el-icon {
      font-size: 24px;
      color: #fff;
    }
  }
  
  .duration-badge {
    position: absolute;
    bottom: 8px;
    right: 8px;
    padding: 4px 8px;
    background: rgba(0, 0, 0, 0.7);
    border-radius: 4px;
    font-size: 12px;
    color: #fff;
  }
  
  .play-count-badge {
    position: absolute;
    top: 8px;
    left: 8px;
    padding: 4px 8px;
    background: rgba(0, 0, 0, 0.7);
    border-radius: 4px;
    font-size: 11px;
    color: rgba(255, 255, 255, 0.9);
    display: flex;
    align-items: center;
    gap: 4px;
    
    .el-icon {
      font-size: 12px;
    }
  }
  
  .tag-badge {
    position: absolute;
    top: 8px;
    right: 8px;
    padding: 4px 10px;
    border-radius: 4px;
    font-size: 11px;
    font-weight: 600;
    color: #fff;
    
    &.new {
      background: linear-gradient(135deg, #feca57 0%, #f9a826 100%);
    }
    
    &.hot {
      background: linear-gradient(135deg, #ff6b6b 0%, #ee5a5a 100%);
    }
    
    &.recommend {
      background: linear-gradient(135deg, #48dbfb 0%, #0abde3 100%);
    }
  }
}

.card-info {
  padding: 12px;
  
  .song-title {
    font-size: 14px;
    font-weight: 600;
    color: #fff;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    margin-bottom: 4px;
  }
  
  .song-artist {
    font-size: 12px;
    color: rgba(255, 255, 255, 0.5);
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }
}

.card-actions {
  display: flex;
  gap: 8px;
  padding: 0 12px 12px;
  
  .action-btn {
    width: 32px;
    height: 32px;
    background: rgba(255, 255, 255, 0.1);
    border: none;
    border-radius: 50%;
    color: rgba(255, 255, 255, 0.7);
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: all 0.2s;
    
    .el-icon {
      font-size: 16px;
    }
    
    &:hover {
      background: rgba(255, 255, 255, 0.2);
      color: #fff;
    }
    
    &.active {
      color: #ff6b6b;
      background: rgba(255, 107, 107, 0.2);
    }
  }
}

// 对话框样式
.playlist-dialog {
  :deep(.el-dialog) {
    background: #1a1a1a;
    border-radius: 20px;
  }
  
  :deep(.el-dialog__header) {
    padding: 24px 24px 16px;
    border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  }
  
  :deep(.el-dialog__title) {
    color: #fff;
    font-weight: 600;
  }
  
  :deep(.el-dialog__body) {
    padding: 16px 24px 24px;
  }
}

.playlist-select {
  max-height: 360px;
  overflow-y: auto;
  
  .playlist-option {
    display: flex;
    align-items: center;
    gap: 14px;
    padding: 12px 16px;
    cursor: pointer;
    border-radius: 12px;
    transition: all 0.2s;
    
    &:hover:not(.added) {
      background: rgba(255, 255, 255, 0.06);
    }
    
    &.added {
      cursor: default;
      opacity: 0.6;
    }
    
    .playlist-cover {
      width: 48px;
      height: 48px;
      border-radius: 8px;
      overflow: hidden;
      background: linear-gradient(135deg, rgba(255, 107, 107, 0.3) 0%, rgba(254, 202, 87, 0.3) 100%);
      display: flex;
      align-items: center;
      justify-content: center;
      
      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }
      
      .default-icon {
        font-size: 24px;
        color: rgba(255, 255, 255, 0.6);
      }
    }
    
    .playlist-info {
      flex: 1;
      
      .name {
        font-size: 14px;
        font-weight: 500;
        color: #fff;
        display: block;
      }
      
      .count {
        font-size: 12px;
        color: rgba(255, 255, 255, 0.4);
        margin-top: 2px;
        display: block;
      }
    }
    
    .add-icon {
      font-size: 20px;
      color: #ff6b6b;
      transition: transform 0.2s;
    }
    
    .added-text {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.4);
      padding: 4px 10px;
      background: rgba(255, 255, 255, 0.1);
      border-radius: 12px;
    }
    
    &:hover:not(.added) .add-icon {
      transform: scale(1.2);
    }
  }
}
</style>
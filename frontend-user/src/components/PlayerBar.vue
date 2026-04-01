<template>
  <div class="player-bar" v-if="playerStore.currentSong">
    <div class="song-info">
      <div class="cover" :class="{ spinning: playerStore.isPlaying }">
        <img :src="playerStore.currentSong.cover || '/default-cover.png'" alt="cover" />
      </div>
      <div class="info">
        <div class="title">{{ playerStore.currentSong.title }}</div>
        <div class="artist">{{ playerStore.currentSong.artistName || '未知歌手' }}</div>
      </div>
      <button 
        class="favorite-btn" 
        :class="{ active: playerStore.currentSong.isFavorite }"
        @click="toggleFavorite"
      >
        <el-icon>
          <StarFilled v-if="playerStore.currentSong.isFavorite" />
          <Star v-else />
        </el-icon>
      </button>
    </div>
    
    <div class="controls">
      <div class="buttons">
        <button class="ctrl-btn" @click="playerStore.playPrev">
          <el-icon><DArrowLeft /></el-icon>
        </button>
        <button class="play-btn" @click="playerStore.togglePlay">
          <el-icon>
            <VideoPause v-if="playerStore.isPlaying" />
            <VideoPlay v-else />
          </el-icon>
        </button>
        <button class="ctrl-btn" @click="playerStore.playNext">
          <el-icon><DArrowRight /></el-icon>
        </button>
      </div>
      <div class="progress-bar">
        <span class="time">{{ formatTime(playerStore.currentTime) }}</span>
        <div class="slider-track" @click="handleProgressClick" ref="progressRef">
          <div class="slider-fill" :style="{ width: progress + '%' }"></div>
          <div class="slider-thumb" :style="{ left: progress + '%' }"></div>
        </div>
        <span class="time">{{ formatTime(playerStore.duration) }}</span>
      </div>
    </div>
    
    <div class="extra">
      <button class="extra-btn" @click="toggleMute">
        <el-icon>
          <Mute v-if="volume === 0" />
          <Headset v-else />
        </el-icon>
      </button>
      <div class="volume-slider">
        <div class="volume-track" @click="handleVolumeClick" ref="volumeRef">
          <div class="volume-fill" :style="{ width: volume + '%' }"></div>
        </div>
      </div>
    </div>
    
    <audio 
      ref="audioRef"
      :src="audioSrc"
      @timeupdate="handleTimeUpdate"
      @loadedmetadata="handleLoadedMetadata"
      @ended="handleEnded"
      @error="handleError"
      @canplay="handleCanPlay"
    />
  </div>
  
  <div class="player-bar empty" v-else>
    <div class="empty-content">
      <div class="empty-icon">
        <el-icon><Headset /></el-icon>
      </div>
      <span>选择一首歌曲开始播放</span>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { usePlayerStore } from '../stores/player'
import { useUserStore } from '../stores/user'
import { addFavorite, removeFavorite, recordPlay } from '../api'
import { ElMessage } from 'element-plus'

const playerStore = usePlayerStore()
const userStore = useUserStore()
const audioRef = ref(null)
const progressRef = ref(null)
const volumeRef = ref(null)

const progress = ref(0)
const volume = ref(80)

const audioSrc = computed(() => {
  if (playerStore.currentSong) {
    return `/api/songs/${playerStore.currentSong.id}/stream`
  }
  return ''
})

watch(() => playerStore.isPlaying, (playing) => {
  if (audioRef.value) {
    if (playing) {
      audioRef.value.play().catch(() => {})
    } else {
      audioRef.value.pause()
    }
  }
})

watch(() => playerStore.currentSong, (newSong, oldSong) => {
  if (newSong && audioRef.value) {
    // 歌曲变化时，需要等待加载完成后再播放
    audioRef.value.load()
    // 记录播放（异步，不阻塞播放）
    recordPlay(newSong.id).catch(() => {})
  }
}, { deep: true })

watch(() => playerStore.progress, (val) => {
  progress.value = val
})

const handleTimeUpdate = () => {
  if (audioRef.value) {
    playerStore.setCurrentTime(audioRef.value.currentTime)
  }
}

const handleLoadedMetadata = () => {
  if (audioRef.value) {
    playerStore.setDuration(audioRef.value.duration)
    audioRef.value.volume = volume.value / 100
    // 加载完成后，如果是播放状态则开始播放
    if (playerStore.isPlaying) {
      audioRef.value.play().catch(() => {})
    }
  }
}

const handleEnded = () => {
  playerStore.playNext()
}

const handleError = (e) => {
  console.error('Audio error:', e)
  ElMessage.error('音频加载失败，请检查文件是否存在')
  playerStore.isPlaying = false
}

const handleCanPlay = () => {
  // 音频可以播放时，如果是播放状态则开始播放
  if (playerStore.isPlaying && audioRef.value) {
    audioRef.value.play().catch(() => {})
  }
}

const handleProgressClick = (e) => {
  if (progressRef.value && playerStore.duration) {
    const rect = progressRef.value.getBoundingClientRect()
    const percent = (e.clientX - rect.left) / rect.width * 100
    progress.value = Math.max(0, Math.min(100, percent))
    audioRef.value.currentTime = (progress.value / 100) * playerStore.duration
  }
}

const handleVolumeClick = (e) => {
  if (volumeRef.value) {
    const rect = volumeRef.value.getBoundingClientRect()
    const percent = (e.clientX - rect.left) / rect.width * 100
    volume.value = Math.max(0, Math.min(100, percent))
    if (audioRef.value) {
      audioRef.value.volume = volume.value / 100
    }
    playerStore.setVolume(volume.value)
  }
}

const toggleMute = () => {
  if (volume.value > 0) {
    volume.value = 0
  } else {
    volume.value = 80
  }
  if (audioRef.value) {
    audioRef.value.volume = volume.value / 100
  }
  playerStore.setVolume(volume.value)
}

const toggleFavorite = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  
  const song = playerStore.currentSong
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
  } catch (e) {
    // handled by interceptor
  }
}

const formatTime = (seconds) => {
  if (!seconds || isNaN(seconds)) return '0:00'
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${mins}:${secs.toString().padStart(2, '0')}`
}
</script>

<style lang="scss" scoped>
.player-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 90px;
  background: linear-gradient(180deg, rgba(13, 13, 13, 0.95) 0%, rgba(0, 0, 0, 0.98) 100%);
  backdrop-filter: blur(30px);
  border-top: 1px solid rgba(255, 255, 255, 0.06);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28px;
  z-index: 100;
  
  &.empty {
    justify-content: center;
    
    .empty-content {
      display: flex;
      align-items: center;
      gap: 14px;
      color: rgba(255, 255, 255, 0.3);
      font-size: 14px;
      
      .empty-icon {
        width: 44px;
        height: 44px;
        background: rgba(255, 255, 255, 0.05);
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        
        .el-icon {
          font-size: 22px;
        }
      }
    }
  }
}

.song-info {
  display: flex;
  align-items: center;
  gap: 16px;
  width: 300px;
  
  .cover {
    width: 58px;
    height: 58px;
    border-radius: 10px;
    overflow: hidden;
    box-shadow: 0 6px 20px rgba(0, 0, 0, 0.4);
    flex-shrink: 0;
    
    &.spinning {
      animation: spin 8s linear infinite;
      border-radius: 50%;
    }
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }
  
  .info {
    flex: 1;
    min-width: 0;
    
    .title {
      font-size: 14px;
      font-weight: 600;
      color: #fff;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
      margin-bottom: 4px;
    }
    
    .artist {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.5);
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }
  }
  
  .favorite-btn {
    width: 36px;
    height: 36px;
    background: transparent;
    border: none;
    border-radius: 50%;
    color: rgba(255, 255, 255, 0.5);
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: all 0.2s;
    
    .el-icon {
      font-size: 20px;
    }
    
    &:hover {
      color: #fff;
      background: rgba(255, 255, 255, 0.1);
    }
    
    &.active {
      color: #ff6b6b;
    }
  }
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.controls {
  flex: 1;
  max-width: 600px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  
  .buttons {
    display: flex;
    align-items: center;
    gap: 16px;
    
    .ctrl-btn {
      width: 36px;
      height: 36px;
      background: transparent;
      border: none;
      border-radius: 50%;
      color: rgba(255, 255, 255, 0.7);
      cursor: pointer;
      display: flex;
      align-items: center;
      justify-content: center;
      transition: all 0.2s;
      
      .el-icon {
        font-size: 22px;
      }
      
      &:hover {
        color: #fff;
        transform: scale(1.1);
      }
    }
    
    .play-btn {
      width: 48px;
      height: 48px;
      background: linear-gradient(135deg, #ff6b6b 0%, #feca57 100%);
      border: none;
      border-radius: 50%;
      color: #fff;
      cursor: pointer;
      display: flex;
      align-items: center;
      justify-content: center;
      transition: all 0.2s;
      box-shadow: 0 4px 20px rgba(255, 107, 107, 0.4);
      
      .el-icon {
        font-size: 22px;
      }
      
      &:hover {
        transform: scale(1.08);
        box-shadow: 0 6px 25px rgba(255, 107, 107, 0.5);
      }
    }
  }
  
  .progress-bar {
    width: 100%;
    display: flex;
    align-items: center;
    gap: 12px;
    
    .time {
      font-size: 11px;
      color: rgba(255, 255, 255, 0.4);
      min-width: 40px;
      text-align: center;
      font-variant-numeric: tabular-nums;
    }
    
    .slider-track {
      flex: 1;
      height: 4px;
      background: rgba(255, 255, 255, 0.15);
      border-radius: 2px;
      position: relative;
      cursor: pointer;
      
      &:hover {
        .slider-fill {
          background: linear-gradient(90deg, #ff6b6b 0%, #feca57 100%);
        }
      }
      
      .slider-fill {
        height: 100%;
        background: #fff;
        border-radius: 2px;
        transition: background 0.2s;
      }
      
      .slider-thumb {
        position: absolute;
        top: 50%;
        width: 14px;
        height: 14px;
        background: #fff;
        border-radius: 50%;
        transform: translateX(-50%) translateY(-50%);
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
      }
    }
  }
}

.extra {
  width: 180px;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 12px;
  
  .extra-btn {
    width: 34px;
    height: 34px;
    background: transparent;
    border: none;
    border-radius: 50%;
    color: rgba(255, 255, 255, 0.5);
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: all 0.2s;
    
    .el-icon {
      font-size: 18px;
    }
    
    &:hover {
      color: #fff;
      background: rgba(255, 255, 255, 0.1);
    }
  }
  
  .volume-slider {
    width: 100px;
    
    .volume-track {
      height: 4px;
      background: rgba(255, 255, 255, 0.15);
      border-radius: 2px;
      cursor: pointer;
      
      &:hover .volume-fill {
        background: linear-gradient(90deg, #ff6b6b 0%, #feca57 100%);
      }
      
      .volume-fill {
        height: 100%;
        background: #fff;
        border-radius: 2px;
        transition: background 0.2s;
      }
    }
  }
}
</style>

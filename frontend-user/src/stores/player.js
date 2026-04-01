import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const usePlayerStore = defineStore('player', () => {
  const playlist = ref([])
  const currentIndex = ref(-1)
  const isPlaying = ref(false)
  const currentTime = ref(0)
  const duration = ref(0)
  const volume = ref(80)
  
  const currentSong = computed(() => {
    if (currentIndex.value >= 0 && currentIndex.value < playlist.value.length) {
      return playlist.value[currentIndex.value]
    }
    return null
  })
  
  const progress = computed(() => {
    if (duration.value === 0) return 0
    return (currentTime.value / duration.value) * 100
  })
  
  const setPlaylist = (songs, index = 0) => {
    playlist.value = songs
    currentIndex.value = index
  }
  
  const playSong = (song) => {
    const index = playlist.value.findIndex(s => s.id === song.id)
    if (index >= 0) {
      currentIndex.value = index
    } else {
      playlist.value.push(song)
      currentIndex.value = playlist.value.length - 1
    }
    isPlaying.value = true
  }
  
  const playNext = () => {
    if (playlist.value.length === 0) return
    currentIndex.value = (currentIndex.value + 1) % playlist.value.length
  }
  
  const playPrev = () => {
    if (playlist.value.length === 0) return
    currentIndex.value = currentIndex.value <= 0 
      ? playlist.value.length - 1 
      : currentIndex.value - 1
  }
  
  const togglePlay = () => {
    isPlaying.value = !isPlaying.value
  }
  
  const setCurrentTime = (time) => {
    currentTime.value = time
  }
  
  const setDuration = (d) => {
    duration.value = d
  }
  
  const setVolume = (v) => {
    volume.value = v
  }
  
  return {
    playlist,
    currentIndex,
    isPlaying,
    currentTime,
    duration,
    volume,
    currentSong,
    progress,
    setPlaylist,
    playSong,
    playNext,
    playPrev,
    togglePlay,
    setCurrentTime,
    setDuration,
    setVolume
  }
})

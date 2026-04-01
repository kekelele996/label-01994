import request from './request'

// 认证
export const login = (data) => request.post('/auth/login', data)
export const getUserInfo = () => request.get('/auth/info')

// 统计
export const getStatsOverview = () => request.get('/stats/overview')
export const getTopSongs = (limit = 10) => request.get('/stats/top-songs', { params: { limit } })
export const getTopArtists = (limit = 10) => request.get('/stats/top-artists', { params: { limit } })
export const getRecentUsers = (days = 7) => request.get('/stats/recent-users', { params: { days } })
export const getPlayTrend = (days = 7) => request.get('/stats/play-trend', { params: { days } })

// 用户管理
export const getUsers = (params) => request.get('/admin/users', { params })
export const createUser = (data) => request.post('/admin/users', data)
export const updateUser = (id, data) => request.put(`/admin/users/${id}`, data)
export const updateUserStatus = (id, status) => request.put(`/admin/users/${id}/status`, null, { params: { status } })
export const deleteUser = (id) => request.delete(`/admin/users/${id}`)

// 歌手管理
export const getArtists = (params) => request.get('/artists', { params })
export const getAllArtists = () => request.get('/artists/all')
export const createArtist = (data) => request.post('/admin/artists', data)
export const updateArtist = (id, data) => request.put(`/admin/artists/${id}`, data)
export const deleteArtist = (id) => request.delete(`/admin/artists/${id}`)

// 专辑管理
export const getAlbums = (params) => request.get('/albums', { params })
export const getAllAlbums = () => request.get('/albums/all')
export const createAlbum = (data) => request.post('/admin/albums', data)
export const updateAlbum = (id, data) => request.put(`/admin/albums/${id}`, data)
export const deleteAlbum = (id) => request.delete(`/admin/albums/${id}`)

// 歌曲管理
export const getSongs = (params) => request.get('/songs', { params })
export const createSong = (data) => request.post('/admin/songs', data)
export const updateSong = (id, data) => request.put(`/admin/songs/${id}`, data)
export const updateSongStatus = (id, status) => request.put(`/admin/songs/${id}/status`, null, { params: { status } })
export const deleteSong = (id) => request.delete(`/admin/songs/${id}`)

// 文件上传
export const uploadImage = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/upload/image', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export const uploadMusic = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/upload/music', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

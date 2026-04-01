import request from './request'

// 认证相关
export const login = (data) => request.post('/auth/login', data)
export const register = (data) => request.post('/auth/register', data)
export const getUserInfo = () => request.get('/auth/info')

// 歌曲相关
export const getSongs = (params) => request.get('/songs', { params })
export const getSongById = (id) => request.get(`/songs/${id}`)
export const recordPlay = (id) => request.post(`/songs/${id}/play`)

// 歌手相关
export const getArtists = (params) => request.get('/artists', { params })
export const getAllArtists = () => request.get('/artists/all')

// 专辑相关
export const getAlbums = (params) => request.get('/albums', { params })
export const getAllAlbums = () => request.get('/albums/all')

// 歌单相关
export const getPublicPlaylists = (params) => request.get('/playlists', { params })
export const getMyPlaylists = (params) => request.get('/playlists/my', { params })
export const getPlaylistById = (id) => request.get(`/playlists/${id}`)
export const createPlaylist = (data) => request.post('/playlists', data)
export const updatePlaylist = (id, data) => request.put(`/playlists/${id}`, data)
export const deletePlaylist = (id) => request.delete(`/playlists/${id}`)
export const addSongToPlaylist = (playlistId, songId) => 
  request.post(`/playlists/${playlistId}/songs`, null, { params: { songId } })
export const removeSongFromPlaylist = (playlistId, songId) => 
  request.delete(`/playlists/${playlistId}/songs/${songId}`)
export const checkSongInPlaylists = (songId) => 
  request.get(`/playlists/check-song/${songId}`)

// 收藏相关
export const getFavorites = (params) => request.get('/favorites', { params })
export const addFavorite = (songId) => request.post(`/favorites/${songId}`)
export const removeFavorite = (songId) => request.delete(`/favorites/${songId}`)

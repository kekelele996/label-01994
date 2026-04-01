<template>
  <div class="my-playlists-page">
    <div class="page-header">
      <div class="header-content">
        <h1>我的歌单</h1>
        <p>管理你的私人音乐收藏</p>
      </div>
      <el-button type="primary" round @click="showCreateDialog = true">
        <el-icon><Plus /></el-icon>
        创建歌单
      </el-button>
    </div>
    
    <div class="playlist-grid" v-if="playlists.length > 0">
      <div 
        v-for="playlist in playlists" 
        :key="playlist.id"
        class="playlist-card"
      >
        <div class="card-cover" @click="goToDetail(playlist.id)">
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
          <div class="privacy-badge" v-if="playlist.isPublic === 0">
            <el-icon><Lock /></el-icon>
          </div>
        </div>
        <div class="card-content">
          <h3 class="card-title" @click="goToDetail(playlist.id)">{{ playlist.name }}</h3>
          <div class="card-actions">
            <el-dropdown @command="(cmd) => handleCommand(cmd, playlist)" trigger="click">
              <button class="action-btn">
                <el-icon><MoreFilled /></el-icon>
              </button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="edit">
                    <el-icon><Edit /></el-icon>
                    编辑歌单
                  </el-dropdown-item>
                  <el-dropdown-item command="delete" divided>
                    <el-icon><Delete /></el-icon>
                    删除歌单
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </div>
    </div>
    
    <div class="empty-state" v-else>
      <div class="empty-icon">
        <el-icon><FolderOpened /></el-icon>
      </div>
      <h3>还没有歌单</h3>
      <p>创建你的第一个歌单，开始收藏喜欢的音乐</p>
      <el-button type="primary" round @click="showCreateDialog = true">
        <el-icon><Plus /></el-icon>
        创建歌单
      </el-button>
    </div>
    
    <!-- 创建/编辑歌单对话框 -->
    <el-dialog 
      v-model="showCreateDialog" 
      :title="editingPlaylist ? '编辑歌单' : '创建歌单'"
      width="420px"
      class="playlist-form-dialog"
      @closed="resetForm"
    >
      <el-form :model="playlistForm" label-position="top">
        <el-form-item label="歌单名称">
          <el-input 
            v-model="playlistForm.name" 
            placeholder="给歌单起个名字" 
            size="large"
          />
        </el-form-item>
        <el-form-item label="描述">
          <el-input 
            v-model="playlistForm.description" 
            type="textarea" 
            :rows="3"
            placeholder="添加描述（选填）" 
          />
        </el-form-item>
        <el-form-item label="公开歌单">
          <div class="switch-row">
            <el-switch v-model="playlistForm.isPublic" />
            <span class="switch-hint">{{ playlistForm.isPublic ? '所有人可见' : '仅自己可见' }}</span>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button round @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" round @click="handleSave" :loading="saving">
          {{ editingPlaylist ? '保存修改' : '创建' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMyPlaylists, createPlaylist, updatePlaylist, deletePlaylist } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()

const playlists = ref([])
const showCreateDialog = ref(false)
const editingPlaylist = ref(null)
const saving = ref(false)

const playlistForm = reactive({
  name: '',
  description: '',
  isPublic: true
})

const loadPlaylists = async () => {
  try {
    const res = await getMyPlaylists({ page: 1, size: 100 })
    playlists.value = res.records
  } catch (e) {
    // handled
  }
}

const goToDetail = (id) => {
  router.push(`/playlist/${id}`)
}

const handleCommand = async (command, playlist) => {
  if (command === 'edit') {
    editingPlaylist.value = playlist
    playlistForm.name = playlist.name
    playlistForm.description = playlist.description || ''
    playlistForm.isPublic = playlist.isPublic === 1
    showCreateDialog.value = true
  } else if (command === 'delete') {
    try {
      await ElMessageBox.confirm('确定要删除这个歌单吗？删除后无法恢复。', '删除歌单', {
        type: 'warning',
        confirmButtonText: '删除',
        cancelButtonText: '取消'
      })
      await deletePlaylist(playlist.id)
      ElMessage.success('删除成功')
      loadPlaylists()
    } catch (e) {
      // cancelled or error
    }
  }
}

const handleSave = async () => {
  if (!playlistForm.name.trim()) {
    ElMessage.warning('请输入歌单名称')
    return
  }
  
  saving.value = true
  try {
    const data = {
      name: playlistForm.name,
      description: playlistForm.description,
      isPublic: playlistForm.isPublic ? 1 : 0
    }
    
    if (editingPlaylist.value) {
      await updatePlaylist(editingPlaylist.value.id, data)
      ElMessage.success('更新成功')
    } else {
      await createPlaylist(data)
      ElMessage.success('创建成功')
    }
    
    showCreateDialog.value = false
    loadPlaylists()
  } catch (e) {
    // handled
  } finally {
    saving.value = false
  }
}

const resetForm = () => {
  editingPlaylist.value = null
  playlistForm.name = ''
  playlistForm.description = ''
  playlistForm.isPublic = true
}

onMounted(() => {
  loadPlaylists()
})
</script>

<style lang="scss" scoped>
.my-playlists-page {
  padding-bottom: 32px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
  padding: 32px 40px;
  background: linear-gradient(135deg, rgba(255, 107, 107, 0.12) 0%, rgba(254, 202, 87, 0.08) 100%);
  border-radius: 20px;
  
  .header-content {
    h1 {
      font-size: 32px;
      font-weight: 800;
      color: #fff;
      margin: 0 0 8px;
    }
    
    p {
      font-size: 14px;
      color: rgba(255, 255, 255, 0.6);
      margin: 0;
    }
  }
  
  .el-button {
    background: linear-gradient(90deg, #ff6b6b 0%, #feca57 100%);
    border: none;
  }
}

.playlist-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 28px;
}

.playlist-card {
  .card-cover {
    position: relative;
    aspect-ratio: 1;
    border-radius: 16px;
    overflow: hidden;
    background: rgba(255, 255, 255, 0.05);
    cursor: pointer;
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
    
    &:hover {
      .cover-overlay {
        opacity: 1;
      }
      
      img {
        transform: scale(1.08);
      }
      
      .play-btn {
        transform: scale(1);
        opacity: 1;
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
    
    .privacy-badge {
      position: absolute;
      top: 12px;
      left: 12px;
      width: 28px;
      height: 28px;
      background: rgba(0, 0, 0, 0.6);
      backdrop-filter: blur(10px);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      
      .el-icon {
        font-size: 14px;
        color: #fff;
      }
    }
  }
  
  .card-content {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 14px 4px 0;
    
    .card-title {
      font-size: 15px;
      font-weight: 600;
      color: #fff;
      margin: 0;
      cursor: pointer;
      flex: 1;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
      
      &:hover {
        text-decoration: underline;
      }
    }
    
    .action-btn {
      width: 32px;
      height: 32px;
      background: transparent;
      border: none;
      border-radius: 50%;
      color: rgba(255, 255, 255, 0.5);
      cursor: pointer;
      display: flex;
      align-items: center;
      justify-content: center;
      transition: all 0.2s;
      
      &:hover {
        background: rgba(255, 255, 255, 0.1);
        color: #fff;
      }
    }
  }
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
    margin: 0 0 24px;
  }
  
  .el-button {
    background: linear-gradient(90deg, #ff6b6b 0%, #feca57 100%);
    border: none;
  }
}

.playlist-form-dialog {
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
    padding: 24px;
  }
  
  :deep(.el-form-item__label) {
    color: rgba(255, 255, 255, 0.8);
    font-weight: 500;
  }
  
  :deep(.el-input__wrapper) {
    background: rgba(255, 255, 255, 0.06);
    border-radius: 12px;
    box-shadow: none;
    
    &:hover {
      background: rgba(255, 255, 255, 0.1);
    }
    
    &.is-focus {
      box-shadow: 0 0 0 2px rgba(255, 107, 107, 0.3);
    }
  }
  
  :deep(.el-textarea__inner) {
    background: rgba(255, 255, 255, 0.06) !important;
    border-radius: 12px;
    border: none !important;
    color: #fff;
    box-shadow: none !important;
    
    &:hover {
      background: rgba(255, 255, 255, 0.1) !important;
    }
    
    &:focus {
      background: rgba(255, 255, 255, 0.1) !important;
      box-shadow: 0 0 0 2px rgba(255, 107, 107, 0.3) !important;
    }
    
    &::placeholder {
      color: rgba(255, 255, 255, 0.3);
    }
  }
  
  .switch-row {
    display: flex;
    align-items: center;
    gap: 12px;
    
    .switch-hint {
      font-size: 13px;
      color: rgba(255, 255, 255, 0.5);
    }
  }
  
  :deep(.el-dialog__footer) {
    padding: 16px 24px 24px;
    border-top: 1px solid rgba(255, 255, 255, 0.06);
  }
}
</style>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2>歌曲管理</h2>
      <el-button type="primary" @click="openDialog()">
        <el-icon><Plus /></el-icon>
        上传歌曲
      </el-button>
    </div>
    
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="搜索歌曲名称" clearable @keyup.enter="loadData" />
      <el-button type="primary" @click="loadData">搜索</el-button>
    </div>
    
    <div class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column label="封面" min-width="70">
          <template #default="{ row }">
            <img :src="row.cover || '/default-cover.png'" class="cover-img" />
          </template>
        </el-table-column>
        <el-table-column prop="title" label="歌曲名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="artistName" label="歌手" min-width="100" show-overflow-tooltip />
        <el-table-column prop="albumName" label="专辑" min-width="100" show-overflow-tooltip />
        <el-table-column label="时长" min-width="70" align="center">
          <template #default="{ row }">
            {{ formatDuration(row.duration) }}
          </template>
        </el-table-column>
        <el-table-column prop="playCount" label="播放次数" min-width="90" align="center" />
        <el-table-column label="标签" min-width="70" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.tag === 'new'" type="warning" size="small">上新</el-tag>
            <el-tag v-else-if="row.tag === 'hot'" type="danger" size="small">最热</el-tag>
            <el-tag v-else-if="row.tag === 'recommend'" type="primary" size="small">推荐</el-tag>
            <span v-else class="text-gray">-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" min-width="70" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" min-width="160" align="center">
          <template #default="{ row }">
            {{ formatDateTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="150" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button link :type="row.status === 1 ? 'warning' : 'success'" @click="toggleStatus(row)">
              {{ row.status === 1 ? '下架' : '上架' }}
            </el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="page"
          :page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="loadData"
        />
      </div>
    </div>
    
    <!-- 编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑歌曲' : '上传歌曲'" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="歌曲名称" prop="title">
          <el-input v-model="form.title" placeholder="请输入歌曲名称" />
        </el-form-item>
        <el-form-item label="歌手" prop="artistId">
          <el-select v-model="form.artistId" placeholder="请选择歌手" filterable clearable style="width: 100%">
            <el-option v-for="item in artists" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="专辑" prop="albumId">
          <el-select v-model="form.albumId" placeholder="请选择专辑" filterable clearable style="width: 100%">
            <el-option v-for="item in albums" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="音乐文件" prop="filePath">
          <el-upload
            :show-file-list="false"
            :before-upload="beforeMusicUpload"
            :http-request="handleMusicUpload"
            accept=".mp3,.wav,.flac,.aac,.ogg"
          >
            <el-button type="primary" :loading="uploading">
              <el-icon><Upload /></el-icon>
              {{ form.filePath ? '重新上传' : '上传音乐' }}
            </el-button>
          </el-upload>
          <span v-if="form.filePath" class="upload-success">
            <el-icon><CircleCheck /></el-icon> 已上传
            <span v-if="form.duration">(时长: {{ formatDuration(form.duration) }})</span>
          </span>
          <div class="upload-tip">支持格式: MP3, WAV, FLAC, AAC, OGG，最大50MB</div>
        </el-form-item>
        <el-form-item label="封面">
          <el-upload
            class="avatar-uploader"
            :show-file-list="false"
            :before-upload="beforeImageUpload"
            :http-request="handleImageUpload"
            accept=".jpg,.jpeg,.png,.gif,.webp"
          >
            <img v-if="form.cover" :src="form.cover" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="标签">
          <el-select v-model="form.tag" placeholder="选择标签（可选）" clearable style="width: 100%">
            <el-option label="上新" value="new" />
            <el-option label="最热" value="hot" />
            <el-option label="推荐" value="recommend" />
          </el-select>
        </el-form-item>
        <el-form-item label="歌词">
          <el-input v-model="form.lyrics" type="textarea" :rows="4" placeholder="请输入歌词（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getSongs, createSong, updateSong, updateSongStatus, deleteSong, getAllArtists, getAllAlbums, uploadImage, uploadMusic } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Upload, CircleCheck } from '@element-plus/icons-vue'

const tableData = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const keyword = ref('')

const dialogVisible = ref(false)
const editingId = ref(null)
const formRef = ref(null)
const submitting = ref(false)
const uploading = ref(false)

const artists = ref([])
const albums = ref([])

const form = reactive({
  title: '',
  artistId: null,
  albumId: null,
  filePath: '',
  cover: '',
  duration: 0,
  lyrics: '',
  tag: ''
})

const rules = {
  title: [{ required: true, message: '请输入歌曲名称', trigger: 'blur' }],
  filePath: [{ required: true, message: '请上传音乐文件', trigger: 'change' }]
}

// 格式化时长
const formatDuration = (seconds) => {
  if (!seconds) return '-'
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins}:${secs.toString().padStart(2, '0')}`
}

// 格式化日期时间
const formatDateTime = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  const h = String(date.getHours()).padStart(2, '0')
  const min = String(date.getMinutes()).padStart(2, '0')
  const s = String(date.getSeconds()).padStart(2, '0')
  return `${y}-${m}-${d} ${h}:${min}:${s}`
}

// 获取音频时长
const getAudioDuration = (file) => {
  return new Promise((resolve) => {
    const audio = new Audio()
    audio.src = URL.createObjectURL(file)
    audio.onloadedmetadata = () => {
      URL.revokeObjectURL(audio.src)
      resolve(Math.round(audio.duration))
    }
    audio.onerror = () => {
      resolve(0)
    }
  })
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getSongs({ page: page.value, size: pageSize.value, keyword: keyword.value })
    tableData.value = res.records
    total.value = res.total
  } catch (e) {
    // handled
  } finally {
    loading.value = false
  }
}

const loadOptions = async () => {
  try {
    const [artistRes, albumRes] = await Promise.all([getAllArtists(), getAllAlbums()])
    artists.value = artistRes
    albums.value = albumRes
  } catch (e) {
    // handled
  }
}

const openDialog = (row = null) => {
  editingId.value = row?.id || null
  if (row) {
    Object.assign(form, {
      title: row.title,
      artistId: row.artistId,
      albumId: row.albumId,
      filePath: row.filePath,
      cover: row.cover,
      duration: row.duration,
      lyrics: row.lyrics,
      tag: row.tag || ''
    })
  } else {
    Object.assign(form, {
      title: '',
      artistId: null,
      albumId: null,
      filePath: '',
      cover: '',
      duration: 0,
      lyrics: '',
      tag: ''
    })
  }
  dialogVisible.value = true
}

const beforeImageUpload = (file) => {
  const isImage = /\.(jpg|jpeg|png|gif|webp)$/i.test(file.name)
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) {
    ElMessage.error('只能上传 JPG/PNG/GIF/WEBP 格式的图片')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}

const handleImageUpload = async ({ file }) => {
  try {
    const res = await uploadImage(file)
    form.cover = res.url
    ElMessage.success('封面上传成功')
  } catch (e) {
    // handled
  }
}

const beforeMusicUpload = (file) => {
  const allowedTypes = ['mp3', 'wav', 'flac', 'aac', 'ogg']
  const ext = file.name.split('.').pop().toLowerCase()
  const isMusic = allowedTypes.includes(ext)
  const isLt50M = file.size / 1024 / 1024 < 50
  
  if (!isMusic) {
    ElMessage.error('只能上传 MP3/WAV/FLAC/AAC/OGG 格式的音乐文件')
    return false
  }
  if (!isLt50M) {
    ElMessage.error('音乐文件大小不能超过 50MB')
    return false
  }
  return true
}

const handleMusicUpload = async ({ file }) => {
  uploading.value = true
  try {
    // 获取音频时长
    const duration = await getAudioDuration(file)
    
    // 上传文件
    const res = await uploadMusic(file)
    form.filePath = res.url
    form.duration = duration
    
    ElMessage.success('音乐上传成功')
  } catch (e) {
    // handled
  } finally {
    uploading.value = false
  }
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitting.value = true
    
    if (editingId.value) {
      await updateSong(editingId.value, form)
      ElMessage.success('更新成功')
    } else {
      await createSong(form)
      ElMessage.success('创建成功')
    }
    
    dialogVisible.value = false
    loadData()
  } catch (e) {
    // handled
  } finally {
    submitting.value = false
  }
}

const toggleStatus = async (row) => {
  try {
    const newStatus = row.status === 1 ? 0 : 1
    await updateSongStatus(row.id, newStatus)
    ElMessage.success(newStatus === 1 ? '已上架' : '已下架')
    loadData()
  } catch (e) {
    // handled
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这首歌曲吗？删除后无法恢复。', '删除确认', { 
      type: 'warning',
      confirmButtonText: '确定删除',
      cancelButtonText: '取消'
    })
    await deleteSong(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    // cancelled or error
  }
}

onMounted(() => {
  loadData()
  loadOptions()
})
</script>

<style lang="scss" scoped>
.page-container {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
    
    h2 {
      margin: 0;
      font-size: 20px;
      font-weight: 600;
    }
    
    .el-button {
      border-radius: 10px;
      padding: 10px 20px;
      font-weight: 500;
    }
  }
}

.cover-img {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  object-fit: cover;
}

.upload-success {
  margin-left: 12px;
  color: #67c23a;
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}

.text-gray {
  color: #909399;
}

:deep(.el-table) {
  .el-tag {
    border-radius: 6px;
    font-weight: 500;
  }
}

:deep(.el-dialog) {
  .el-form-item {
    margin-bottom: 20px;
  }
}
</style>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2>专辑管理</h2>
      <el-button type="primary" @click="openDialog()">
        <el-icon><Plus /></el-icon>
        添加专辑
      </el-button>
    </div>
    
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="搜索专辑名称" clearable @keyup.enter="loadData" />
      <el-button type="primary" @click="loadData">搜索</el-button>
    </div>
    
    <div class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column label="封面" min-width="70">
          <template #default="{ row }">
            <img :src="row.cover || '/default-album.png'" class="cover-img" />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="专辑名称" min-width="120" show-overflow-tooltip />
        <el-table-column prop="artistName" label="歌手" min-width="100" show-overflow-tooltip />
        <el-table-column label="歌曲数" min-width="80" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="showSongs(row)">
              {{ row.songCount || 0 }} 首
            </el-button>
          </template>
        </el-table-column>
        <el-table-column label="发行日期" min-width="100" align="center">
          <template #default="{ row }">
            {{ row.releaseDate || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="150" show-overflow-tooltip />
        <el-table-column label="创建时间" min-width="160" align="center">
          <template #default="{ row }">
            {{ formatDateTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="100" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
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
    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑专辑' : '添加专辑'" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="专辑名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入专辑名称" />
        </el-form-item>
        <el-form-item label="歌手">
          <el-select v-model="form.artistId" placeholder="请选择歌手" filterable clearable style="width: 100%">
            <el-option v-for="item in artists" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="发行日期">
          <el-date-picker 
            v-model="form.releaseDate" 
            type="date" 
            placeholder="选择日期" 
            value-format="YYYY-MM-DD" 
            style="width: 100%" 
          />
        </el-form-item>
        <el-form-item label="封面">
          <el-upload
            class="avatar-uploader"
            :show-file-list="false"
            :before-upload="beforeUpload"
            :http-request="handleUpload"
            accept=".jpg,.jpeg,.png,.gif,.webp"
          >
            <img v-if="form.cover" :src="form.cover" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">保存</el-button>
      </template>
    </el-dialog>
    
    <!-- 专辑歌曲对话框 -->
    <el-dialog v-model="songsDialogVisible" :title="`${currentAlbum?.name} - 歌曲列表`" width="700px">
      <el-table :data="albumSongs" v-loading="loadingSongs" max-height="400">
        <el-table-column label="封面" width="60">
          <template #default="{ row }">
            <img :src="row.cover || '/default-cover.png'" class="cover-img-small" />
          </template>
        </el-table-column>
        <el-table-column prop="title" label="歌曲名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="artistName" label="歌手" min-width="100" show-overflow-tooltip />
        <el-table-column label="时长" width="80" align="center">
          <template #default="{ row }">
            {{ formatDuration(row.duration) }}
          </template>
        </el-table-column>
        <el-table-column prop="playCount" label="播放次数" width="100" align="center" />
      </el-table>
      <el-empty v-if="albumSongs.length === 0 && !loadingSongs" description="该专辑暂无歌曲" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getAlbums, createAlbum, updateAlbum, deleteAlbum, getAllArtists, uploadImage, getSongs } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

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

const songsDialogVisible = ref(false)
const currentAlbum = ref(null)
const albumSongs = ref([])
const loadingSongs = ref(false)

const artists = ref([])

const form = reactive({
  name: '',
  artistId: null,
  cover: '',
  releaseDate: '',
  description: ''
})

const rules = {
  name: [{ required: true, message: '请输入专辑名称', trigger: 'blur' }]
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

const loadData = async () => {
  loading.value = true
  try {
    const res = await getAlbums({ page: page.value, size: pageSize.value, keyword: keyword.value })
    tableData.value = res.records
    total.value = res.total
  } catch (e) {
    // handled
  } finally {
    loading.value = false
  }
}

const loadArtists = async () => {
  try {
    artists.value = await getAllArtists()
  } catch (e) {
    // handled
  }
}

const showSongs = async (album) => {
  currentAlbum.value = album
  songsDialogVisible.value = true
  loadingSongs.value = true
  try {
    const res = await getSongs({ page: 1, size: 100, albumId: album.id })
    albumSongs.value = res.records
  } catch (e) {
    // handled
  } finally {
    loadingSongs.value = false
  }
}

const openDialog = (row = null) => {
  editingId.value = row?.id || null
  if (row) {
    Object.assign(form, {
      name: row.name,
      artistId: row.artistId,
      cover: row.cover,
      releaseDate: row.releaseDate,
      description: row.description
    })
  } else {
    Object.assign(form, { name: '', artistId: null, cover: '', releaseDate: '', description: '' })
  }
  dialogVisible.value = true
}

const beforeUpload = (file) => {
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

const handleUpload = async ({ file }) => {
  try {
    const res = await uploadImage(file)
    form.cover = res.url
    ElMessage.success('上传成功')
  } catch (e) {
    // handled
  }
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitting.value = true
    
    if (editingId.value) {
      await updateAlbum(editingId.value, form)
      ElMessage.success('更新成功')
    } else {
      await createAlbum(form)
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

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这个专辑吗？删除后无法恢复。', '删除确认', { 
      type: 'warning',
      confirmButtonText: '确定删除',
      cancelButtonText: '取消'
    })
    await deleteAlbum(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    // cancelled or error
  }
}

onMounted(() => {
  loadData()
  loadArtists()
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

.cover-img-small {
  width: 40px;
  height: 40px;
  border-radius: 6px;
  object-fit: cover;
}
</style>

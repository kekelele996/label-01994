<template>
  <div class="app-container" v-if="userStore.isLoggedIn">
    <aside class="sidebar">
      <div class="logo">
        <div class="logo-icon">
          <el-icon :size="24"><Headset /></el-icon>
        </div>
        <span class="logo-text">Music Admin</span>
      </div>
      <el-menu
        :default-active="route.path"
        router
        background-color="transparent"
        text-color="rgba(255,255,255,0.65)"
        active-text-color="#fff"
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据概览</span>
        </el-menu-item>
        <el-menu-item index="/songs">
          <el-icon><Headset /></el-icon>
          <span>歌曲管理</span>
        </el-menu-item>
        <el-menu-item index="/artists">
          <el-icon><User /></el-icon>
          <span>歌手管理</span>
        </el-menu-item>
        <el-menu-item index="/albums">
          <el-icon><Collection /></el-icon>
          <span>专辑管理</span>
        </el-menu-item>
        <el-menu-item index="/users">
          <el-icon><UserFilled /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
      </el-menu>
      <div class="sidebar-footer">
        <span>© 2024 Music Player</span>
      </div>
    </aside>
    
    <div class="main-area">
      <header class="header">
        <div class="header-left">
          <h1 class="page-title">{{ currentTitle }}</h1>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand" trigger="click">
            <div class="user-dropdown">
              <el-avatar :size="36" class="user-avatar">
                {{ userStore.user?.nickname?.charAt(0) || 'A' }}
              </el-avatar>
              <div class="user-info">
                <span class="user-name">{{ userStore.user?.nickname || userStore.user?.username }}</span>
                <span class="user-role">管理员</span>
              </div>
              <el-icon class="dropdown-arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>
      
      <main class="content">
        <router-view />
      </main>
    </div>
  </div>
  
  <div class="login-page" v-else>
    <div class="login-bg">
      <div class="bg-shape shape-1"></div>
      <div class="bg-shape shape-2"></div>
      <div class="bg-shape shape-3"></div>
    </div>
    <div class="login-card">
      <div class="login-header">
        <div class="login-logo">
          <el-icon :size="40"><Headset /></el-icon>
        </div>
        <h2>Music Admin</h2>
        <p>音乐管理后台系统</p>
      </div>
      <el-form :model="loginForm" :rules="loginRules" ref="loginFormRef" class="login-form">
        <el-form-item prop="username">
          <el-input 
            v-model="loginForm.username" 
            placeholder="请输入用户名" 
            prefix-icon="User"
            size="large"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input 
            v-model="loginForm.password" 
            type="password" 
            placeholder="请输入密码" 
            prefix-icon="Lock"
            size="large"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item>
          <el-button 
            type="primary" 
            @click="handleLogin" 
            :loading="loginLoading" 
            size="large"
            class="login-btn"
          >
            <span v-if="!loginLoading">登 录</span>
            <span v-else>登录中...</span>
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from './stores/user'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loginFormRef = ref(null)
const loginLoading = ref(false)
const loginForm = ref({
  username: '',
  password: ''
})

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const titleMap = {
  '/dashboard': '数据概览',
  '/songs': '歌曲管理',
  '/artists': '歌手管理',
  '/albums': '专辑管理',
  '/users': '用户管理'
}

const currentTitle = computed(() => titleMap[route.path] || '管理后台')

const handleLogin = async () => {
  try {
    await loginFormRef.value.validate()
    loginLoading.value = true
    
    const res = await userStore.login(loginForm.value)
    if (res.role !== 1) {
      ElMessage.error('无管理员权限')
      userStore.logout()
      return
    }
    
    router.push('/dashboard')
  } catch (e) {
    // handled
  } finally {
    loginLoading.value = false
  }
}

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
  }
}

// 初始化
userStore.init()
</script>

<style lang="scss" scoped>
.app-container {
  display: flex;
  min-height: 100vh;
  background: #f0f2f5;
}

.sidebar {
  width: 240px;
  background: linear-gradient(180deg, #1a1a2e 0%, #16213e 100%);
  display: flex;
  flex-direction: column;
  
  .logo {
    height: 72px;
    display: flex;
    align-items: center;
    padding: 0 20px;
    gap: 12px;
    
    .logo-icon {
      width: 40px;
      height: 40px;
      background: linear-gradient(135deg, #1DB954 0%, #1ed760 100%);
      border-radius: 10px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
    }
    
    .logo-text {
      color: #fff;
      font-size: 18px;
      font-weight: 600;
      letter-spacing: 0.5px;
    }
  }
  
  .el-menu {
    border-right: none;
    flex: 1;
    padding: 12px 8px;
    
    .el-menu-item {
      height: 48px;
      line-height: 48px;
      margin: 4px 0;
      border-radius: 8px;
      transition: all 0.3s ease;
      
      &:hover {
        background: rgba(255, 255, 255, 0.08) !important;
      }
      
      &.is-active {
        background: linear-gradient(90deg, #1DB954 0%, #1ed760 100%) !important;
        color: #fff !important;
        font-weight: 500;
      }
      
      .el-icon {
        font-size: 18px;
        margin-right: 12px;
      }
    }
  }
  
  .sidebar-footer {
    padding: 16px 20px;
    color: rgba(255, 255, 255, 0.3);
    font-size: 12px;
    text-align: center;
    border-top: 1px solid rgba(255, 255, 255, 0.06);
  }
}

.main-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.header {
  height: 72px;
  background: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 32px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  
  .page-title {
    font-size: 20px;
    font-weight: 600;
    color: #1a1a2e;
    margin: 0;
  }
  
  .user-dropdown {
    display: flex;
    align-items: center;
    gap: 12px;
    cursor: pointer;
    padding: 8px 12px;
    border-radius: 8px;
    transition: background 0.2s;
    
    &:hover {
      background: #f5f5f5;
    }
    
    .user-avatar {
      background: linear-gradient(135deg, #1DB954 0%, #1ed760 100%);
      color: #fff;
      font-weight: 600;
    }
    
    .user-info {
      display: flex;
      flex-direction: column;
      
      .user-name {
        font-size: 14px;
        font-weight: 500;
        color: #333;
      }
      
      .user-role {
        font-size: 12px;
        color: #999;
      }
    }
    
    .dropdown-arrow {
      color: #999;
      font-size: 12px;
    }
  }
}

.content {
  flex: 1;
  padding: 24px 32px;
  overflow-y: auto;
  background: #f0f2f5;
}

.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  position: relative;
  overflow: hidden;
}

.login-bg {
  position: absolute;
  inset: 0;
  overflow: hidden;
  
  .bg-shape {
    position: absolute;
    border-radius: 50%;
    filter: blur(80px);
    opacity: 0.4;
  }
  
  .shape-1 {
    width: 400px;
    height: 400px;
    background: #1DB954;
    top: -100px;
    right: -100px;
    animation: float 8s ease-in-out infinite;
  }
  
  .shape-2 {
    width: 300px;
    height: 300px;
    background: #1ed760;
    bottom: -50px;
    left: -50px;
    animation: float 6s ease-in-out infinite reverse;
  }
  
  .shape-3 {
    width: 200px;
    height: 200px;
    background: #17a34a;
    top: 50%;
    left: 30%;
    animation: float 10s ease-in-out infinite;
  }
}

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-30px) rotate(5deg); }
}

.login-card {
  width: 420px;
  padding: 48px 40px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  box-shadow: 0 25px 50px rgba(0, 0, 0, 0.25);
  position: relative;
  z-index: 1;
  
  .login-header {
    text-align: center;
    margin-bottom: 36px;
    
    .login-logo {
      width: 72px;
      height: 72px;
      background: linear-gradient(135deg, #1DB954 0%, #1ed760 100%);
      border-radius: 18px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      margin: 0 auto 20px;
      box-shadow: 0 10px 30px rgba(29, 185, 84, 0.3);
    }
    
    h2 {
      font-size: 26px;
      font-weight: 700;
      color: #1a1a2e;
      margin: 0 0 8px;
    }
    
    p {
      color: #666;
      font-size: 14px;
      margin: 0;
    }
  }
  
  .login-form {
    .el-form-item {
      margin-bottom: 24px;
    }
    
    :deep(.el-input__wrapper) {
      padding: 4px 16px;
      border-radius: 10px;
      box-shadow: 0 0 0 1px #e0e0e0;
      transition: all 0.3s;
      
      &:hover {
        box-shadow: 0 0 0 1px #1DB954;
      }
      
      &.is-focus {
        box-shadow: 0 0 0 2px rgba(29, 185, 84, 0.2), 0 0 0 1px #1DB954;
      }
    }
    
    :deep(.el-input__inner) {
      height: 44px;
    }
    
    .login-btn {
      width: 100%;
      height: 48px;
      font-size: 16px;
      font-weight: 600;
      border-radius: 10px;
      background: linear-gradient(90deg, #1DB954 0%, #1ed760 100%);
      border: none;
      transition: all 0.3s;
      
      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 8px 25px rgba(29, 185, 84, 0.35);
      }
    }
  }
}
</style>

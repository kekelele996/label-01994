<template>
  <div class="app-container">
    <aside class="sidebar">
      <div class="logo">
        <div class="logo-icon">
          <svg viewBox="0 0 24 24" fill="currentColor">
            <path d="M12 3v10.55c-.59-.34-1.27-.55-2-.55-2.21 0-4 1.79-4 4s1.79 4 4 4 4-1.79 4-4V7h4V3h-6z"/>
          </svg>
        </div>
        <span class="logo-text">Melody</span>
      </div>
      
      <nav class="nav-menu">
        <div class="nav-section">
          <router-link to="/" class="nav-item">
            <div class="nav-icon">
              <el-icon><HomeFilled /></el-icon>
            </div>
            <span>发现</span>
          </router-link>
          <router-link to="/playlists" class="nav-item">
            <div class="nav-icon">
              <el-icon><Grid /></el-icon>
            </div>
            <span>歌单</span>
          </router-link>
        </div>
        
        <template v-if="userStore.isLoggedIn">
          <div class="nav-divider">
            <span>我的音乐</span>
          </div>
          <div class="nav-section">
            <router-link to="/favorites" class="nav-item">
              <div class="nav-icon heart">
                <el-icon><Star /></el-icon>
              </div>
              <span>喜欢的音乐</span>
            </router-link>
            <router-link to="/my-playlists" class="nav-item">
              <div class="nav-icon">
                <el-icon><FolderOpened /></el-icon>
              </div>
              <span>我的歌单</span>
            </router-link>
          </div>
        </template>
      </nav>
      
      <div class="sidebar-bottom">
        <div class="login-prompt" v-if="!userStore.isLoggedIn">
          <div class="prompt-bg"></div>
          <div class="prompt-content">
            <p>🎵 登录发现更多精彩</p>
            <el-button type="primary" round size="small" @click="showLogin = true">
              立即登录
            </el-button>
          </div>
        </div>
        <div class="user-card" v-else>
          <el-avatar :size="36" class="user-avatar">
            {{ userStore.user?.nickname?.charAt(0) || 'U' }}
          </el-avatar>
          <div class="user-info">
            <span class="name">{{ userStore.user?.nickname }}</span>
            <span class="tag">音乐达人</span>
          </div>
        </div>
      </div>
    </aside>
    
    <main class="main-content">
      <header class="header">
        <div class="header-left">
          <div class="nav-buttons">
            <button class="nav-btn" @click="$router.back()">
              <el-icon><ArrowLeft /></el-icon>
            </button>
            <button class="nav-btn" @click="$router.forward()">
              <el-icon><ArrowRight /></el-icon>
            </button>
          </div>
          <div class="search-box">
            <el-icon class="search-icon"><Search /></el-icon>
            <input 
              v-model="searchKeyword"
              placeholder="搜索歌曲、歌手、专辑..."
              @keyup.enter="handleSearch"
            />
          </div>
        </div>
        <div class="header-right">
          <template v-if="userStore.isLoggedIn">
            <el-dropdown @command="handleCommand" trigger="click">
              <div class="user-trigger">
                <el-avatar :size="34" class="avatar">
                  {{ userStore.user?.nickname?.charAt(0) || 'U' }}
                </el-avatar>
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
          </template>
          <template v-else>
            <el-button round size="small" @click="showLogin = true">登录</el-button>
            <el-button type="primary" round size="small" @click="showLogin = true">注册</el-button>
          </template>
        </div>
      </header>
      
      <div class="content-area">
        <router-view />
      </div>
    </main>
    
    <PlayerBar />
    <LoginDialog v-model="showLogin" />
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from './stores/user'
import PlayerBar from './components/PlayerBar.vue'
import LoginDialog from './components/LoginDialog.vue'

const router = useRouter()
const userStore = useUserStore()

const searchKeyword = ref('')
const showLogin = ref(false)

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/', query: { keyword: searchKeyword.value } })
  }
}

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
  }
}

// 监听全局showLogin事件
const handleShowLogin = () => {
  showLogin.value = true
}

onMounted(() => {
  window.addEventListener('showLogin', handleShowLogin)
})

onUnmounted(() => {
  window.removeEventListener('showLogin', handleShowLogin)
})

userStore.init()
</script>

<style lang="scss" scoped>
.app-container {
  display: flex;
  height: 100vh;
  background: #0d0d0d;
}

.sidebar {
  width: 280px;
  background: linear-gradient(180deg, #1a1a1a 0%, #0d0d0d 100%);
  padding: 20px 16px 100px;
  display: flex;
  flex-direction: column;
  border-right: 1px solid rgba(255, 255, 255, 0.04);
}

.logo {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 8px 16px 32px;
  
  .logo-icon {
    width: 46px;
    height: 46px;
    background: linear-gradient(135deg, #ff6b6b 0%, #feca57 50%, #48dbfb 100%);
    border-radius: 14px;
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: 0 8px 24px rgba(255, 107, 107, 0.3);
    
    svg {
      width: 26px;
      height: 26px;
      color: #fff;
    }
  }
  
  .logo-text {
    font-size: 24px;
    font-weight: 800;
    background: linear-gradient(135deg, #ff6b6b 0%, #feca57 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    letter-spacing: -0.5px;
  }
}

.nav-menu {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.nav-section {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.nav-divider {
  padding: 24px 16px 12px;
  
  span {
    font-size: 11px;
    font-weight: 700;
    text-transform: uppercase;
    letter-spacing: 1.5px;
    color: rgba(255, 255, 255, 0.35);
  }
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px 16px;
  color: rgba(255, 255, 255, 0.65);
  text-decoration: none;
  border-radius: 12px;
  transition: all 0.25s ease;
  font-weight: 500;
  font-size: 14px;
  
  .nav-icon {
    width: 36px;
    height: 36px;
    background: rgba(255, 255, 255, 0.06);
    border-radius: 10px;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: all 0.25s ease;
    
    .el-icon {
      font-size: 18px;
    }
    
    &.heart {
      background: linear-gradient(135deg, rgba(255, 107, 107, 0.15) 0%, rgba(255, 107, 107, 0.05) 100%);
      color: #ff6b6b;
    }
  }
  
  &:hover {
    color: #fff;
    background: rgba(255, 255, 255, 0.06);
    
    .nav-icon {
      background: rgba(255, 255, 255, 0.1);
    }
  }
  
  &.router-link-active {
    color: #fff;
    background: linear-gradient(90deg, rgba(255, 107, 107, 0.15) 0%, rgba(254, 202, 87, 0.08) 100%);
    
    .nav-icon {
      background: linear-gradient(135deg, #ff6b6b 0%, #feca57 100%);
      color: #fff;
      box-shadow: 0 4px 12px rgba(255, 107, 107, 0.3);
    }
  }
}

.sidebar-bottom {
  margin-top: auto;
  padding-top: 16px;
}

.login-prompt {
  position: relative;
  padding: 24px 20px;
  border-radius: 16px;
  overflow: hidden;
  background: linear-gradient(135deg, rgba(255, 107, 107, 0.15) 0%, rgba(254, 202, 87, 0.1) 100%);
  border: 1px solid rgba(255, 107, 107, 0.2);
  
  .prompt-bg {
    display: none;
  }
  
  .prompt-content {
    position: relative;
    text-align: center;
    
    p {
      color: rgba(255, 255, 255, 0.9);
      font-size: 14px;
      margin-bottom: 14px;
      font-weight: 500;
    }
    
    .el-button {
      background: linear-gradient(90deg, #ff6b6b 0%, #feca57 100%);
      border: none;
      font-weight: 500;
      
      &:hover {
        opacity: 0.9;
      }
    }
  }
}

.user-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: rgba(255, 255, 255, 0.04);
  border-radius: 14px;
  
  .user-avatar {
    background: linear-gradient(135deg, #ff6b6b 0%, #feca57 100%);
    color: #fff;
    font-weight: 600;
  }
  
  .user-info {
    display: flex;
    flex-direction: column;
    
    .name {
      font-size: 14px;
      font-weight: 600;
      color: #fff;
    }
    
    .tag {
      font-size: 11px;
      color: rgba(255, 255, 255, 0.4);
      margin-top: 2px;
    }
  }
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: linear-gradient(180deg, #1a1a1a 0%, #0d0d0d 400px);
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 40px;
  
  .header-left {
    display: flex;
    align-items: center;
    gap: 20px;
  }
  
  .nav-buttons {
    display: flex;
    gap: 8px;
    
    .nav-btn {
      width: 34px;
      height: 34px;
      background: rgba(255, 255, 255, 0.08);
      border: none;
      border-radius: 50%;
      color: rgba(255, 255, 255, 0.7);
      cursor: pointer;
      display: flex;
      align-items: center;
      justify-content: center;
      transition: all 0.2s;
      
      &:hover {
        background: rgba(255, 255, 255, 0.12);
        color: #fff;
      }
    }
  }
  
  .search-box {
    position: relative;
    width: 380px;
    
    .search-icon {
      position: absolute;
      left: 16px;
      top: 50%;
      transform: translateY(-50%);
      color: rgba(255, 255, 255, 0.4);
      font-size: 18px;
    }
    
    input {
      width: 100%;
      height: 44px;
      background: rgba(255, 255, 255, 0.08);
      border: 1px solid transparent;
      border-radius: 22px;
      padding: 0 20px 0 48px;
      color: #fff;
      font-size: 14px;
      outline: none;
      transition: all 0.3s;
      
      &::placeholder {
        color: rgba(255, 255, 255, 0.35);
      }
      
      &:focus {
        background: rgba(255, 255, 255, 0.12);
        border-color: rgba(255, 107, 107, 0.5);
        box-shadow: 0 0 0 3px rgba(255, 107, 107, 0.1);
      }
    }
  }
  
  .header-right {
    display: flex;
    align-items: center;
    gap: 12px;
    
    .user-trigger {
      cursor: pointer;
      
      .avatar {
        background: linear-gradient(135deg, #ff6b6b 0%, #feca57 100%);
        color: #fff;
        font-weight: 600;
        transition: transform 0.2s;
        
        &:hover {
          transform: scale(1.08);
        }
      }
    }
    
    .el-button {
      border-radius: 20px;
      font-weight: 500;
      
      &:not(.el-button--primary) {
        background: transparent;
        border-color: rgba(255, 255, 255, 0.25);
        color: #fff;
        
        &:hover {
          border-color: rgba(255, 255, 255, 0.5);
          background: rgba(255, 255, 255, 0.08);
        }
      }
      
      &.el-button--primary {
        background: linear-gradient(90deg, #ff6b6b 0%, #feca57 100%);
        border: none;
        
        &:hover {
          opacity: 0.9;
        }
      }
    }
  }
}

.content-area {
  flex: 1;
  overflow-y: auto;
  padding: 0 40px 120px;
}
</style>

<template>
  <el-dialog 
    :model-value="modelValue" 
    @update:model-value="$emit('update:modelValue', $event)"
    :show-close="false"
    width="420px"
    :close-on-click-modal="false"
    class="login-dialog"
  >
    <div class="dialog-wrapper">
      <!-- 背景装饰 -->
      <div class="dialog-bg">
        <div class="bg-orb orb-1"></div>
        <div class="bg-orb orb-2"></div>
      </div>
      
      <!-- 关闭按钮 -->
      <button class="close-btn" @click="$emit('update:modelValue', false)">
        <el-icon><Close /></el-icon>
      </button>
      
      <!-- 内容 -->
      <div class="dialog-content">
        <div class="dialog-header">
          <div class="logo-icon">
            <svg viewBox="0 0 24 24" fill="currentColor">
              <path d="M12 3v10.55c-.59-.34-1.27-.55-2-.55-2.21 0-4 1.79-4 4s1.79 4 4 4 4-1.79 4-4V7h4V3h-6z"/>
            </svg>
          </div>
          <h2>{{ isLogin ? '欢迎回来' : '加入我们' }}</h2>
          <p>{{ isLogin ? '登录继续你的音乐之旅' : '创建账号开启音乐世界' }}</p>
        </div>
        
        <el-form 
          ref="formRef" 
          :model="form" 
          :rules="rules" 
          class="login-form"
        >
          <div class="form-group">
            <label>用户名</label>
            <el-form-item prop="username">
              <el-input 
                v-model="form.username" 
                placeholder="请输入用户名"
                size="large"
              />
            </el-form-item>
          </div>
          
          <div class="form-group">
            <label>密码</label>
            <el-form-item prop="password">
              <el-input 
                v-model="form.password" 
                type="password" 
                placeholder="请输入密码"
                size="large"
                show-password
                @keyup.enter="handleSubmit"
              />
            </el-form-item>
          </div>
          
          <div class="form-group" v-if="!isLogin">
            <label>昵称 <span class="optional">(选填)</span></label>
            <el-form-item prop="nickname">
              <el-input 
                v-model="form.nickname" 
                placeholder="给自己取个名字吧"
                size="large"
              />
            </el-form-item>
          </div>
          
          <button 
            type="button"
            class="submit-btn"
            @click="handleSubmit"
            :disabled="loading"
          >
            <span v-if="!loading">{{ isLogin ? '登 录' : '注 册' }}</span>
            <span v-else class="loading-text">
              <el-icon class="is-loading"><Loading /></el-icon>
              处理中...
            </span>
          </button>
        </el-form>
        
        <div class="dialog-footer">
          <span>{{ isLogin ? '还没有账号？' : '已有账号？' }}</span>
          <button class="switch-btn" @click="toggleMode">
            {{ isLogin ? '立即注册' : '去登录' }}
          </button>
        </div>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { Close, Loading } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'

const props = defineProps({
  modelValue: Boolean
})

const emit = defineEmits(['update:modelValue'])

const userStore = useUserStore()
const formRef = ref(null)
const isLogin = ref(true)
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
  nickname: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20个字符', trigger: 'blur' }
  ]
}

const toggleMode = () => {
  isLogin.value = !isLogin.value
  formRef.value?.resetFields()
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    loading.value = true
    
    if (isLogin.value) {
      await userStore.login(form)
      emit('update:modelValue', false)
    } else {
      await userStore.register(form)
      isLogin.value = true
    }
  } catch (e) {
    // validation or api error
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-dialog {
  :deep(.el-dialog) {
    background: transparent;
    box-shadow: none;
    overflow: visible;
  }
  
  :deep(.el-dialog__header) {
    display: none;
  }
  
  :deep(.el-dialog__body) {
    padding: 0;
  }
}

.dialog-wrapper {
  position: relative;
  background: linear-gradient(145deg, #1a1a1a 0%, #0d0d0d 100%);
  border-radius: 28px;
  overflow: hidden;
  box-shadow: 0 30px 60px rgba(0, 0, 0, 0.5);
}

.dialog-bg {
  position: absolute;
  inset: 0;
  overflow: hidden;
  
  .bg-orb {
    position: absolute;
    border-radius: 50%;
    filter: blur(60px);
    opacity: 0.4;
  }
  
  .orb-1 {
    width: 200px;
    height: 200px;
    background: #ff6b6b;
    top: -80px;
    right: -60px;
  }
  
  .orb-2 {
    width: 150px;
    height: 150px;
    background: #feca57;
    bottom: -40px;
    left: -40px;
  }
}

.close-btn {
  position: absolute;
  top: 20px;
  right: 20px;
  width: 36px;
  height: 36px;
  background: rgba(255, 255, 255, 0.08);
  border: none;
  border-radius: 50%;
  color: rgba(255, 255, 255, 0.6);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
  z-index: 10;
  
  .el-icon {
    font-size: 18px;
  }
  
  &:hover {
    background: rgba(255, 255, 255, 0.15);
    color: #fff;
  }
}

.dialog-content {
  position: relative;
  padding: 48px 40px;
}

.dialog-header {
  text-align: center;
  margin-bottom: 36px;
  
  .logo-icon {
    width: 72px;
    height: 72px;
    background: linear-gradient(135deg, #ff6b6b 0%, #feca57 100%);
    border-radius: 20px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 24px;
    box-shadow: 0 12px 30px rgba(255, 107, 107, 0.35);
    
    svg {
      width: 36px;
      height: 36px;
      color: #fff;
    }
  }
  
  h2 {
    font-size: 28px;
    font-weight: 700;
    color: #fff;
    margin: 0 0 8px;
  }
  
  p {
    font-size: 14px;
    color: rgba(255, 255, 255, 0.5);
    margin: 0;
  }
}

.login-form {
  .form-group {
    margin-bottom: 20px;
    
    label {
      display: block;
      font-size: 13px;
      font-weight: 500;
      color: rgba(255, 255, 255, 0.7);
      margin-bottom: 8px;
      
      .optional {
        color: rgba(255, 255, 255, 0.35);
        font-weight: 400;
      }
    }
    
    :deep(.el-form-item) {
      margin-bottom: 0;
    }
    
    :deep(.el-input__wrapper) {
      background: rgba(255, 255, 255, 0.06);
      border-radius: 14px;
      box-shadow: none;
      padding: 6px 18px;
      transition: all 0.3s;
      
      &:hover {
        background: rgba(255, 255, 255, 0.1);
      }
      
      &.is-focus {
        background: rgba(255, 255, 255, 0.1);
        box-shadow: 0 0 0 2px rgba(255, 107, 107, 0.3);
      }
      
      // 当内部 input 被自动填充时，wrapper 也要保持深色
      &:has(input:-webkit-autofill) {
        background: rgba(30, 30, 30, 1) !important;
      }
    }
    
    :deep(.el-input__inner) {
      color: #fff;
      height: 44px;
      background: transparent !important;
      
      &::placeholder {
        color: rgba(255, 255, 255, 0.3);
      }
      
      // 修复浏览器自动填充样式
      &:-webkit-autofill,
      &:-webkit-autofill:hover,
      &:-webkit-autofill:focus,
      &:-webkit-autofill:active {
        -webkit-box-shadow: 0 0 0 1000px rgba(30, 30, 30, 1) inset !important;
        -webkit-text-fill-color: #fff !important;
        transition: background-color 5000s ease-in-out 0s;
        caret-color: #fff;
        background-color: transparent !important;
      }
    }
    
    // 针对整个 input 组件的自动填充
    :deep(.el-input) {
      &:has(input:-webkit-autofill) .el-input__wrapper {
        background: rgba(30, 30, 30, 1) !important;
      }
    }
  }
  
  .submit-btn {
    width: 100%;
    height: 52px;
    background: linear-gradient(90deg, #ff6b6b 0%, #feca57 100%);
    border: none;
    border-radius: 14px;
    color: #fff;
    font-size: 16px;
    font-weight: 600;
    cursor: pointer;
    margin-top: 8px;
    transition: all 0.3s;
    
    &:hover:not(:disabled) {
      transform: translateY(-2px);
      box-shadow: 0 10px 30px rgba(255, 107, 107, 0.4);
    }
    
    &:disabled {
      opacity: 0.7;
      cursor: not-allowed;
    }
    
    .loading-text {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
    }
  }
}

.dialog-footer {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 4px;
  margin-top: 28px;
  padding-top: 28px;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
  
  span {
    color: rgba(255, 255, 255, 0.5);
    font-size: 14px;
  }
  
  .switch-btn {
    background: none;
    border: none;
    color: #ff6b6b;
    font-size: 14px;
    font-weight: 600;
    cursor: pointer;
    padding: 0;
    
    &:hover {
      text-decoration: underline;
    }
  }
}
</style>

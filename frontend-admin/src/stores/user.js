import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, getUserInfo } from '../api'
import { ElMessage } from 'element-plus'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('admin_token') || '')
  const user = ref(JSON.parse(localStorage.getItem('admin_user') || 'null'))
  
  const isLoggedIn = computed(() => !!token.value)
  
  const init = async () => {
    if (token.value) {
      try {
        const info = await getUserInfo()
        user.value = info
        localStorage.setItem('admin_user', JSON.stringify(info))
      } catch (e) {
        logout()
      }
    }
  }
  
  const login = async (form) => {
    const res = await loginApi({ ...form, clientType: 'admin' })
    token.value = res.token
    user.value = res
    localStorage.setItem('admin_token', res.token)
    localStorage.setItem('admin_user', JSON.stringify(res))
    ElMessage.success('登录成功')
    return res
  }
  
  const logout = () => {
    token.value = ''
    user.value = null
    localStorage.removeItem('admin_token')
    localStorage.removeItem('admin_user')
  }
  
  return {
    token,
    user,
    isLoggedIn,
    init,
    login,
    logout
  }
})

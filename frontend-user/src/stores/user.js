import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, register as registerApi, getUserInfo } from '../api'
import { ElMessage } from 'element-plus'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))
  
  const isLoggedIn = computed(() => !!token.value)
  
  const init = async () => {
    if (token.value) {
      try {
        const info = await getUserInfo()
        user.value = info
        localStorage.setItem('user', JSON.stringify(info))
      } catch (e) {
        logout()
      }
    }
  }
  
  const login = async (form) => {
    const res = await loginApi({ ...form, clientType: 'user' })
    token.value = res.token
    user.value = res
    localStorage.setItem('token', res.token)
    localStorage.setItem('user', JSON.stringify(res))
    ElMessage.success('登录成功')
    return res
  }
  
  const register = async (form) => {
    await registerApi(form)
    ElMessage.success('注册成功，请登录')
  }
  
  const logout = () => {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    ElMessage.success('已退出登录')
  }
  
  return {
    token,
    user,
    isLoggedIn,
    init,
    login,
    register,
    logout
  }
})

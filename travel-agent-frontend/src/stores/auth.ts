import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { UserInfo, LoginRequest, RegisterRequest } from '@/types'
import { authApiService, getToken, setToken, removeToken, isAuthenticated as checkAuth } from '@/api/auth'

export const useAuthStore = defineStore('auth', () => {
  const user = ref<UserInfo | null>(null)
  const token = ref<string | null>(getToken())
  const loading = ref(false)
  const initializing = ref(!!token.value)
  const error = ref<string | null>(null)

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => user.value?.role === 'ADMIN')
  const displayName = computed(() => user.value?.nickname || user.value?.username || '用户')

  async function login(loginData: LoginRequest) {
    loading.value = true
    error.value = null
    try {
      const response = await authApiService.login(loginData)
      token.value = response.token
      user.value = response.user
      setToken(response.token)
      return response
    } catch (err: any) {
      error.value = err.message || '登录失败，请检查用户名和密码'
      throw err
    } finally {
      loading.value = false
    }
  }

  async function register(registerData: RegisterRequest) {
    loading.value = true
    error.value = null
    try {
      const userInfo = await authApiService.register(registerData)
      return userInfo
    } catch (err: any) {
      error.value = err.message || '注册失败，请稍后重试'
      throw err
    } finally {
      loading.value = false
    }
  }

  async function fetchCurrentUser() {
    if (!token.value) return
    try {
      const userInfo = await authApiService.getCurrentUser(token.value)
      user.value = userInfo
    } catch (err) {
      console.error('获取用户信息失败:', err)
      logout()
    } finally {
      initializing.value = false
    }
  }

  function logout() {
    token.value = null
    user.value = null
    removeToken()
    initializing.value = false
  }

  function clearError() {
    error.value = null
  }

  if (token.value && !user.value) {
    fetchCurrentUser()
  }

  return {
    user,
    token,
    loading,
    initializing,
    error,
    isLoggedIn,
    isAdmin,
    displayName,
    login,
    register,
    fetchCurrentUser,
    logout,
    clearError
  }
})

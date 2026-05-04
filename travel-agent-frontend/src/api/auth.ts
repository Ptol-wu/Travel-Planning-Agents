import axios from 'axios'
import type { RegisterRequest, LoginRequest, LoginResponse, UserInfo } from '@/types'

const TOKEN_KEY = 'travel_agent_token'

const authApi = axios.create({
  baseURL: '/auth',
  timeout: 30000,
  headers: { 'Content-Type': 'application/json' }
})

authApi.interceptors.response.use(
  (response) => {
    const result = response.data
    if (result.code === 200) {
      return result.data
    }
    return Promise.reject(new Error(result.message || '请求失败'))
  },
  (error) => {
    const message = error.response?.data?.message || error.message || '请求失败'
    console.error('Auth API请求错误:', message)
    return Promise.reject(new Error(message))
  }
)

export function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY)
}

export function setToken(token: string): void {
  localStorage.setItem(TOKEN_KEY, token)
}

export function removeToken(): void {
  localStorage.removeItem(TOKEN_KEY)
}

export function isAuthenticated(): boolean {
  return !!getToken()
}

export const authApiService = {
  register(data: RegisterRequest): Promise<UserInfo> {
    return authApi.post('/register', data)
  },

  login(data: LoginRequest): Promise<LoginResponse> {
    return authApi.post('/login', data)
  },

  getCurrentUser(token: string): Promise<UserInfo> {
    return authApi.get('/me', {
      headers: { Authorization: `Bearer ${token}` }
    })
  },

  logout(): void {
    removeToken()
  }
}

export default authApiService

import axios from 'axios'
import { getToken } from './auth'
import type { TravelPlanRequest, TravelPlanResult, ProgressMessage, TravelPlanHistory } from '@/types'

const api = axios.create({
  baseURL: '/travel',
  timeout: 300000,
  headers: {
    'Content-Type': 'application/json'
  }
})

api.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

api.interceptors.response.use(
  (response) => {
    const result = response.data
    if (result.code === 200) {
      return result.data
    }
    return Promise.reject(new Error(result.message || '请求失败'))
  },
  (error) => {
    if (error.response?.status === 401) {
      console.error('认证已过期，请重新登录')
    }
    const message = error.response?.data?.message || error.message || '请求失败'
    console.error('API请求错误:', message)
    return Promise.reject(new Error(message))
  }
)

export const travelApi = {
  createPlan(request: TravelPlanRequest): Promise<TravelPlanResult> {
    return api.post('/plan', request)
  },

  createPlanStream(
    request: TravelPlanRequest,
    onProgress: (message: ProgressMessage) => void,
    onComplete: (result: TravelPlanResult) => void,
    onError: (error: Error) => void
  ): EventSource {
    const url = new URL('/api/travel/plan/stream', 'http://localhost:8080')
    const token = getToken()

    Object.keys(request).forEach(key => {
      const value = (request as any)[key]
      if (value !== undefined && value !== null) {
        url.searchParams.append(key, String(value))
      }
    })

    if (token) {
      url.searchParams.append('token', token)
    }

    console.log('[SSE] 创建连接:', url.toString())
    const eventSource = new EventSource(url.toString())

    eventSource.onopen = () => {
      console.log('[SSE] 连接已建立')
    }

    eventSource.addEventListener('progress', (event: MessageEvent) => {
      try {
        console.log('[SSE] 收到progress事件原始数据:', event.data)
        const message = JSON.parse(event.data) as ProgressMessage
        console.log('[SSE] 解析成功:', message.stage, message.progress + '%', message.message)
        onProgress(message)
      } catch (e) {
        console.error('解析进度消息失败:', e)
      }
    })

    eventSource.addEventListener('complete', (event: MessageEvent) => {
      try {
        console.log('[SSE] 收到完成事件')
        const result = JSON.parse(event.data) as TravelPlanResult
        onComplete(result)
      } catch (e) {
        console.error('解析结果数据失败:', e)
        onComplete({} as TravelPlanResult)
      }
      eventSource.close()
    })

    eventSource.addEventListener('error', (event: MessageEvent) => {
      console.error('[SSE] 连接错误:', event)
      onError(new Error('SSE连接错误'))
      eventSource.close()
    })

    eventSource.onerror = () => {
      console.error('[SSE] onerror 触发')
      onError(new Error('SSE连接错误'))
      eventSource.close()
    }

    return eventSource
  },

  getDestinations(): Promise<string[]> {
    return api.get('/destinations')
  },

  healthCheck(): Promise<string> {
    return api.get('/health')
  },

  getPlanHistory(): Promise<TravelPlanHistory[]> {
    return api.get('/history')
  },

  getPlanDetail(id: number): Promise<TravelPlanResult> {
    return api.get(`/history/${id}`)
  }
}

export default api

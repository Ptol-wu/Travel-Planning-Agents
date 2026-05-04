import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type {
  TravelPlanRequest,
  TravelPlanResult,
  ProgressMessage
} from '@/types'
import { travelApi } from '@/api'

export const useTravelStore = defineStore('travel', () => {
  const isPlanning = ref(false)
  const currentProgress = ref(0)
  const progressMessages = ref<ProgressMessage[]>([])
  const currentResult = ref<TravelPlanResult | null>(null)
  const error = ref<string | null>(null)

  const progressPercentage = computed(() => currentProgress.value)
  const hasResult = computed(() => currentResult.value !== null)
  const latestMessage = computed(() =>
    progressMessages.value.length > 0
      ? progressMessages.value[progressMessages.value.length - 1]
      : null
  )

  function resetState() {
    isPlanning.value = false
    currentProgress.value = 0
    progressMessages.value = []
    currentResult.value = null
    error.value = null
  }

  function createPlan(request: TravelPlanRequest): void {
    resetState()
    isPlanning.value = true

    addProgressMessage({
      requestId: '',
      stage: 'INIT',
      agentName: 'User',
      status: 'STARTED',
      message: '提交旅行规划请求...',
      progress: 0,
      timestamp: Date.now()
    })

    travelApi.createPlanStream(
      request,
      (message) => {
        console.log('[Store] 收到进度:', message.progress, message.stage, message.message)
        progressMessages.value.push(message)
        // 只更新进度，不回退
        if (message.progress > currentProgress.value) {
          currentProgress.value = message.progress
        }
      },
      (result: TravelPlanResult) => {
        isPlanning.value = false
        currentProgress.value = 100
        currentResult.value = result
        console.log('[Store] 规划完成，进度设为100%')
      },
      (err) => {
        error.value = err.message
        isPlanning.value = false
        console.error('[Store] 规划失败:', err.message)
      }
    )
  }

  function handleProgress(message: ProgressMessage) {
    progressMessages.value.push(message)
    if (message.progress > 0) {
      currentProgress.value = message.progress
    }
  }

  function addProgressMessage(message: ProgressMessage) {
    progressMessages.value.push(message)
  }

  function setResult(result: TravelPlanResult) {
    currentResult.value = result
  }

  return {
    isPlanning,
    currentProgress,
    progressMessages,
    currentResult,
    error,
    progressPercentage,
    hasResult,
    latestMessage,
    resetState,
    createPlan,
    setResult,
    addProgressMessage,
    handleProgress
  }
})

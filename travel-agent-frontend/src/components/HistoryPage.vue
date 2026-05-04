<template>
  <section class="history-page" aria-label="规划历史">
    <div class="page-header">
      <div class="header-left">
        <el-button text @click="$emit('back')" class="back-btn">
          <ArrowLeft :size="18" />
          返回
        </el-button>
        <div>
          <h1 class="page-title">规划历史</h1>
          <p class="page-subtitle">查看您的历史旅行规划记录</p>
        </div>
      </div>
      <el-button v-if="historyList.length > 0" type="primary" @click="fetchHistory">
        <RefreshCw :size="14" style="margin-right: 4px" /> 刷新
      </el-button>
    </div>

    <div v-if="loading" class="loading-state">
      <el-skeleton :rows="5" animated />
    </div>

    <div v-else-if="historyList.length === 0" class="empty-state">
      <div class="empty-icon">
        <Clock :size="48" />
      </div>
      <h3>暂无规划记录</h3>
      <p>您还没有创建过旅行规划，快去体验一下吧</p>
      <el-button type="primary" @click="$emit('go-plan')">
        <Plus :size="16" style="margin-right: 4px" /> 开始规划
      </el-button>
    </div>

    <div v-else class="history-list">
      <TransitionGroup name="list" tag="div" class="list-container">
        <div
          v-for="item in historyList"
          :key="item.id"
          class="history-card"
          @click="handleViewDetail(item)"
        >
          <div class="card-header">
            <div class="destination-info">
              <span class="dest-icon">✈️</span>
              <div>
                <h3 class="dest-name">{{ item.destination }}</h3>
                <p class="route-text">{{ item.departure }} → {{ item.destination }}</p>
              </div>
            </div>
            <el-tag
              :type="statusTypeMap[item.status]"
              size="small"
              effect="light"
            >
              {{ statusLabelMap[item.status] }}
            </el-tag>
          </div>

          <div class="card-body">
            <div class="info-grid">
              <div class="info-item">
                <Calendar :size="14" />
                <span>{{ formatDate(item.travelDate) }}</span>
                <span class="info-sep">·</span>
                <span>{{ item.durationDays }}天</span>
              </div>
              <div class="info-item">
                <Wallet :size="14" />
                <span>预算 ¥{{ item.budget.toLocaleString() }}</span>
              </div>
              <div class="info-item">
                <Timer :size="14" />
                <span>{{ (item.executionTimeMs / 1000).toFixed(1) }}s</span>
              </div>
            </div>

            <div v-if="item.status === 'COMPLETED'" class="cost-bar">
              <span class="cost-label">实际花费</span>
              <span class="cost-value">¥{{ item.totalCost.toLocaleString() }}</span>
              <el-progress
                :percentage="Math.min(100, Math.round((item.totalCost / item.budget) * 100))"
                :color="item.totalCost <= item.budget ? '#10B981' : '#F59E0B'"
                :stroke-width="6"
                :show-text="false"
                style="flex: 1; margin-left: 12px"
              />
            </div>
          </div>

          <div class="card-footer">
            <span class="time-text">{{ formatTimeAgo(item.createdAt) }}</span>
            <span class="view-detail">
              查看详情
              <ChevronRight :size="14" />
            </span>
          </div>
        </div>
      </TransitionGroup>
    </div>
  </section>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import {
  ArrowLeft, Clock, Plus, RefreshCw, Calendar,
  Wallet, Timer, ChevronRight
} from 'lucide-vue-next'
import { ElMessage } from 'element-plus'
import type { TravelPlanHistory } from '@/types'
import { travelApi } from '@/api'

const emit = defineEmits<{
  (e: 'back'): void
  (e: 'go-plan'): void
  (e: 'view-detail', id: number): void
}>()

const loading = ref(false)
const historyList = ref<TravelPlanHistory[]>([])

const statusTypeMap: Record<string, 'success' | 'warning' | 'info' | 'danger'> = {
  COMPLETED: 'success',
  FAILED: 'danger',
  PROCESSING: 'warning'
}

const statusLabelMap: Record<string, string> = {
  COMPLETED: '已完成',
  FAILED: '失败',
  PROCESSING: '规划中'
}

async function fetchHistory() {
  loading.value = true
  try {
    const data = await travelApi.getPlanHistory()
    historyList.value = data || []
  } catch (err: any) {
    ElMessage.error(err.message || '获取历史记录失败')
  } finally {
    loading.value = false
  }
}

function handleViewDetail(item: TravelPlanHistory) {
  if (item.status === 'COMPLETED') {
    emit('view-detail', item.id)
  } else if (item.status === 'PROCESSING') {
    ElMessage.info('该方案正在规划中，请稍后查看')
  } else {
    ElMessage.warning('该方案规划失败，请重新规划')
  }
}

function formatDate(dateStr: string): string {
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' })
}

function formatTimeAgo(dateStr: string): string {
  const now = Date.now()
  const date = new Date(dateStr).getTime()
  const diff = now - date

  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)

  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 30) return `${days}天前`
  return new Date(dateStr).toLocaleDateString('zh-CN')
}

onMounted(() => {
  fetchHistory()
})
</script>

<style scoped lang="scss">
.history-page {
  max-width: 900px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 28px;

  .header-left {
    display: flex;
    align-items: center;
    gap: 12px;
  }

  .back-btn {
    color: var(--color-text-secondary);
    font-size: 0.9rem;

    &:hover {
      color: var(--color-primary);
    }
  }

  .page-title {
    font-size: 1.6rem;
    font-weight: 700;
    color: var(--color-text-primary);
    line-height: 1.2;
  }

  .page-subtitle {
    font-size: 0.85rem;
    color: var(--color-text-muted);
    margin-top: 2px;
  }
}

.loading-state {
  padding: 40px 20px;
}

.empty-state {
  text-align: center;
  padding: 80px 20px;

  .empty-icon {
    width: 80px;
    height: 80px;
    border-radius: 50%;
    background: rgba(100, 116, 139, 0.08);
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 20px;
    color: var(--color-text-muted);
  }

  h3 {
    font-size: 1.15rem;
    color: var(--color-text-primary);
    margin-bottom: 8px;
  }

  p {
    color: var(--color-text-muted);
    margin-bottom: 24px;
  }
}

.history-list {
  .list-container {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }
}

.history-card {
  background: var(--color-bg-card);
  border: 1px solid var(--color-border-light);
  border-radius: 12px;
  padding: 18px 20px;
  cursor: pointer;
  transition: all var(--transition-fast);

  &:hover {
    border-color: var(--color-primary-light);
    box-shadow: 0 4px 16px rgba(14, 165, 233, 0.08);
    transform: translateY(-1px);
  }

  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 14px;
  }

  .destination-info {
    display: flex;
    align-items: center;
    gap: 10px;

    .dest-icon {
      font-size: 1.5rem;
    }

    .dest-name {
      font-size: 1.05rem;
      font-weight: 600;
      color: var(--color-text-primary);
    }

    .route-text {
      font-size: 0.78rem;
      color: var(--color-text-muted);
      margin-top: 2px;
    }
  }

  .card-body {
    margin-bottom: 12px;
  }

  .info-grid {
    display: flex;
    align-items: center;
    gap: 20px;
    flex-wrap: wrap;
  }

  .info-item {
    display: flex;
    align-items: center;
    gap: 5px;
    font-size: 0.82rem;
    color: var(--color-text-secondary);

    svg {
      color: var(--color-text-muted);
    }

    .info-sep {
      color: var(--color-border);
    }
  }

  .cost-bar {
    display: flex;
    align-items: center;
    margin-top: 10px;
    padding-top: 10px;
    border-top: 1px dashed var(--color-border-light);

    .cost-label {
      font-size: 0.78rem;
      color: var(--color-text-muted);
    }

    .cost-value {
      font-size: 0.85rem;
      font-weight: 600;
      color: var(--color-text-primary);
      margin-left: 8px;
      min-width: 90px;
    }
  }

  .card-footer {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .time-text {
    font-size: 0.75rem;
    color: var(--color-text-muted);
  }

  .view-detail {
    display: flex;
    align-items: center;
    gap: 2px;
    font-size: 0.82rem;
    color: var(--color-primary);
    font-weight: 500;

    &:hover {
      opacity: 0.85;
    }
  }
}

.list-enter-active,
.list-leave-active {
  transition: all 0.3s ease;
}

.list-enter-from {
  opacity: 0;
  transform: translateY(10px);
}

.list-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}
</style>

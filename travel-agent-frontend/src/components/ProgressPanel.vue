<template>
  <section class="progress-wrapper" aria-label="规划进度" role="status">
    <div class="progress-hero">
      <div class="hero-bg" aria-hidden="true"></div>
      <div class="hero-content">
        <div class="spinner-ring" aria-hidden="true">
          <svg class="ring-svg" viewBox="0 0 100 100">
            <circle class="ring-bg" cx="50" cy="50" r="45" />
            <circle 
              class="ring-progress" 
              cx="50" cy="50" r="45"
              :style="{ strokeDashoffset: ringOffset }"
            />
          </svg>
          <span class="ring-text">{{ progress }}%</span>
        </div>
        <h2>AI 正在规划你的旅程</h2>
        <p class="current-stage">{{ currentStageLabel }}</p>
        
        <div class="linear-progress">
          <div class="progress-bar" :style="{ width: progress + '%' }"></div>
        </div>
      </div>
    </div>

    <div class="progress-body">
      <div class="agent-flow" aria-label="规划流程">
        <div
          v-for="(agent, idx) in agentFlow"
          :key="idx"
          :class="['agent-node', getAgentState(agent.key)]"
        >
          <div class="node-icon">
            <component :is="agent.icon" :size="18" aria-hidden="true" />
          </div>
          <div class="node-label">{{ agent.label }}</div>
          <div v-if="idx < agentFlow.length - 1" class="node-connector" aria-hidden="true"></div>
        </div>
      </div>

      <div class="timeline-section">
        <div class="timeline-header">
          <span>实时日志</span>
          <el-tag size="small" type="info">{{ messages.length }} 条</el-tag>
        </div>
        <div class="timeline-list" ref="timelineRef" role="log" aria-live="polite" aria-relevant="additions">
          <TransitionGroup name="slide-up">
            <div
              v-for="(msg, index) in messages"
              :key="msg.timestamp + '-' + index"
              :class="['timeline-item', getStatusTheme(msg.status)]"
            >
              <div class="item-indicator">
                <Loader2 v-if="msg.status === 'IN_PROGRESS' || msg.status === 'STARTED'" :size="14" class="spin-icon" aria-hidden="true" />
                <CheckCircle2 v-else-if="msg.status === 'COMPLETED' || msg.status === 'PASSED'" :size="14" aria-hidden="true" />
                <XCircle v-else-if="msg.status === 'FAILED'" :size="14" aria-hidden="true" />
                <Circle v-else :size="14" aria-hidden="true" />
              </div>
              <div class="item-body">
                <div class="item-header">
                  <span class="agent-badge">{{ getAgentLabel(msg.agentName) }}</span>
                  <span class="item-time">{{ formatTime(msg.timestamp) }}</span>
                </div>
                <p class="item-message">{{ msg.message }}</p>
              </div>
            </div>
          </TransitionGroup>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { ref, computed, nextTick, watch, type Component } from 'vue'
import { Target, ClipboardList, Search, Wallet, CheckCircle2, Loader2, XCircle, Circle } from 'lucide-vue-next'
import type { ProgressMessage } from '@/types'

const props = defineProps<{
  messages: ProgressMessage[]
  progress: number
}>()

const timelineRef = ref<HTMLElement>()

const CIRCUMFERENCE = 2 * Math.PI * 45

const ringOffset = computed(() => {
  const percent = Math.min(100, Math.max(0, props.progress))
  return CIRCUMFERENCE - (percent / 100) * CIRCUMFERENCE
})

const agentFlow: { key: string; icon: Component; label: string }[] = [
  { key: 'ANALYSIS', icon: Target, label: '目的地分析' },
  { key: 'PLANNING', icon: ClipboardList, label: '策略规划' },
  { key: 'SEARCHING', icon: Search, label: '并行搜索' },
  { key: 'VALIDATION', icon: Wallet, label: '预算校验' },
  { key: 'COMPLETED', icon: CheckCircle2, label: '完成' }
]

const currentStageLabel = computed(() => {
  if (props.messages.length === 0) return '准备中...'
  const latest = props.messages[props.messages.length - 1]
  return latest.message
})

function getAgentState(key: string): string {
  const stages = props.messages.map(m => m.stage)
  const hasCompleted = stages.some(s => {
    if (key === 'COMPLETED') return s === 'COMPLETED'
    return s === key && props.messages.some(m => m.stage === key && m.status === 'COMPLETED')
  })
  const isActive = stages.some(s => s === key) && !hasCompleted

  if (hasCompleted) return 'completed'
  if (isActive) return 'active'
  return 'pending'
}

function getStatusTheme(status: string): string {
  switch (status) {
    case 'IN_PROGRESS':
    case 'STARTED': return 'theme-active'
    case 'COMPLETED':
    case 'PASSED': return 'theme-success'
    case 'FAILED': return 'theme-error'
    default: return ''
  }
}

function getAgentLabel(name: string): string {
  const labels: Record<string, string> = {
    'DestinationAnalysisAgent': '目的地分析',
    'TravelPlanAgent': '行程规划',
    'TransportSearchAgent': '交通搜索',
    'HotelSearchAgent': '酒店筛选',
    'ActivitySearchAgent': '活动规划',
    'BudgetValidationAgent': '预算校验',
    'ParallelAgents': '并行搜索',
    'Orchestrator': '调度中心',
    'System': '系统'
  }
  return labels[name] || name
}

function formatTime(ts: number): string {
  return new Date(ts).toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' })
}

watch(() => props.messages.length, () => {
  nextTick(() => {
    if (timelineRef.value) {
      timelineRef.value.scrollTop = timelineRef.value.scrollHeight
    }
  })
})
</script>

<style scoped lang="scss">
.progress-wrapper {
  max-width: 800px;
  margin: 0 auto;
}

.progress-hero {
  position: relative;
  padding: 40px;
  border-radius: var(--radius-xl);
  overflow: hidden;
  margin-bottom: 24px;

  .hero-bg {
    position: absolute;
    inset: 0;
    background: var(--gradient-ocean);
    opacity: 0.92;
  }

  .hero-content {
    position: relative;
    z-index: 1;
    text-align: center;
    color: white;

    .spinner-ring {
      width: 100px;
      height: 100px;
      margin: 0 auto 20px;
      position: relative;

      .ring-svg {
        width: 100%;
        height: 100%;
        transform: rotate(-90deg);
      }

      .ring-bg {
        fill: none;
        stroke: rgba(255, 255, 255, 0.2);
        stroke-width: 6;
      }

      .ring-progress {
        fill: none;
        stroke: white;
        stroke-width: 6;
        stroke-linecap: round;
        stroke-dasharray: 283;
        transition: stroke-dashoffset 0.5s ease-out;
      }

      .ring-text {
        position: absolute;
        inset: 0;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 1.2rem;
        font-weight: 700;
      }
    }

    h2 {
      font-size: 1.35rem;
      font-weight: 600;
      margin-bottom: 6px;
    }

    .current-stage {
      font-size: 0.9rem;
      opacity: 0.85;
      margin-bottom: 16px;
    }

    .linear-progress {
      width: 100%;
      max-width: 300px;
      height: 6px;
      background: rgba(255, 255, 255, 0.2);
      border-radius: 3px;
      margin: 0 auto;
      overflow: hidden;

      .progress-bar {
        height: 100%;
        background: white;
        border-radius: 3px;
        transition: width 0.5s ease-out;
        box-shadow: 0 0 10px rgba(255, 255, 255, 0.5);
      }
    }
  }
}

.progress-body {
  background: var(--color-bg-card);
  border-radius: var(--radius-xl);
  padding: 28px;
  box-shadow: var(--shadow-md);
}

.agent-flow {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0;
  margin-bottom: 28px;
  padding: 16px 0;
  overflow-x: auto;

  .agent-node {
    display: flex;
    align-items: center;
    gap: 0;
    flex-shrink: 0;

    .node-icon {
      width: 44px;
      height: 44px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      background: var(--color-border-light);
      transition: all var(--transition-normal);
    }

    .node-label {
      margin-top: 6px;
      font-size: 0.7rem;
      color: var(--color-text-muted);
      text-align: center;
      white-space: nowrap;
    }

    .node-connector {
      width: 32px;
      height: 2px;
      background: var(--color-border);
      margin: 0 4px;
      margin-bottom: 20px;
      transition: background var(--transition-normal);
    }

    &.pending {
      .node-icon { background: var(--color-border-light); opacity: 0.5; }
      .node-label { opacity: 0.5; }
    }

    &.active {
      .node-icon {
        background: var(--color-primary);
        color: white;
        box-shadow: 0 0 0 4px rgba(14, 165, 233, 0.2);
        animation: pulse-glow 2s infinite;
      }
      .node-label { color: var(--color-primary); font-weight: 600; }
      .node-connector { background: var(--color-primary-light); }
    }

    &.completed {
      .node-icon { background: var(--color-success); color: white; }
      .node-label { color: var(--color-success); }
      .node-connector { background: var(--color-success); }
    }
  }
}

.timeline-section {
  .timeline-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 16px;
    font-weight: 600;
    font-size: 0.9rem;
    color: var(--color-text-secondary);
  }

  .timeline-list {
    max-height: 320px;
    overflow-y: auto;
    padding-right: 8px;

    &::-webkit-scrollbar {
      width: 4px;
    }

    &::-webkit-scrollbar-thumb {
      background: var(--color-border);
      border-radius: 4px;
    }
  }

  .timeline-item {
    display: flex;
    gap: 12px;
    padding: 10px 0;
    border-bottom: 1px solid var(--color-border-light);

    &:last-child { border-bottom: none; }

    .item-indicator {
      width: 24px;
      height: 24px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      flex-shrink: 0;
      margin-top: 2px;

      .spin-icon {
        animation: spin 1s linear infinite;
      }
    }

    .item-body {
      flex: 1;
      min-width: 0;

      .item-header {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-bottom: 4px;

        .agent-badge {
          padding: 2px 8px;
          border-radius: 4px;
          font-size: 0.7rem;
          font-weight: 600;
          background: rgba(14, 165, 233, 0.08);
          color: var(--color-primary);
        }

        .item-time {
          font-size: 0.7rem;
          color: var(--color-text-muted);
          font-family: monospace;
        }
      }

      .item-message {
        font-size: 0.85rem;
        color: var(--color-text-secondary);
        line-height: 1.5;
      }
    }

    &.theme-active {
      .item-indicator { background: rgba(14, 165, 233, 0.08); color: var(--color-primary); }
    }

    &.theme-success {
      .item-indicator { background: rgba(34, 197, 94, 0.08); color: var(--color-success); }
    }

    &.theme-error {
      .item-indicator { background: rgba(239, 68, 68, 0.08); color: var(--color-danger); }
    }
  }
}
</style>

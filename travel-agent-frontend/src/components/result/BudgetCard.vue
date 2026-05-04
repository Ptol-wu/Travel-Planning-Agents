<template>
  <div class="budget-card">
    <div class="card-header">
      <Wallet :size="18" aria-hidden="true" class="card-icon-svg" />
      <h3>预算校验</h3>
      <span :class="['status-badge', validation.passed ? 'status-pass' : 'status-fail']">
        <CheckCircle2 v-if="validation.passed" :size="12" aria-hidden="true" />
        <XCircle v-else :size="12" aria-hidden="true" />
        {{ validation.passed ? '通过' : '超支' }}
      </span>
    </div>

    <div class="card-body">
      <div class="budget-summary">
        <div class="summary-item summary-budget">
          <span class="summary-label">总预算</span>
          <span class="summary-value">¥{{ validation.budget.toFixed(0) }}</span>
        </div>
        <div class="summary-item summary-cost">
          <span class="summary-label">总费用</span>
          <span class="summary-value">¥{{ validation.totalCost.toFixed(0) }}</span>
        </div>
        <div :class="['summary-item', validation.overBudgetPercentage > 0 ? 'summary-over' : 'summary-under']">
          <span class="summary-label">{{ validation.overBudgetPercentage > 0 ? '超出' : '结余' }}</span>
          <span class="summary-value">
            {{ Math.abs(validation.overBudgetPercentage).toFixed(1) }}%
          </span>
          <span class="summary-sub">
            (¥{{ Math.abs(validation.totalCost - validation.budget).toFixed(0) }})
          </span>
        </div>
      </div>

      <div class="breakdown-section">
        <div class="section-title">费用明细</div>
        <div class="breakdown-list">
          <div
            v-for="(value, key) in validation.breakdown"
            :key="key"
            class="breakdown-item"
          >
            <div class="breakdown-header">
              <span class="breakdown-label">{{ getBreakdownLabel(key as string) }}</span>
              <span class="breakdown-value">¥{{ value.toFixed(0) }}</span>
            </div>
            <div class="breakdown-bar">
              <div
                class="bar-fill"
                :style="{ width: getPercentage(value) + '%', background: getBreakdownColor(key as string) }"
              ></div>
            </div>
          </div>
        </div>
      </div>

      <div class="recommendation">
        <div :class="['rec-card', validation.passed ? 'rec-pass' : 'rec-warn']">
          <Lightbulb v-if="validation.passed" :size="14" aria-hidden="true" class="rec-icon-svg" />
          <AlertTriangle v-else :size="14" aria-hidden="true" class="rec-icon-svg" />
          <span>{{ validation.recommendation }}</span>
        </div>
      </div>

      <div v-if="!validation.passed" class="replan-warning">
        <div class="warning-card">
          <AlertOctagon :size="14" aria-hidden="true" class="warning-icon-svg" />
          <span>当前方案超出预算20%以上，建议调整交通、酒店或活动选择以降低成本</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { Wallet, CheckCircle2, XCircle, Lightbulb, AlertTriangle, AlertOctagon } from 'lucide-vue-next'
import type { BudgetValidationResult } from '@/types'

const props = defineProps<{
  validation: BudgetValidationResult
}>()

const maxCost = computed(() => {
  return Object.values(props.validation.breakdown).reduce((a, b) => a + b, 0)
})

function getPercentage(value: number): number {
  if (maxCost.value === 0) return 0
  return Math.round((value / maxCost.value) * 100)
}

function getBreakdownLabel(key: string): string {
  const labels: Record<string, string> = {
    transportation: '交通',
    accommodation: '住宿',
    activities: '活动',
    food: '餐饮',
    miscellaneous: '其他'
  }
  return labels[key] || key
}

function getBreakdownColor(key: string): string {
  const colors: Record<string, string> = {
    transportation: '#0EA5E9',
    accommodation: '#22C55E',
    activities: '#F59E0B',
    food: '#EF4444',
    miscellaneous: '#94A3B8'
  }
  return colors[key] || '#94A3B8'
}
</script>

<style scoped lang="scss">
.budget-card {
  background: var(--color-bg-card);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  overflow: hidden;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 16px 20px;
  border-bottom: 1px solid var(--color-border-light);

  .card-icon-svg { color: var(--color-primary); }

  h3 {
    font-size: 0.95rem;
    font-weight: 700;
    color: var(--color-text-primary);
  }

  .status-badge {
    margin-left: auto;
    padding: 4px 12px;
    border-radius: 20px;
    font-size: 0.8rem;
    font-weight: 700;
    display: flex;
    align-items: center;
    gap: 4px;

    &.status-pass {
      background: rgba(34, 197, 94, 0.1);
      color: var(--color-success);
    }

    &.status-fail {
      background: rgba(239, 68, 68, 0.1);
      color: var(--color-danger);
    }
  }
}

.card-body {
  padding: 24px;
}

.budget-summary {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  gap: 12px;
  margin-bottom: 24px;

  .summary-item {
    text-align: center;
    padding: 16px 12px;
    border-radius: var(--radius-md);

    .summary-label {
      display: block;
      font-size: 0.75rem;
      color: var(--color-text-muted);
      margin-bottom: 6px;
    }

    .summary-value {
      font-size: 1.3rem;
      font-weight: 800;
    }

    .summary-sub {
      font-size: 0.75rem;
      color: inherit;
      opacity: 0.7;
    }

    &.summary-budget {
      background: var(--gradient-hero);
      color: white;

      .summary-label { color: rgba(255, 255, 255, 0.8); }
    }

    &.summary-cost {
      background: rgba(14, 165, 233, 0.06);
      .summary-value { color: var(--color-primary); }
    }

    &.summary-over {
      background: rgba(239, 68, 68, 0.06);
      .summary-value { color: var(--color-danger); }
    }

    &.summary-under {
      background: rgba(34, 197, 94, 0.06);
      .summary-value { color: var(--color-success); }
    }
  }
}

.section-title {
  font-size: 0.8rem;
  font-weight: 600;
  color: var(--color-text-muted);
  margin-bottom: 14px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.breakdown-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
  margin-bottom: 24px;
}

.breakdown-item {
  .breakdown-header {
    display: flex;
    justify-content: space-between;
    margin-bottom: 6px;

    .breakdown-label {
      font-size: 0.85rem;
      font-weight: 500;
      color: var(--color-text-secondary);
    }

    .breakdown-value {
      font-size: 0.85rem;
      font-weight: 700;
      color: var(--color-text-primary);
    }
  }

  .breakdown-bar {
    height: 6px;
    background: var(--color-border-light);
    border-radius: 3px;
    overflow: hidden;

    .bar-fill {
      height: 100%;
      border-radius: 3px;
      transition: width var(--transition-slow);
    }
  }
}

.recommendation {
  margin-bottom: 12px;

  .rec-card {
    display: flex;
    align-items: flex-start;
    gap: 8px;
    padding: 12px 16px;
    border-radius: var(--radius-sm);
    font-size: 0.85rem;
    line-height: 1.5;

    .rec-icon-svg { flex-shrink: 0; margin-top: 2px; }

    &.rec-pass {
      background: rgba(34, 197, 94, 0.06);
      color: var(--color-success);
    }

    &.rec-warn {
      background: rgba(245, 158, 11, 0.06);
      color: var(--color-warning);
    }
  }
}

.replan-warning {
  .warning-card {
    display: flex;
    align-items: flex-start;
    gap: 8px;
    padding: 12px 16px;
    background: rgba(239, 68, 68, 0.06);
    border-radius: var(--radius-sm);
    font-size: 0.85rem;
    color: var(--color-danger);
    line-height: 1.5;

    .warning-icon-svg { flex-shrink: 0; margin-top: 2px; }
  }
}
</style>

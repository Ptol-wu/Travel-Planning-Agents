<template>
  <div class="strategy-card">
    <div class="card-header">
      <ClipboardList :size="18" aria-hidden="true" class="card-icon-svg" />
      <h3>旅行策略</h3>
    </div>

    <div class="card-body">
      <p class="strategy-overview">{{ strategy.itineraryOverview }}</p>

      <div class="preference-list">
        <div class="pref-item">
          <span class="pref-label">交通偏好</span>
          <span class="pref-value">{{ strategy.transportationPreference }}</span>
        </div>
        <div class="pref-item">
          <span class="pref-label">酒店偏好</span>
          <span class="pref-value">{{ strategy.hotelPreference }}</span>
        </div>
        <div class="pref-item">
          <span class="pref-label">活动偏好</span>
          <span class="pref-value">{{ strategy.activityPreference }}</span>
        </div>
      </div>

      <div class="budget-allocation">
        <div class="section-title">每日预算分配</div>
        <div class="allocation-grid">
          <div
            v-for="(value, key) in strategy.dailyBudgetAllocation"
            :key="key"
            class="allocation-item"
          >
            <div class="allocation-amount">¥{{ value }}</div>
            <div class="allocation-label">{{ getBudgetLabel(key as string) }}</div>
          </div>
        </div>
      </div>

      <div v-if="strategy.specialConsiderations?.length" class="considerations">
        <div class="section-title">特殊注意事项</div>
        <div
          v-for="(item, i) in strategy.specialConsiderations"
          :key="i"
          class="consideration-item"
        >
          <Lightbulb :size="14" aria-hidden="true" class="consideration-icon-svg" />
          <span>{{ item }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ClipboardList, Lightbulb } from 'lucide-vue-next'
import type { TravelPlanStrategy } from '@/types'

defineProps<{
  strategy: TravelPlanStrategy
}>()

function getBudgetLabel(key: string): string {
  const labels: Record<string, string> = {
    transportation: '交通',
    accommodation: '住宿',
    activities: '活动',
    food: '餐饮',
    miscellaneous: '其他'
  }
  return labels[key] || key
}
</script>

<style scoped lang="scss">
.strategy-card {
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
}

.card-body {
  padding: 20px;
}

.strategy-overview {
  color: var(--color-text-secondary);
  line-height: 1.7;
  font-size: 0.9rem;
  margin-bottom: 16px;
}

.preference-list {
  margin-bottom: 20px;

  .pref-item {
    display: flex;
    align-items: center;
    padding: 10px 0;
    border-bottom: 1px solid var(--color-border-light);

    &:last-child { border-bottom: none; }

    .pref-label {
      width: 80px;
      flex-shrink: 0;
      font-size: 0.8rem;
      color: var(--color-text-muted);
      font-weight: 600;
    }

    .pref-value {
      font-size: 0.9rem;
      color: var(--color-text-primary);
      font-weight: 500;
    }
  }
}

.section-title {
  font-size: 0.8rem;
  font-weight: 600;
  color: var(--color-text-muted);
  margin-bottom: 12px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.allocation-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(90px, 1fr));
  gap: 10px;
  margin-bottom: 20px;

  .allocation-item {
    text-align: center;
    padding: 14px 8px;
    background: var(--color-bg);
    border-radius: var(--radius-sm);

    .allocation-amount {
      font-size: 1.15rem;
      font-weight: 700;
      color: var(--color-primary);
    }

    .allocation-label {
      margin-top: 4px;
      font-size: 0.75rem;
      color: var(--color-text-muted);
    }
  }
}

.considerations {
  .consideration-item {
    display: flex;
    align-items: flex-start;
    gap: 8px;
    padding: 8px 12px;
    background: rgba(245, 158, 11, 0.06);
    border-radius: var(--radius-sm);
    margin-bottom: 8px;
    font-size: 0.85rem;
    color: var(--color-text-secondary);

    .consideration-icon-svg { flex-shrink: 0; color: var(--color-warning); margin-top: 2px; }
  }
}
</style>

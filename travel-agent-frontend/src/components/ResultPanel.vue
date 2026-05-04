<template>
  <section class="result-wrapper" aria-label="旅行规划结果">
    <div class="result-hero" :class="result.budgetValidation.passed ? 'hero-success' : 'hero-warning'">
      <div class="hero-bg" aria-hidden="true"></div>
      <div class="hero-content">
        <div class="hero-icon" aria-hidden="true">
          <CheckCircle2 v-if="result.budgetValidation.passed" :size="48" />
          <AlertTriangle v-else :size="48" />
        </div>
        <h2>{{ result.budgetValidation.passed ? '旅行方案规划完成' : '方案已生成，预算需调整' }}</h2>
        <div class="hero-stats">
          <div class="stat">
            <span class="stat-value">{{ (result.executionTimeMs / 1000).toFixed(1) }}s</span>
            <span class="stat-label">规划耗时</span>
          </div>
          <div class="stat-divider" aria-hidden="true"></div>
          <div class="stat">
            <span class="stat-value">¥{{ result.budgetValidation.totalCost.toFixed(0) }}</span>
            <span class="stat-label">总费用</span>
          </div>
          <div class="stat-divider" aria-hidden="true"></div>
          <div class="stat">
            <span class="stat-value">{{ result.replanCount }}</span>
            <span class="stat-label">调整次数</span>
          </div>
        </div>
      </div>
    </div>

    <div class="result-body">
      <el-tabs v-model="activeTab" class="result-tabs">
        <el-tab-pane name="overview">
          <template #label>
            <span class="tab-label"><LayoutGrid :size="14" aria-hidden="true" /> 概览</span>
          </template>
          <div class="overview-grid">
            <DestinationCard :analysis="result.destinationAnalysis" />
            <StrategyCard :strategy="result.strategy" />
          </div>
        </el-tab-pane>

        <el-tab-pane name="transport">
          <template #label>
            <span class="tab-label"><TrainFront :size="14" aria-hidden="true" /> 交通</span>
          </template>
          <TransportCard :options="result.transportationOptions" />
        </el-tab-pane>

        <el-tab-pane name="hotel">
          <template #label>
            <span class="tab-label"><Building2 :size="14" aria-hidden="true" /> 住宿</span>
          </template>
          <HotelCard :hotel="result.hotelOption" />
        </el-tab-pane>

        <el-tab-pane name="itinerary">
          <template #label>
            <span class="tab-label"><CalendarDays :size="14" aria-hidden="true" /> 行程</span>
          </template>
          <ItineraryCard :itinerary="result.dailyItinerary" />
        </el-tab-pane>

        <el-tab-pane name="budget">
          <template #label>
            <span class="tab-label"><Wallet :size="14" aria-hidden="true" /> 预算</span>
          </template>
          <BudgetCard :validation="result.budgetValidation" />
        </el-tab-pane>
      </el-tabs>

      <div class="result-actions">
        <el-button type="primary" size="large" @click="$emit('reset')" class="action-btn" aria-label="重新规划">
          <RefreshCw :size="16" aria-hidden="true" />
          重新规划
        </el-button>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { CheckCircle2, AlertTriangle, LayoutGrid, TrainFront, Building2, CalendarDays, Wallet, RefreshCw } from 'lucide-vue-next'
import type { TravelPlanResult } from '@/types'
import DestinationCard from './result/DestinationCard.vue'
import StrategyCard from './result/StrategyCard.vue'
import TransportCard from './result/TransportCard.vue'
import HotelCard from './result/HotelCard.vue'
import ItineraryCard from './result/ItineraryCard.vue'
import BudgetCard from './result/BudgetCard.vue'

defineProps<{
  result: TravelPlanResult
}>()

defineEmits<{
  (e: 'reset'): void
}>()

const activeTab = ref('overview')
</script>

<style scoped lang="scss">
.result-wrapper {
  max-width: 960px;
  margin: 0 auto;
}

.result-hero {
  position: relative;
  padding: 40px;
  border-radius: var(--radius-xl);
  overflow: hidden;
  margin-bottom: 24px;

  .hero-bg {
    position: absolute;
    inset: 0;
  }

  &.hero-success .hero-bg {
    background: var(--gradient-forest);
    opacity: 0.92;
  }

  &.hero-warning .hero-bg {
    background: var(--gradient-sunset);
    opacity: 0.92;
  }

  .hero-content {
    position: relative;
    z-index: 1;
    text-align: center;
    color: white;

    .hero-icon {
      margin-bottom: 12px;
    }

    h2 {
      font-size: 1.5rem;
      font-weight: 700;
      margin-bottom: 24px;
    }

    .hero-stats {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 24px;

      .stat {
        text-align: center;

        .stat-value {
          display: block;
          font-size: 1.5rem;
          font-weight: 700;
        }

        .stat-label {
          font-size: 0.8rem;
          opacity: 0.8;
        }
      }

      .stat-divider {
        width: 1px;
        height: 36px;
        background: rgba(255, 255, 255, 0.3);
      }
    }
  }
}

.result-body {
  background: var(--color-bg-card);
  border-radius: var(--radius-xl);
  padding: 8px;
  box-shadow: var(--shadow-md);
}

.overview-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  padding: 16px;
}

.tab-label {
  display: flex;
  align-items: center;
  gap: 6px;
}

.result-tabs {
  :deep(.el-tabs__header) {
    margin: 0;
    background: transparent;
    padding: 8px 8px 0;
  }

  :deep(.el-tabs__item) {
    font-weight: 600;
    font-size: 0.9rem;
    border-radius: var(--radius-sm) var(--radius-sm) 0 0 !important;
    border: none !important;
    cursor: pointer;

    &.is-active {
      background: var(--color-bg-card);
    }

    &:focus-visible {
      outline: 2px solid var(--color-primary-light);
      outline-offset: -2px;
      border-radius: var(--radius-sm);
    }
  }

  :deep(.el-tabs__content) {
    padding: 0;
  }

  :deep(.el-tab-pane) {
    padding: 0;
  }
}

.result-actions {
  display: flex;
  justify-content: center;
  padding: 24px;

  .action-btn {
    min-width: 200px;
    height: 48px;
    font-size: 1rem;
    display: flex;
    align-items: center;
    gap: 8px;
  }
}

@media (max-width: 768px) {
  .overview-grid {
    grid-template-columns: 1fr;
  }

  .result-hero .hero-content .hero-stats {
    gap: 16px;

    .stat .stat-value {
      font-size: 1.2rem;
    }
  }
}
</style>

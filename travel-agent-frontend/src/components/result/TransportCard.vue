<template>
  <div class="transport-card">
    <div class="card-header">
      <TrainFront :size="18" aria-hidden="true" class="card-icon-svg" />
      <h3>交通方案</h3>
    </div>

    <div class="card-body">
      <div class="transport-list">
        <div
          v-for="(option, idx) in options"
          :key="idx"
          class="transport-item"
        >
          <div class="transport-type">
            <span :class="['type-badge', getTypeClass(option.type)]">{{ option.type }}</span>
          </div>

          <div class="transport-route">
            <div class="route-text">{{ option.route }}</div>
            <div class="route-meta">
              <span>{{ option.departureTime }} → {{ option.arrivalTime }}</span>
              <span class="duration">{{ option.duration }}</span>
            </div>
          </div>

          <div class="transport-provider">
            <span class="provider-name">{{ option.provider }}</span>
            <el-rate :model-value="option.rating" disabled :size="12" />
          </div>

          <div class="transport-price">
            <span class="price">¥{{ option.price }}</span>
            <span class="price-unit">/人</span>
          </div>
        </div>
      </div>

      <div class="transport-notice">
        <Info :size="14" aria-hidden="true" class="notice-icon-svg" />
        <span>以上为单程价格，往返费用请按双倍计算</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { TrainFront, Info } from 'lucide-vue-next'
import type { TransportationOption } from '@/types'

defineProps<{
  options: TransportationOption[]
}>()

function getTypeClass(type: string): string {
  const map: Record<string, string> = {
    '飞机': 'type-plane',
    '高铁': 'type-train',
    '火车': 'type-rail',
    '汽车': 'type-bus'
  }
  return map[type] || 'type-default'
}
</script>

<style scoped lang="scss">
.transport-card {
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

.transport-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 16px;
}

.transport-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: var(--color-bg);
  border-radius: var(--radius-md);
  transition: background var(--transition-fast), box-shadow var(--transition-fast);
  cursor: pointer;

  &:hover {
    background: rgba(14, 165, 233, 0.04);
    box-shadow: var(--shadow-sm);
  }

  .type-badge {
    padding: 4px 12px;
    border-radius: 20px;
    font-size: 0.8rem;
    font-weight: 600;
    white-space: nowrap;

    &.type-plane { background: rgba(239, 68, 68, 0.08); color: var(--color-danger); }
    &.type-train { background: rgba(14, 165, 233, 0.08); color: var(--color-primary); }
    &.type-rail { background: rgba(245, 158, 11, 0.08); color: var(--color-warning); }
    &.type-bus { background: rgba(34, 197, 94, 0.08); color: var(--color-success); }
    &.type-default { background: rgba(148, 163, 184, 0.08); color: var(--color-text-muted); }
  }

  .transport-route {
    flex: 1;
    min-width: 0;

    .route-text {
      font-weight: 600;
      color: var(--color-text-primary);
      font-size: 0.95rem;
      margin-bottom: 4px;
    }

    .route-meta {
      display: flex;
      align-items: center;
      gap: 12px;
      font-size: 0.8rem;
      color: var(--color-text-muted);

      .duration {
        padding: 2px 8px;
        background: var(--color-border-light);
        border-radius: 4px;
      }
    }
  }

  .transport-provider {
    text-align: center;
    min-width: 80px;

    .provider-name {
      display: block;
      font-size: 0.8rem;
      color: var(--color-text-secondary);
      margin-bottom: 2px;
    }
  }

  .transport-price {
    text-align: right;
    min-width: 80px;

    .price {
      font-size: 1.25rem;
      font-weight: 700;
      color: var(--color-accent);
    }

    .price-unit {
      font-size: 0.75rem;
      color: var(--color-text-muted);
    }
  }
}

.transport-notice {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 14px;
  background: rgba(14, 165, 233, 0.06);
  border-radius: var(--radius-sm);
  font-size: 0.8rem;
  color: var(--color-text-secondary);

  .notice-icon-svg { flex-shrink: 0; color: var(--color-info); }
}
</style>

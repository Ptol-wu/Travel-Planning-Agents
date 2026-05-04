<template>
  <div class="itinerary-card">
    <div class="card-header">
      <CalendarDays :size="18" aria-hidden="true" class="card-icon-svg" />
      <h3>每日行程安排</h3>
      <div class="header-badge">{{ itinerary.length }}天 · ¥{{ totalActivityCost }}</div>
    </div>

    <div class="card-body">
      <div class="day-list">
        <div
          v-for="day in itinerary"
          :key="day.day"
          class="day-block"
        >
          <div class="day-header">
            <div class="day-badge">Day {{ day.day }}</div>
            <div class="day-date">{{ day.date }}</div>
            <div class="day-theme">{{ day.theme }}</div>
            <div class="day-cost">¥{{ day.totalCost }}</div>
          </div>

          <div class="activity-list">
            <div
              v-for="(activity, actIdx) in day.activities"
              :key="actIdx"
              class="activity-row"
            >
              <div class="activity-time-col">
                <div class="time-start">{{ activity.startTime }}</div>
                <div class="time-line"></div>
                <div class="time-end">{{ activity.endTime }}</div>
              </div>

              <div class="activity-content">
                <div class="activity-name">{{ activity.name }}</div>
                <div class="activity-desc">{{ activity.description }}</div>
                <div class="activity-meta">
                  <span :class="['activity-type', getTypeClass(activity.type)]">{{ activity.type }}</span>
                  <span class="activity-location"><MapPin :size="12" aria-hidden="true" /> {{ activity.location }}</span>
                  <span v-if="activity.cost > 0" class="activity-cost">¥{{ activity.cost }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { CalendarDays, MapPin } from 'lucide-vue-next'
import type { DailyActivityPlan } from '@/types'

const props = defineProps<{
  itinerary: DailyActivityPlan[]
}>()

const totalActivityCost = computed(() => {
  return props.itinerary.reduce((sum, day) => sum + day.totalCost, 0)
})

function getTypeClass(type: string): string {
  const map: Record<string, string> = {
    '交通': 'type-transport',
    '观光': 'type-sight',
    '文化': 'type-culture',
    '餐饮': 'type-food',
    '娱乐': 'type-fun',
    '购物': 'type-shop',
    '体验': 'type-exp'
  }
  return map[type] || 'type-default'
}
</script>

<style scoped lang="scss">
.itinerary-card {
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

  .header-badge {
    margin-left: auto;
    padding: 4px 12px;
    background: var(--color-bg);
    border-radius: 20px;
    font-size: 0.75rem;
    font-weight: 600;
    color: var(--color-text-secondary);
  }
}

.card-body {
  padding: 20px;
}

.day-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.day-block {
  background: var(--color-bg);
  border-radius: var(--radius-md);
  overflow: hidden;

  .day-header {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 12px 16px;
    background: rgba(14, 165, 233, 0.04);
    border-bottom: 1px solid var(--color-border-light);

    .day-badge {
      padding: 3px 10px;
      background: var(--color-primary);
      color: white;
      border-radius: 4px;
      font-size: 0.75rem;
      font-weight: 700;
    }

    .day-date {
      font-size: 0.8rem;
      color: var(--color-text-muted);
    }

    .day-theme {
      font-weight: 600;
      color: var(--color-text-primary);
      font-size: 0.9rem;
    }

    .day-cost {
      margin-left: auto;
      font-weight: 700;
      color: var(--color-accent);
      font-size: 0.9rem;
    }
  }
}

.activity-list {
  padding: 12px 16px;
}

.activity-row {
  display: flex;
  gap: 16px;
  padding: 10px 0;
  border-bottom: 1px dashed var(--color-border-light);

  &:last-child { border-bottom: none; }

  .activity-time-col {
    width: 56px;
    flex-shrink: 0;
    display: flex;
    flex-direction: column;
    align-items: center;

    .time-start,
    .time-end {
      font-size: 0.75rem;
      color: var(--color-text-muted);
      font-family: monospace;
      font-weight: 600;
    }

    .time-line {
      width: 1px;
      flex: 1;
      min-height: 16px;
      background: var(--color-border);
      margin: 4px 0;
    }
  }

  .activity-content {
    flex: 1;

    .activity-name {
      font-weight: 600;
      color: var(--color-text-primary);
      font-size: 0.9rem;
      margin-bottom: 4px;
    }

    .activity-desc {
      font-size: 0.8rem;
      color: var(--color-text-secondary);
      line-height: 1.5;
      margin-bottom: 6px;
    }

    .activity-meta {
      display: flex;
      align-items: center;
      gap: 10px;
      font-size: 0.75rem;

      .activity-type {
        padding: 2px 8px;
        border-radius: 4px;
        font-weight: 600;

        &.type-transport { background: rgba(14, 165, 233, 0.08); color: var(--color-primary); }
        &.type-sight { background: rgba(34, 197, 94, 0.08); color: var(--color-success); }
        &.type-culture { background: rgba(245, 158, 11, 0.08); color: var(--color-warning); }
        &.type-food { background: rgba(239, 68, 68, 0.08); color: var(--color-danger); }
        &.type-fun { background: rgba(14, 165, 233, 0.08); color: var(--color-info); }
        &.type-shop { background: rgba(14, 165, 233, 0.08); color: var(--color-primary); }
        &.type-exp { background: rgba(34, 197, 94, 0.08); color: var(--color-success); }
        &.type-default { background: rgba(148, 163, 184, 0.08); color: var(--color-text-muted); }
      }

      .activity-location {
        display: flex;
        align-items: center;
        gap: 2px;
        color: var(--color-text-muted);
      }

      .activity-cost {
        color: var(--color-accent);
        font-weight: 600;
      }
    }
  }
}
</style>

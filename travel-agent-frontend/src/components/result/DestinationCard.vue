<template>
  <div class="destination-card">
    <div class="card-header">
      <MapPin :size="18" aria-hidden="true" class="card-icon-svg" />
      <h3>目的地分析</h3>
    </div>

    <div class="card-body">
      <div class="dest-title">{{ analysis.destinationName }}</div>
      <p class="dest-overview">{{ analysis.overview }}</p>

      <div class="info-row">
        <div class="info-item">
          <span class="info-label">最佳季节</span>
          <span class="info-value">{{ analysis.bestTravelSeason }}</span>
        </div>
        <div class="info-item highlight">
          <span class="info-label">日均消费</span>
          <span class="info-value">¥{{ analysis.averageDailyBudget }}</span>
        </div>
      </div>

      <div class="tag-section">
        <div class="tag-title">必去景点</div>
        <div class="tag-list">
          <span v-for="(attr, i) in analysis.mustVisitAttractions" :key="i" class="tag tag-primary">
            {{ attr }}
          </span>
        </div>
      </div>

      <div class="tag-section">
        <div class="tag-title">推荐活动</div>
        <div class="tag-list">
          <span v-for="(act, i) in analysis.recommendedActivities" :key="i" class="tag tag-success">
            {{ act }}
          </span>
        </div>
      </div>

      <div class="info-row">
        <div class="info-item full">
          <span class="info-label">天气概况</span>
          <span class="info-value">{{ analysis.weatherForecast }}</span>
        </div>
      </div>

      <el-collapse class="detail-collapse">
        <el-collapse-item title="文化注意事项" name="cultural">
          <ul class="note-list">
            <li v-for="(note, i) in analysis.culturalNotes" :key="i">{{ note }}</li>
          </ul>
        </el-collapse-item>
        <el-collapse-item title="安全提示" name="safety">
          <ul class="note-list">
            <li v-for="(tip, i) in analysis.safetyTips" :key="i">{{ tip }}</li>
          </ul>
        </el-collapse-item>
      </el-collapse>
    </div>
  </div>
</template>

<script setup lang="ts">
import { MapPin } from 'lucide-vue-next'
import type { DestinationAnalysisReport } from '@/types'

defineProps<{
  analysis: DestinationAnalysisReport
}>()
</script>

<style scoped lang="scss">
.destination-card {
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

.dest-title {
  font-size: 1.3rem;
  font-weight: 700;
  color: var(--color-text-primary);
  margin-bottom: 8px;
}

.dest-overview {
  color: var(--color-text-secondary);
  line-height: 1.7;
  font-size: 0.9rem;
  margin-bottom: 16px;
}

.info-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-bottom: 16px;

  .info-item {
    padding: 12px;
    background: var(--color-bg);
    border-radius: var(--radius-sm);

    &.full { grid-column: 1 / -1; }
    &.highlight .info-value { color: var(--color-accent); font-weight: 700; }

    .info-label {
      display: block;
      font-size: 0.75rem;
      color: var(--color-text-muted);
      margin-bottom: 4px;
    }

    .info-value {
      font-size: 0.95rem;
      font-weight: 600;
      color: var(--color-text-primary);
    }
  }
}

.tag-section {
  margin-bottom: 16px;

  .tag-title {
    font-size: 0.8rem;
    font-weight: 600;
    color: var(--color-text-muted);
    margin-bottom: 8px;
    text-transform: uppercase;
    letter-spacing: 0.5px;
  }

  .tag-list {
    display: flex;
    flex-wrap: wrap;
    gap: 6px;
  }

  .tag {
    padding: 4px 12px;
    border-radius: 20px;
    font-size: 0.8rem;
    font-weight: 500;

    &.tag-primary {
      background: rgba(14, 165, 233, 0.08);
      color: var(--color-primary);
    }

    &.tag-success {
      background: rgba(34, 197, 94, 0.08);
      color: var(--color-success);
    }
  }
}

.detail-collapse {
  border: none;
  margin-top: 8px;

  :deep(.el-collapse-item__header) {
    font-size: 0.85rem;
    font-weight: 600;
    color: var(--color-text-secondary);
    border-bottom-color: var(--color-border-light);
    cursor: pointer;
  }
}

.note-list {
  padding-left: 16px;
  font-size: 0.85rem;
  color: var(--color-text-secondary);
  line-height: 1.8;
}
</style>

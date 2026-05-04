<template>
  <div class="hotel-card">
    <div class="card-header">
      <Building2 :size="18" aria-hidden="true" class="card-icon-svg" />
      <h3>住宿方案</h3>
    </div>

    <div class="card-body" v-if="hotel">
      <div class="hotel-main">
        <div class="hotel-info">
          <h4 class="hotel-name">{{ hotel.name }}</h4>
          <div class="hotel-stars">
            <el-rate :model-value="hotel.starRating" disabled :max="5" :size="14" />
            <span class="star-text">{{ hotel.starRating }}星级</span>
          </div>
          <div class="hotel-location">
            <MapPin :size="14" aria-hidden="true" />
            <span>{{ hotel.location }}</span>
          </div>
        </div>

        <div class="hotel-price-block">
          <span class="price-symbol">¥</span>
          <span class="price-value">{{ hotel.pricePerNight }}</span>
          <span class="price-unit">/晚</span>
        </div>
      </div>

      <div class="hotel-divider"></div>

      <div class="hotel-stats">
        <div class="stat-item">
          <span class="stat-value">{{ hotel.rating }}</span>
          <span class="stat-label">评分</span>
        </div>
        <div class="stat-item">
          <span class="stat-value">{{ hotel.reviewCount }}</span>
          <span class="stat-label">评论</span>
        </div>
      </div>

      <div class="amenities-section">
        <div class="section-title">设施服务</div>
        <div class="amenities-list">
          <span v-for="(amenity, i) in hotel.amenities" :key="i" class="amenity-tag">
            {{ amenity }}
          </span>
        </div>
      </div>
    </div>

    <div class="card-body empty-state" v-else>
      <Building2 :size="40" aria-hidden="true" class="empty-icon-svg" />
      <p>暂无酒店推荐</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Building2, MapPin } from 'lucide-vue-next'
import type { HotelOption } from '@/types'

defineProps<{
  hotel: HotelOption | null
}>()
</script>

<style scoped lang="scss">
.hotel-card {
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
  padding: 24px;
}

.hotel-main {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;

  .hotel-info {
    .hotel-name {
      font-size: 1.15rem;
      font-weight: 700;
      color: var(--color-text-primary);
      margin-bottom: 8px;
    }

    .hotel-stars {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 10px;

      .star-text {
        font-size: 0.8rem;
        color: var(--color-text-muted);
      }
    }

    .hotel-location {
      display: flex;
      align-items: center;
      gap: 4px;
      font-size: 0.85rem;
      color: var(--color-text-muted);
    }
  }

  .hotel-price-block {
    text-align: right;
    flex-shrink: 0;

    .price-symbol {
      font-size: 1rem;
      font-weight: 600;
      color: var(--color-accent);
      vertical-align: top;
    }

    .price-value {
      font-size: 2rem;
      font-weight: 800;
      color: var(--color-accent);
      line-height: 1;
    }

    .price-unit {
      font-size: 0.8rem;
      color: var(--color-text-muted);
    }
  }
}

.hotel-divider {
  height: 1px;
  background: var(--color-border-light);
  margin: 20px 0;
}

.hotel-stats {
  display: flex;
  gap: 32px;
  margin-bottom: 20px;

  .stat-item {
    text-align: center;

    .stat-value {
      display: block;
      font-size: 1.3rem;
      font-weight: 700;
      color: var(--color-primary);
    }

    .stat-label {
      font-size: 0.75rem;
      color: var(--color-text-muted);
    }
  }
}

.section-title {
  font-size: 0.8rem;
  font-weight: 600;
  color: var(--color-text-muted);
  margin-bottom: 10px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.amenities-list {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;

  .amenity-tag {
    padding: 4px 12px;
    background: var(--color-bg);
    border-radius: 20px;
    font-size: 0.8rem;
    color: var(--color-text-secondary);
    font-weight: 500;
  }
}

.empty-state {
  text-align: center;
  padding: 48px 24px;
  color: var(--color-text-muted);

  .empty-icon-svg { margin-bottom: 12px; color: var(--color-text-muted); }
  p { font-size: 0.9rem; }
}
</style>

<template>
  <div class="landing-page">
    <section class="hero">
      <div class="hero-bg">
        <div class="hero-circle hero-circle-1"></div>
        <div class="hero-circle hero-circle-2"></div>
        <div class="hero-circle hero-circle-3"></div>
      </div>
      <div class="hero-content">
        <div class="hero-badge">
          <Sparkles :size="14" />
          <span>AI 智能规划</span>
        </div>
        <h1 class="hero-title">
          智能旅行规划
          <span class="hero-title-accent">一键生成完美行程</span>
        </h1>
        <p class="hero-desc">
          自动分析目的地特色、搜索最优交通与住宿、规划每日精彩行程、验证预算合理性，为您量身定制专属旅行方案。
        </p>
        <div class="hero-actions">
          <el-button type="primary" size="large" class="hero-btn-primary" @click="$emit('go-auth', 'register')">
            免费开始
            <ArrowRight :size="18" style="margin-left: 6px" />
          </el-button>
          <el-button size="large" class="hero-btn-secondary" @click="scrollToFeatures">
            了解更多
            <ChevronDown :size="18" style="margin-left: 4px" />
          </el-button>
        </div>
        <div class="hero-stats">
          <div class="stat-item">
            <span class="stat-value">6</span>
            <span class="stat-label">智能模块</span>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <span class="stat-value">5+</span>
            <span class="stat-label">热门城市</span>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <span class="stat-value">30s</span>
            <span class="stat-label">生成方案</span>
          </div>
        </div>
      </div>
    </section>

    <section ref="featuresRef" class="features">
      <div class="section-header">
        <span class="section-tag">核心能力</span>
        <h2 class="section-title">六大核心功能</h2>
        <p class="section-desc">每个模块专注一个领域，协同为您打造最优旅行方案</p>
      </div>
      <div class="feature-grid">
        <div v-for="feature in features" :key="feature.title" class="feature-card">
          <div class="feature-icon" :style="{ background: feature.gradient }">
            <component :is="feature.icon" :size="24" color="#fff" />
          </div>
          <h3 class="feature-title">{{ feature.title }}</h3>
          <p class="feature-desc">{{ feature.desc }}</p>
        </div>
      </div>
    </section>

    <section class="workflow">
      <div class="section-header">
        <span class="section-tag">使用流程</span>
        <h2 class="section-title">三步开启智能旅行</h2>
      </div>
      <div class="workflow-steps">
        <div v-for="(step, index) in workflowSteps" :key="step.title" class="workflow-step">
          <div class="step-number">{{ index + 1 }}</div>
          <div class="step-content">
            <h3>{{ step.title }}</h3>
            <p>{{ step.desc }}</p>
          </div>
          <ArrowRight v-if="index < workflowSteps.length - 1" :size="20" class="step-arrow" />
        </div>
      </div>
    </section>

    <section class="destinations">
      <div class="section-header">
        <span class="section-tag">热门目的地</span>
        <h2 class="section-title">探索中国之美</h2>
      </div>
      <div class="dest-grid">
        <div v-for="dest in destinations" :key="dest.name" class="dest-card">
          <div class="dest-emoji">{{ dest.emoji }}</div>
          <h3>{{ dest.name }}</h3>
          <p>{{ dest.tagline }}</p>
        </div>
      </div>
    </section>

    <section class="cta">
      <div class="cta-content">
        <h2>准备好开启您的智能旅行了吗？</h2>
        <p>注册即可免费使用，让 AI 为您规划下一次完美旅行</p>
        <div class="cta-actions">
          <el-button type="primary" size="large" class="cta-btn" @click="$emit('go-auth', 'register')">
            立即注册
          </el-button>
          <el-button size="large" class="cta-btn-outline" @click="$emit('go-auth', 'login')">
            已有账号，登录
          </el-button>
        </div>
      </div>
    </section>

    <footer class="landing-footer">
      <p>© 2024 TravelAgent · AI 智能旅行规划平台</p>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import {
  Plane, MapPin, Train, Hotel, Wallet, Sparkles,
  ArrowRight, ChevronDown, Compass, Map, CreditCard, BedDouble
} from 'lucide-vue-next'

defineEmits<{
  (e: 'go-auth', mode: 'login' | 'register'): void
}>()

const featuresRef = ref<HTMLElement | null>(null)

const features = [
  {
    icon: Compass,
    title: '目的地分析',
    desc: '深度分析目的地文化、气候、最佳旅行时间，提供专业旅行建议。',
    gradient: 'linear-gradient(135deg, #0EA5E9, #0284C7)'
  },
  {
    icon: Map,
    title: '行程策略',
    desc: '根据偏好与预算，制定最优旅行策略和整体行程框架。',
    gradient: 'linear-gradient(135deg, #8B5CF6, #6D28D9)'
  },
  {
    icon: Train,
    title: '交通搜索',
    desc: '搜索航班、高铁等交通方案，对比价格与时间，推荐最佳选择。',
    gradient: 'linear-gradient(135deg, #F97316, #EA580C)'
  },
  {
    icon: BedDouble,
    title: '酒店筛选',
    desc: '根据位置、预算和评分，筛选最合适的住宿方案。',
    gradient: 'linear-gradient(135deg, #059669, #047857)'
  },
  {
    icon: MapPin,
    title: '活动规划',
    desc: '发掘当地热门景点和特色活动，规划每日精彩行程。',
    gradient: 'linear-gradient(135deg, #EC4899, #DB2777)'
  },
  {
    icon: CreditCard,
    title: '预算验证',
    desc: '智能验证行程预算合理性，超支时自动优化调整方案。',
    gradient: 'linear-gradient(135deg, #F59E0B, #D97706)'
  }
]

const workflowSteps = [
  { title: '输入旅行需求', desc: '选择目的地、出行日期、人数和预算' },
  { title: 'AI 智能规划', desc: '六大模块协同工作，实时展示进度' },
  { title: '获取旅行方案', desc: '查看完整行程、交通、酒店和预算明细' }
]

const destinations = [
  { name: '北京', emoji: '🏛️', tagline: '千年古都，现代之都' },
  { name: '上海', emoji: '🌃', tagline: '东方明珠，魔都风情' },
  { name: '杭州', emoji: '🌿', tagline: '人间天堂，诗画江南' },
  { name: '成都', emoji: '🐼', tagline: '天府之国，巴适生活' },
  { name: '西安', emoji: '🏯', tagline: '十三朝古都，丝路起点' }
]

function scrollToFeatures() {
  featuresRef.value?.scrollIntoView({ behavior: 'smooth' })
}
</script>

<style scoped lang="scss">
.landing-page {
  overflow-x: hidden;
}

.hero {
  position: relative;
  min-height: 92vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 80px 24px 60px;
  overflow: hidden;

  .hero-bg {
    position: absolute;
    inset: 0;
    z-index: 0;
    overflow: hidden;
  }

  .hero-circle {
    position: absolute;
    border-radius: 50%;
    filter: blur(80px);
    opacity: 0.35;
  }

  .hero-circle-1 {
    width: 500px;
    height: 500px;
    background: var(--gradient-hero);
    top: -10%;
    right: -5%;
    animation: float 8s ease-in-out infinite;
  }

  .hero-circle-2 {
    width: 350px;
    height: 350px;
    background: var(--gradient-sunset);
    bottom: 5%;
    left: -5%;
    animation: float 10s ease-in-out infinite reverse;
  }

  .hero-circle-3 {
    width: 250px;
    height: 250px;
    background: var(--gradient-forest);
    top: 40%;
    left: 30%;
    animation: float 12s ease-in-out infinite;
  }

  .hero-content {
    position: relative;
    z-index: 1;
    text-align: center;
    max-width: 720px;
  }

  .hero-badge {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 6px 16px;
    background: rgba(14, 165, 233, 0.08);
    border: 1px solid rgba(14, 165, 233, 0.2);
    border-radius: 20px;
    color: var(--color-primary);
    font-size: 0.85rem;
    font-weight: 500;
    margin-bottom: 24px;
  }

  .hero-title {
    font-size: 3.2rem;
    font-weight: 800;
    line-height: 1.2;
    color: var(--color-text-primary);
    margin-bottom: 20px;
    letter-spacing: -0.5px;

    .hero-title-accent {
      display: block;
      background: var(--gradient-hero);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
    }
  }

  .hero-desc {
    font-size: 1.1rem;
    color: var(--color-text-secondary);
    line-height: 1.8;
    margin-bottom: 36px;
    max-width: 580px;
    margin-left: auto;
    margin-right: auto;
  }

  .hero-actions {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 16px;
    margin-bottom: 48px;
  }

  .hero-btn-primary {
    height: 52px;
    padding: 0 32px;
    font-size: 1.05rem;
    font-weight: 600;
    border-radius: var(--radius-md) !important;
    display: flex;
    align-items: center;
  }

  .hero-btn-secondary {
    height: 52px;
    padding: 0 28px;
    font-size: 1.05rem;
    font-weight: 600;
    border-radius: var(--radius-md) !important;
    display: flex;
    align-items: center;
    border-color: var(--color-border) !important;
    color: var(--color-text-secondary) !important;

    &:hover {
      border-color: var(--color-primary) !important;
      color: var(--color-primary) !important;
    }
  }

  .hero-stats {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 32px;

    .stat-item {
      text-align: center;
    }

    .stat-value {
      display: block;
      font-size: 1.8rem;
      font-weight: 800;
      color: var(--color-primary);
    }

    .stat-label {
      font-size: 0.85rem;
      color: var(--color-text-muted);
    }

    .stat-divider {
      width: 1px;
      height: 36px;
      background: var(--color-border-light);
    }
  }
}

.section-header {
  text-align: center;
  margin-bottom: 48px;

  .section-tag {
    display: inline-block;
    padding: 4px 14px;
    background: rgba(14, 165, 233, 0.08);
    border-radius: 12px;
    color: var(--color-primary);
    font-size: 0.85rem;
    font-weight: 600;
    margin-bottom: 12px;
  }

  .section-title {
    font-size: 2rem;
    font-weight: 700;
    color: var(--color-text-primary);
    margin-bottom: 8px;
  }

  .section-desc {
    font-size: 1rem;
    color: var(--color-text-muted);
  }
}

.features {
  padding: 80px 24px;
  max-width: 1100px;
  margin: 0 auto;

  .feature-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 24px;
  }

  .feature-card {
    background: var(--color-bg-card);
    border-radius: var(--radius-lg);
    padding: 32px 28px;
    box-shadow: var(--shadow-sm);
    border: 1px solid var(--color-border-light);
    transition: transform var(--transition-normal), box-shadow var(--transition-normal);

    &:hover {
      transform: translateY(-4px);
      box-shadow: var(--shadow-lg);
    }
  }

  .feature-icon {
    width: 48px;
    height: 48px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 16px;
  }

  .feature-title {
    font-size: 1.05rem;
    font-weight: 700;
    color: var(--color-text-primary);
    margin-bottom: 8px;
  }

  .feature-desc {
    font-size: 0.9rem;
    color: var(--color-text-muted);
    line-height: 1.6;
  }
}

.workflow {
  padding: 80px 24px;
  background: var(--color-bg-card);
  border-top: 1px solid var(--color-border-light);
  border-bottom: 1px solid var(--color-border-light);

  .workflow-steps {
    display: flex;
    align-items: flex-start;
    justify-content: center;
    gap: 16px;
    max-width: 900px;
    margin: 0 auto;
  }

  .workflow-step {
    display: flex;
    align-items: flex-start;
    gap: 16px;
    flex: 1;
  }

  .step-number {
    width: 40px;
    height: 40px;
    border-radius: 50%;
    background: var(--gradient-hero);
    color: #fff;
    font-size: 1.1rem;
    font-weight: 700;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }

  .step-content {
    h3 {
      font-size: 1rem;
      font-weight: 700;
      color: var(--color-text-primary);
      margin-bottom: 4px;
    }

    p {
      font-size: 0.85rem;
      color: var(--color-text-muted);
      line-height: 1.5;
    }
  }

  .step-arrow {
    color: var(--color-border);
    margin-top: 10px;
    flex-shrink: 0;
  }
}

.destinations {
  padding: 80px 24px;
  max-width: 1100px;
  margin: 0 auto;

  .dest-grid {
    display: grid;
    grid-template-columns: repeat(5, 1fr);
    gap: 20px;
  }

  .dest-card {
    text-align: center;
    padding: 28px 16px;
    background: var(--color-bg-card);
    border-radius: var(--radius-lg);
    box-shadow: var(--shadow-sm);
    border: 1px solid var(--color-border-light);
    transition: transform var(--transition-normal), box-shadow var(--transition-normal);
    cursor: default;

    &:hover {
      transform: translateY(-4px);
      box-shadow: var(--shadow-lg);
    }

    .dest-emoji {
      font-size: 2.4rem;
      margin-bottom: 12px;
    }

    h3 {
      font-size: 1.05rem;
      font-weight: 700;
      color: var(--color-text-primary);
      margin-bottom: 4px;
    }

    p {
      font-size: 0.8rem;
      color: var(--color-text-muted);
    }
  }
}

.cta {
  padding: 80px 24px;
  background: var(--gradient-hero);
  text-align: center;

  .cta-content {
    max-width: 560px;
    margin: 0 auto;

    h2 {
      font-size: 1.8rem;
      font-weight: 700;
      color: #fff;
      margin-bottom: 12px;
    }

    p {
      font-size: 1rem;
      color: rgba(255, 255, 255, 0.8);
      margin-bottom: 32px;
    }
  }

  .cta-actions {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 16px;
  }

  .cta-btn {
    height: 48px;
    padding: 0 32px;
    font-size: 1rem;
    font-weight: 600;
    background: #fff !important;
    color: var(--color-primary-dark) !important;
    border-color: #fff !important;
    border-radius: var(--radius-md) !important;
  }

  .cta-btn-outline {
    height: 48px;
    padding: 0 28px;
    font-size: 1rem;
    font-weight: 600;
    background: transparent !important;
    color: #fff !important;
    border-color: rgba(255, 255, 255, 0.5) !important;
    border-radius: var(--radius-md) !important;

    &:hover {
      border-color: #fff !important;
      background: rgba(255, 255, 255, 0.1) !important;
    }
  }
}

.landing-footer {
  text-align: center;
  padding: 24px;
  color: var(--color-text-muted);
  font-size: 0.8rem;
  border-top: 1px solid var(--color-border-light);
}

@media (max-width: 768px) {
  .hero {
    min-height: 80vh;
    padding: 60px 20px 40px;

    .hero-title {
      font-size: 2.2rem;
    }

    .hero-desc {
      font-size: 0.95rem;
    }

    .hero-actions {
      flex-direction: column;
    }

    .hero-stats {
      gap: 20px;

      .stat-value {
        font-size: 1.4rem;
      }
    }
  }

  .features .feature-grid {
    grid-template-columns: 1fr;
  }

  .workflow .workflow-steps {
    flex-direction: column;
    align-items: stretch;

    .step-arrow {
      transform: rotate(90deg);
      align-self: center;
    }
  }

  .destinations .dest-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>

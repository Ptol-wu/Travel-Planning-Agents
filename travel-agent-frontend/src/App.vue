<template>
  <div class="app-layout">
    <header v-if="pageView !== 'landing'" class="app-header" role="banner">
      <div class="header-inner">
        <div class="brand" @click="goHome" style="cursor: pointer">
          <div class="brand-icon" aria-hidden="true">
            <Plane :size="24" />
          </div>
          <div class="brand-text">
            <h1>TravelAgent</h1>
            <p>AI 智能旅行规划</p>
          </div>
        </div>

        <div class="header-right">
          <div v-if="isPlanning" class="header-status" role="status" aria-live="polite">
            <div class="status-dot" aria-hidden="true"></div>
            <span>规划中...</span>
          </div>

          <div v-if="authStore.isLoggedIn" class="user-area">
            <el-dropdown trigger="click" @command="handleUserCommand">
              <div class="user-avatar-trigger">
                <el-avatar :size="32" :icon="UserFilled" />
                <span class="user-name">{{ authStore.displayName }}</span>
                <ArrowDown :size="14" />
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item disabled>
                    <User :size="14" /> {{ authStore.user?.email }}
                  </el-dropdown-item>
                  <el-dropdown-item command="history">
                    <Clock :size="14" /> 规划历史
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <LogOut :size="14" /> 退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </div>
    </header>

    <main :class="['app-main', { 'app-main--landing': pageView === 'landing' }]" role="main">
      <div v-if="authStore.initializing" class="app-initializing" key="initializing">
        <div class="init-spinner"></div>
        <p>加载中...</p>
      </div>

      <Transition v-else name="fade" mode="out-in">
        <LandingPage
          v-if="pageView === 'landing'"
          key="landing"
          @go-auth="goAuth"
        />

        <LoginForm
          v-else-if="pageView === 'login'"
          key="login"
          @switch-mode="pageView = 'register'"
          @login-success="onLoginSuccess"
        />

        <RegisterForm
          v-else-if="pageView === 'register'"
          key="register"
          @switch-mode="pageView = 'login'"
          @register-success="pageView = 'login'"
        />

        <TravelForm
          v-else-if="pageView === 'form'"
          key="form"
          @submit="handleSubmit"
        />

        <ProgressPanel
          v-else-if="pageView === 'progress'"
          key="progress"
          :messages="progressMessages"
          :progress="currentProgress"
        />

        <ResultPanel
          v-else-if="pageView === 'result'"
          key="result"
          :result="currentResult!"
          @reset="handleReset"
        />

        <HistoryPage
          v-else-if="pageView === 'history'"
          key="history"
          @back="goHome"
          @go-plan="pageView = 'form'"
          @view-detail="handleViewDetail"
        />
      </Transition>

      <Transition name="fade">
        <div v-if="error" class="error-toast" role="alert">
          <el-alert
            :title="error"
            type="error"
            show-icon
            closable
            @close="travelStore.error = null"
          />
        </div>
      </Transition>
    </main>

    <footer v-if="pageView !== 'landing'" class="app-footer" role="contentinfo">
      <p>© 2024 TravelAgent · AI 智能旅行规划平台</p>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Plane, User, ArrowDown, LogOut, Clock
} from 'lucide-vue-next'
import { UserFilled } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import { useTravelStore } from '@/stores/travel'
import { storeToRefs } from 'pinia'
import { travelApi } from '@/api'
import LandingPage from './components/LandingPage.vue'
import LoginForm from './components/auth/LoginForm.vue'
import RegisterForm from './components/auth/RegisterForm.vue'
import TravelForm from './components/TravelForm.vue'
import ProgressPanel from './components/ProgressPanel.vue'
import ResultPanel from './components/ResultPanel.vue'
import HistoryPage from './components/HistoryPage.vue'

type PageView = 'landing' | 'login' | 'register' | 'form' | 'progress' | 'result' | 'history'

const authStore = useAuthStore()
const travelStore = useTravelStore()
const { isPlanning, hasResult, currentResult, currentProgress, progressMessages, error } = storeToRefs(travelStore)

const pageView = ref<PageView>(authStore.isLoggedIn ? 'form' : 'landing')

watch(() => authStore.isLoggedIn, (loggedIn) => {
  if (loggedIn) {
    pageView.value = 'form'
  } else {
    pageView.value = 'landing'
  }
})

watch(() => authStore.initializing, (initializing) => {
  if (!initializing && authStore.isLoggedIn) {
    pageView.value = 'form'
  } else if (!initializing && !authStore.isLoggedIn) {
    pageView.value = 'landing'
  }
})

watch(isPlanning, (planning) => {
  if (planning) {
    pageView.value = 'progress'
  }
})

watch(hasResult, (result) => {
  if (result) {
    pageView.value = 'result'
  }
})

function goAuth(mode: 'login' | 'register') {
  pageView.value = mode
}

function goHome() {
  if (authStore.isLoggedIn) {
    pageView.value = 'form'
  } else {
    pageView.value = 'landing'
  }
}

function onLoginSuccess() {
  ElMessage.success({
    message: `欢迎回来，${authStore.displayName}！`,
    duration: 2000
  })
}

function handleSubmit(request: any) {
  travelStore.createPlan(request)
}

function handleReset() {
  travelStore.resetState()
  pageView.value = 'form'
}

async function handleViewDetail(id: number) {
  try {
    ElMessage.info('正在加载规划详情...')
    const result = await travelApi.getPlanDetail(id)
    travelStore.setResult(result)
    pageView.value = 'result'
    ElMessage.success('详情加载完成')
  } catch (err: any) {
    ElMessage.error(err.message || '加载详情失败')
  }
}

function handleUserCommand(command: string) {
  if (command === 'logout') {
    authStore.logout()
    pageView.value = 'landing'
  } else if (command === 'history') {
    pageView.value = 'history'
  }
}
</script>

<style scoped lang="scss">
.app-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: var(--color-bg);
}

.app-header {
  background: var(--color-bg-card);
  border-bottom: 1px solid var(--color-border-light);
  position: sticky;
  top: 0;
  z-index: 100;
  backdrop-filter: blur(12px);
  background: rgba(255, 255, 255, 0.88);

  .header-inner {
    max-width: 1200px;
    margin: 0 auto;
    padding: 16px 24px;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .brand {
    display: flex;
    align-items: center;
    gap: 12px;

    .brand-icon {
      width: 36px;
      height: 36px;
      border-radius: 10px;
      background: var(--gradient-hero);
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
      animation: float 3s ease-in-out infinite;
    }

    .brand-text {
      h1 {
        font-size: 1.25rem;
        font-weight: 700;
        color: var(--color-text-primary);
        line-height: 1.2;
      }

      p {
        font-size: 0.75rem;
        color: var(--color-text-muted);
        letter-spacing: 0.5px;
      }
    }
  }

  .header-right {
    display: flex;
    align-items: center;
    gap: 16px;
  }

  .header-status {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 6px 16px;
    background: rgba(14, 165, 233, 0.08);
    border-radius: 20px;
    color: var(--color-primary);
    font-size: 0.85rem;
    font-weight: 500;

    .status-dot {
      width: 8px;
      height: 8px;
      border-radius: 50%;
      background: var(--color-primary);
      animation: pulse-glow 2s infinite;
    }
  }

  .user-area {
    .user-avatar-trigger {
      display: flex;
      align-items: center;
      gap: 8px;
      padding: 4px 12px 4px 4px;
      border-radius: 20px;
      cursor: pointer;
      transition: background var(--transition-fast);

      &:hover {
        background: rgba(0, 0, 0, 0.04);
      }

      .user-name {
        font-size: 0.85rem;
        font-weight: 600;
        color: var(--color-text-primary);
        max-width: 100px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
    }
  }
}

.app-main {
  flex: 1;
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  padding: 32px 24px;

  &.app-main--landing {
    max-width: 100%;
    padding: 0;
  }
}

.app-initializing {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  gap: 16px;
  color: var(--color-text-muted);

  .init-spinner {
    width: 36px;
    height: 36px;
    border: 3px solid var(--color-border-light);
    border-top-color: var(--color-primary);
    border-radius: 50%;
    animation: spin 0.8s linear infinite;
  }

  p {
    font-size: 0.9rem;
  }
}

.error-toast {
  position: fixed;
  top: 80px;
  right: 24px;
  z-index: 1000;
  max-width: 400px;
}

.app-footer {
  text-align: center;
  padding: 24px;
  color: var(--color-text-muted);
  font-size: 0.8rem;
  border-top: 1px solid var(--color-border-light);
}
</style>

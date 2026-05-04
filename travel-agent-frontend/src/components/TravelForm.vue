<template>
  <section class="travel-form-wrapper" aria-label="旅行需求表单">
    <div class="form-hero">
      <div class="hero-bg" aria-hidden="true"></div>
      <div class="hero-content">
        <h2>规划你的完美旅程</h2>
        <p>多智能体协作，为你量身定制旅行方案</p>
        <div class="hero-features">
          <div class="feature-chip">
            <TargetIcon :size="14" aria-hidden="true" />
            <span>智能分析</span>
          </div>
          <div class="feature-chip">
            <SearchIcon :size="14" aria-hidden="true" />
            <span>并行搜索</span>
          </div>
          <div class="feature-chip">
            <WalletIcon :size="14" aria-hidden="true" />
            <span>预算优化</span>
          </div>
        </div>
      </div>
    </div>

    <div class="form-body">
      <el-form
        ref="formRef"
        :model="formData"
        :rules="rules"
        label-position="top"
        size="large"
      >
        <div class="form-grid">
          <div class="form-field">
            <el-form-item label="出发城市" prop="departure">
              <el-input
                v-model="formData.departure"
                placeholder="例如：北京"
                clearable
              >
                <template #prefix>
                  <MapPin :size="16" aria-hidden="true" />
                </template>
              </el-input>
            </el-form-item>
          </div>

          <div class="form-field">
            <el-form-item label="目的地" prop="destination">
              <el-select
                v-model="formData.destination"
                placeholder="选择或输入目的地"
                filterable
                allow-create
                style="width: 100%"
              >
                <template #prefix>
                  <Map :size="16" aria-hidden="true" />
                </template>
                <el-option
                  v-for="dest in destinations"
                  :key="dest"
                  :label="dest"
                  :value="dest"
                />
              </el-select>
            </el-form-item>
          </div>

          <div class="form-field">
            <el-form-item label="总预算 (元)" prop="budget">
              <el-input-number
                v-model="formData.budget"
                :min="500"
                :max="200000"
                :step="500"
                placeholder="旅行总预算"
                style="width: 100%"
                controls-position="right"
              />
            </el-form-item>
          </div>

          <div class="form-field">
            <el-form-item label="旅游天数" prop="durationDays">
              <el-input-number
                v-model="formData.durationDays"
                :min="1"
                :max="90"
                :step="1"
                placeholder="计划出行天数"
                style="width: 100%"
                controls-position="right"
              />
            </el-form-item>
          </div>
        </div>

        <el-form-item label="出行日期" prop="travelDate">
          <el-date-picker
            v-model="formData.travelDate"
            type="date"
            placeholder="选择出发日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>

        <div class="form-actions">
          <el-button
            type="primary"
            size="large"
            @click="handleSubmit"
            :loading="loading"
            class="submit-btn"
            aria-label="开始智能规划"
          >
            <span class="btn-content">
              <SendIcon v-if="!loading" :size="18" aria-hidden="true" />
              {{ loading ? '正在提交...' : '开始智能规划' }}
            </span>
          </el-button>
          <el-button size="large" @click="handleReset" class="reset-btn" aria-label="重置表单">
            重置
          </el-button>
        </div>
      </el-form>
    </div>
  </section>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { MapPin, Map, Send as SendIcon, Target as TargetIcon, Search as SearchIcon, Wallet as WalletIcon } from 'lucide-vue-next'
import { travelApi } from '@/api'

const emit = defineEmits<{
  (e: 'submit', request: any): void
}>()

const formRef = ref<FormInstance>()
const loading = ref(false)
const destinations = ref<string[]>([])

const formData = reactive({
  departure: '',
  destination: '',
  budget: 5000,
  durationDays: 3,
  travelDate: ''
})

const rules: FormRules = {
  departure: [
    { required: true, message: '请输入出发城市', trigger: 'blur' }
  ],
  destination: [
    { required: true, message: '请选择目的地', trigger: 'change' }
  ],
  budget: [
    { required: true, message: '请输入预算', trigger: 'blur' },
    { type: 'number', min: 500, message: '预算不能低于500元', trigger: 'blur' }
  ],
  durationDays: [
    { required: true, message: '请输入旅游天数', trigger: 'blur' },
    { type: 'number', min: 1, message: '至少1天', trigger: 'blur' }
  ],
  travelDate: [
    { required: true, message: '请选择出行日期', trigger: 'change' }
  ]
}

onMounted(async () => {
  try {
    destinations.value = await travelApi.getDestinations()
  } catch (e) {
    console.error('获取目的地列表失败:', e)
  }
})

async function handleSubmit() {
  if (!formRef.value) return

  await formRef.value.validate((valid) => {
    if (valid) {
      loading.value = true
      emit('submit', { ...formData })
      setTimeout(() => {
        loading.value = false
      }, 500)
    } else {
      ElMessage.error('请完善旅行信息')
    }
  })
}

function handleReset() {
  if (formRef.value) {
    formRef.value.resetFields()
  }
  formData.budget = 5000
  formData.durationDays = 3
}
</script>

<style scoped lang="scss">
.travel-form-wrapper {
  background: var(--color-bg-card);
  border-radius: var(--radius-xl);
  overflow: hidden;
  box-shadow: var(--shadow-xl);
  max-width: 720px;
  margin: 0 auto;
}

.form-hero {
  position: relative;
  padding: 48px 40px 36px;
  overflow: hidden;

  .hero-bg {
    position: absolute;
    inset: 0;
    background: var(--gradient-hero);
    opacity: 0.95;
  }

  .hero-content {
    position: relative;
    z-index: 1;
    color: white;

    h2 {
      font-size: 1.75rem;
      font-weight: 700;
      margin-bottom: 8px;
      letter-spacing: -0.5px;
    }

    p {
      font-size: 0.95rem;
      opacity: 0.85;
      margin-bottom: 20px;
    }
  }

  .hero-features {
    display: flex;
    gap: 10px;
    flex-wrap: wrap;

    .feature-chip {
      display: flex;
      align-items: center;
      gap: 6px;
      padding: 6px 14px;
      background: rgba(255, 255, 255, 0.18);
      backdrop-filter: blur(8px);
      border-radius: 20px;
      font-size: 0.8rem;
      font-weight: 500;
      color: white;
      border: 1px solid rgba(255, 255, 255, 0.2);
      transition: background var(--transition-fast);

      &:hover {
        background: rgba(255, 255, 255, 0.28);
      }
    }
  }
}

.form-body {
  padding: 32px 40px 40px;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 24px;
}

.form-actions {
  display: flex;
  gap: 12px;
  margin-top: 8px;

  .submit-btn {
    flex: 1;
    height: 48px;
    font-size: 1rem;

    .btn-content {
      display: flex;
      align-items: center;
      gap: 8px;
    }
  }

  .reset-btn {
    width: 100px;
    height: 48px;
  }
}

:deep(.el-form-item__label) {
  font-weight: 600;
  color: var(--color-text-secondary);
  font-size: 0.85rem;
}

:deep(.el-input__wrapper),
:deep(.el-select__wrapper) {
  padding: 4px 12px;
}

@media (max-width: 640px) {
  .form-hero .hero-content {
    h2 { font-size: 1.35rem; }
  }

  .form-body {
    padding: 24px 20px 32px;
  }

  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>

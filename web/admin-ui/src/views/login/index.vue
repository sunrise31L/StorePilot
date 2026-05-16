<template>
  <div class="login-page">
    <GradientOrbs />

    <div class="login-container">
      <!-- Left: Brand + Characters -->
      <div class="login-brand">
        <div class="brand-content">
          <div class="brand-logo">
            <span class="logo-mark">◈</span>
            <h1>苍穹外卖</h1>
          </div>
          <p class="brand-desc">智能商家管理中台</p>
          <div class="brand-features">
            <div class="feature">
              <span class="feature-icon">📊</span>
              <span>实时数据看板</span>
            </div>
            <div class="feature">
              <span class="feature-icon">📦</span>
              <span>高效订单处理</span>
            </div>
            <div class="feature">
              <span class="feature-icon">🍜</span>
              <span>智能菜品管理</span>
            </div>
          </div>
        </div>

        <!-- Interactive characters -->
        <PeekCharacters
          :is-focused="isFocused"
          :is-typing="isTyping"
          :is-password-visible="isPasswordVisible"
        />
      </div>

      <!-- Right: Login card -->
      <div class="login-card-wrapper">
        <div class="login-card">
          <div class="card-header">
            <h2>欢迎回来</h2>
            <p>请登录您的商家账号</p>
          </div>

          <el-form
            ref="loginFormRef"
            :model="loginForm"
            :rules="loginRules"
            class="login-form"
            @keyup.enter="handleLogin"
          >
            <el-form-item prop="username">
              <el-input
                v-model="loginForm.username"
                placeholder="请输入账号"
                size="large"
                @focus="isFocused = true"
                @input="onInput"
              >
                <template #prefix>
                  <el-icon><UserFilled /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <el-form-item prop="password">
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                size="large"
                show-password
                @focus="isFocused = true"
                @input="onInput"
                @blur="isFocused = false"
                @visibility-change="onVisibilityChange"
              >
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <el-form-item>
              <el-button
                :loading="loading"
                type="primary"
                size="large"
                class="login-btn"
                @click="handleLogin"
              >
                {{ loading ? '登录中...' : '登 录' }}
              </el-button>
            </el-form-item>
          </el-form>

          <div class="card-footer">
            <span class="demo-hint">演示账号：admin / 123456</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import type { FormInstance, FormRules } from 'element-plus'
import GradientOrbs from './components/GradientOrbs.vue'
import PeekCharacters from './components/PeekCharacters.vue'

const router = useRouter()
const userStore = useUserStore()

const loginFormRef = ref<FormInstance>()
const loading = ref(false)
const isFocused = ref(false)
const isTyping = ref(false)
const isPasswordVisible = ref(false)
let typeTimer: ReturnType<typeof setTimeout> | null = null

const loginForm = reactive({
  username: 'admin',
  password: '123456',
})

const loginRules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '密码不能少于6位', trigger: 'blur', min: 6 }],
}

function onInput() {
  isTyping.value = true
  if (typeTimer) clearTimeout(typeTimer)
  typeTimer = setTimeout(() => {
    isTyping.value = false
  }, 800)
}

function onVisibilityChange(visible: boolean) {
  isPasswordVisible.value = visible
}

async function handleLogin() {
  if (!loginFormRef.value) return
  await loginFormRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await userStore.login(loginForm)
      if (String(res.code) === '1') {
        ElMessage.success('登录成功')
        router.push('/')
      } else {
        ElMessage.error((res as any).msg || '登录失败')
      }
    } catch {
      ElMessage.error('用户名或密码错误')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

.login-page {
  min-height: 100vh;
  position: relative;
  background: #0A0F1A;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  font-family: $font-family;
}

.login-container {
  position: relative;
  z-index: 1;
  display: flex;
  width: 960px;
  min-height: 560px;
  border-radius: $radius-xl;
  overflow: hidden;
  box-shadow: 0 24px 80px rgba(0, 0, 0, 0.4);
}

/* Left: Brand area */
.login-brand {
  flex: 1;
  background: linear-gradient(135deg, rgba(10, 15, 26, 0.9), rgba(30, 41, 59, 0.85));
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: space-between;
  padding: 48px 40px 24px;
  position: relative;
  backdrop-filter: blur(20px);
  border-right: 1px solid rgba(255, 255, 255, 0.06);
}

.brand-content {
  text-align: center;
}

.brand-logo {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-bottom: 8px;

  .logo-mark {
    font-size: 32px;
    background: $gradient-primary;
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }

  h1 {
    font-size: 28px;
    font-weight: 700;
    color: white;
    margin: 0;
    letter-spacing: -0.02em;
  }
}

.brand-desc {
  color: $color-text-tertiary;
  font-size: 14px;
  margin: 0 0 36px;
}

.brand-features {
  display: flex;
  flex-direction: column;
  gap: 14px;

  .feature {
    display: flex;
    align-items: center;
    gap: 10px;
    color: $color-text-tertiary;
    font-size: 13px;
    padding: 10px 16px;
    background: rgba(255, 255, 255, 0.04);
    border-radius: $radius-md;
    border: 1px solid rgba(255, 255, 255, 0.06);
    transition: all $transition-fast;

    &:hover {
      background: rgba(255, 255, 255, 0.08);
      color: white;
    }

    .feature-icon { font-size: 18px; }
  }
}

/* Right: Login card */
.login-card-wrapper {
  width: 400px;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px 40px;
}

.login-card {
  width: 100%;

  .card-header {
    margin-bottom: 32px;

    h2 {
      font-size: 22px;
      font-weight: 700;
      color: $color-text-primary;
      margin: 0 0 6px;
    }

    p {
      font-size: 13px;
      color: $color-text-secondary;
      margin: 0;
    }
  }
}

.login-form {
  .el-form-item { margin-bottom: 20px; }
}

.login-btn {
  width: 100%;
  height: 44px;
  font-size: 15px;
  font-weight: 600;
  border-radius: $radius-md;
  letter-spacing: 0.05em;
  background: $gradient-primary;
  border: none;
  transition: all $transition-base;

  &:hover {
    opacity: 0.92;
    transform: translateY(-1px);
    box-shadow: 0 4px 12px rgba($color-primary, 0.4);
  }
}

.card-footer {
  text-align: center;
  margin-top: 24px;

  .demo-hint {
    font-size: 12px;
    color: $color-text-tertiary;
  }
}

/* Responsive */
@media (max-width: 768px) {
  .login-container {
    width: 100%;
    flex-direction: column;
    min-height: 100vh;
  }

  .login-brand {
    padding: 32px 20px;
  }

  .login-card-wrapper {
    width: 100%;
    padding: 32px 24px;
  }
}
</style>

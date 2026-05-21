<template>
  <div class="login-page">
    <!-- Left: Brand + Characters -->
    <div class="login-left">
      <GradientOrbs />

      <div class="left-content">
        <div class="left-brand">
          <span class="brand-name">StorePilot</span>
        </div>

        <div class="left-characters">
          <PeekCharacters
            :is-typing="isTypingPhone"
            :is-typing-password="isTypingPassword"
            :show-password="showPassword"
            :password-length="loginForm.password.length || loginForm.smsCode.length"
            :is-login-failed="isLoginFailed"
            @failed-shown="isLoginFailed = false"
          />
        </div>
      </div>
    </div>

    <!-- Right: Login Form -->
    <div class="login-right">
      <div class="right-card">
        <div class="form-header">
          <h1>欢迎</h1>
          <p>使用账号或手机号登录 / 注册</p>
        </div>

        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="loginRules"
          class="login-form"
          @keyup.enter="handleLogin"
        >
          <!-- Phone -->
          <el-form-item prop="phone">
            <el-input
              v-model="loginForm.phone"
              :placeholder="loginMode === 'password' ? '请输入账号/手机号' : '请输入手机号'"
              size="large"
              maxlength="11"
              @focus="isTypingPhone = true"
              @blur="isTypingPhone = false"
            >
              <template #prefix>
                <el-icon><Iphone /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <!-- Mode toggle -->
          <div class="mode-toggle">
            <button
              type="button"
              class="mode-btn"
              :class="{ active: loginMode === 'sms' }"
              @click="loginMode = 'sms'"
            >短信登录</button>
            <button
              type="button"
              class="mode-btn"
              :class="{ active: loginMode === 'password' }"
              @click="loginMode = 'password'"
            >密码登录</button>
          </div>

          <!-- SMS mode: code -->
          <el-form-item v-if="loginMode === 'sms'" prop="smsCode">
            <div class="sms-row">
              <el-input
                v-model="loginForm.smsCode"
                placeholder="验证码"
                size="large"
                maxlength="6"
                class="sms-input"
                @focus="isTypingPassword = true"
                @blur="isTypingPassword = false"
              >
                <template #prefix>
                  <el-icon><Message /></el-icon>
                </template>
              </el-input>
              <button
                type="button"
                class="send-code-btn"
                :disabled="codeCountdown > 0 || loginForm.phone.length < 11"
                @click="handleSendCode"
              >
                {{ codeCountdown > 0 ? `${codeCountdown}s` : '获取验证码' }}
              </button>
            </div>
          </el-form-item>

          <!-- Password mode: password -->
          <el-form-item v-if="loginMode === 'password'" prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              show-password
              @focus="isTypingPassword = true"
              @blur="isTypingPassword = false"
              @visibility-change="onVisibilityChange"
            >
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item>
            <InteractiveHoverButton
              type="button"
              :text="loading ? '处理中...' : '注册 / 登录'"
              :disabled="loading"
              class="login-btn"
              @click="handleLogin"
            />
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { sendSmsCode, addEmployee } from '@/api/employee'
import type { FormInstance, FormRules } from 'element-plus'
import GradientOrbs from './components/GradientOrbs.vue'
import PeekCharacters from './components/PeekCharacters.vue'
import InteractiveHoverButton from './components/InteractiveHoverButton.vue'

const router = useRouter()
const userStore = useUserStore()

const loginFormRef = ref<FormInstance>()
const loading = ref(false)
const loginMode = ref<'sms' | 'password'>('sms')
const isTypingPhone = ref(false)
const isTypingPassword = ref(false)
const showPassword = ref(false)
const isLoginFailed = ref(false)
const codeCountdown = ref(0)
let countdownTimer: ReturnType<typeof setInterval> | null = null

const loginForm = reactive({
  phone: '',
  smsCode: '',
  password: '',
})

const loginRules = computed<FormRules>(() => ({
  phone: loginMode.value === 'sms'
    ? [
        { required: true, message: '请输入手机号', trigger: 'blur' },
        { pattern: /^1\d{10}$/, message: '手机号格式不正确', trigger: 'blur' },
      ]
    : [
        { required: true, message: '请输入账号或手机号', trigger: 'blur' },
      ],
  smsCode: loginMode.value === 'sms'
    ? [{ required: true, message: '请输入验证码', trigger: 'blur' }]
    : [],
  password: loginMode.value === 'password'
    ? [{ required: true, message: '密码不能少于6位', trigger: 'blur', min: 6 }]
    : [],
}))

watch(loginMode, () => {
  loginFormRef.value?.clearValidate()
})

function onVisibilityChange(visible: boolean) {
  showPassword.value = visible
}

async function handleSendCode() {
  if (loginForm.phone.length < 11) return
  try {
    await sendSmsCode({ phone: loginForm.phone })
    ElMessage.success('验证码已发送')
    codeCountdown.value = 60
    countdownTimer = setInterval(() => {
      codeCountdown.value--
      if (codeCountdown.value <= 0 && countdownTimer) {
        clearInterval(countdownTimer)
        countdownTimer = null
      }
    }, 1000)
  } catch {
    ElMessage.error('发送失败，请稍后重试')
  }
}

async function handleLogin() {
  if (!loginFormRef.value) return
  await loginFormRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      if (loginMode.value === 'sms') {
        // SMS login — new users auto-register on backend
        const res = await userStore.smsLogin({ phone: loginForm.phone, code: loginForm.smsCode })
        if (String(res.code) === '1') {
          ElMessage.success('登录成功')
          router.push('/')
        } else {
          ElMessage.error(res.msg || '登录失败')
        }
      } else {
        // Password mode — try login first, if fail then register
        let res: any
        try {
          res = await userStore.login({ username: loginForm.phone, password: loginForm.password })
        } catch {
          // Login failed — try to register as new user
          await addEmployee({
            username: loginForm.phone,
            password: loginForm.password,
            name: loginForm.phone,
          })
          res = await userStore.login({ username: loginForm.phone, password: loginForm.password })
        }
        if (String(res.code) === '1') {
          ElMessage.success('注册并登录成功')
          router.push('/')
        } else {
          ElMessage.error(res.msg || '登录失败')
        }
      }
    } catch {
      isLoginFailed.value = true
      ElMessage.error(loginMode.value === 'sms' ? '验证码错误或已过期' : '账号或密码错误')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

.login-page {
  display: grid;
  grid-template-columns: 1fr 1fr;
  min-height: 100vh;
  max-height: 100vh;
  overflow: hidden;
  font-family: $font-family;
}

// Left side
.login-left {
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  background: linear-gradient(135deg, #1a1f35 0%, #1e2445 40%, #252d5a 100%);
  padding: 40px;
  color: white;
  overflow: hidden;
}

.left-content {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  height: 100%;
}

.left-brand {
  .brand-name {
    font-size: 20px;
    font-weight: 700;
    letter-spacing: -0.02em;
    background: $gradient-primary;
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }
}

.left-characters {
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 1;
}

// Right side
.login-right {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: $color-bg-content;
}

.right-card {
  width: 100%;
  max-width: 380px;
}

.form-header {
  text-align: center;
  margin-bottom: 36px;

  h1 {
    font-size: 26px;
    font-weight: 700;
    color: $color-text-primary;
    margin: 0 0 6px;
    letter-spacing: -0.02em;
  }

  p {
    font-size: 14px;
    color: $color-text-secondary;
    margin: 0;
  }
}

// Mode toggle
.mode-toggle {
  display: flex;
  justify-content: center;
  gap: 0;
  margin-bottom: 20px;
  background: #f1f5f9;
  border-radius: 9999px;
  padding: 3px;
}

.mode-btn {
  flex: 1;
  padding: 8px 20px;
  border: none;
  border-radius: 9999px;
  background: transparent;
  color: $color-text-secondary;
  font-size: 13px;
  font-family: inherit;
  cursor: pointer;
  transition: all 0.25s ease;

  &.active {
    background: white;
    color: $color-text-primary;
    font-weight: 600;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  }
}

// SMS row
.sms-row {
  display: flex;
  gap: 12px;
  width: 100%;
}

.sms-input {
  flex: 1;
}

.send-code-btn {
  flex-shrink: 0;
  padding: 0 16px;
  height: 40px;
  border: 1px solid #635BFF;
  border-radius: 8px;
  background: white;
  color: #635BFF;
  font-size: 13px;
  font-family: inherit;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.2s ease;

  &:hover:not(:disabled) {
    background: #635BFF;
    color: white;
  }

  &:disabled {
    border-color: #d1d5db;
    color: #9ca3af;
    cursor: not-allowed;
  }
}

.login-form {
  .el-form-item {
    margin-bottom: 18px;
  }
}

.login-btn {
  width: 100%;
  height: 44px;
  font-size: 15px;
  --ihb-bg: #635BFF;
  --ihb-color: white;
  background: $gradient-primary;
  color: white;

  &:disabled {
    background: $gradient-primary;
  }
}

@media (max-width: 1024px) {
  .login-left {
    display: none;
  }
  .login-page {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 480px) {
  .login-right {
    padding: 24px 20px;
  }
  .right-card {
    max-width: 100%;
  }
}
</style>

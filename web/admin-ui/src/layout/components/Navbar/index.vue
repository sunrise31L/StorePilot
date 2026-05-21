<template>
  <div class="navbar">
    <div class="navbar-left">
      <div class="hamburger" @click="toggleSidebar">
        <el-icon :size="20">
          <Fold v-if="sidebarOpened" />
          <Expand v-else />
        </el-icon>
      </div>

      <div class="business-status" @click="showStatusDialog = true">
        <span class="status-dot" :class="{ online: shopStatus === 1 }" />
        <span class="status-text">{{ shopStatus === 1 ? '营业中' : '休息中' }}</span>
      </div>
    </div>

    <div class="navbar-right">
      <div class="ai-chat-trigger" title="AI 助手" @click="showAiChat = true">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
          <path d="M8 10h.01M12 10h.01M16 10h.01"/>
        </svg>
      </div>

      <el-badge :value="appStore.statusNumber" :hidden="!appStore.statusNumber" class="msg-badge">
        <el-icon :size="20" class="msg-icon">
          <Bell />
        </el-icon>
      </el-badge>

      <el-dropdown trigger="click" @command="handleCommand">
        <div class="user-trigger">
          <div class="user-avatar-sm">{{ userName?.charAt(0) || 'A' }}</div>
          <span class="user-name-text">{{ userName || '管理员' }}</span>
          <el-icon class="arrow-icon"><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="password">
              <el-icon><Lock /></el-icon> 修改密码
            </el-dropdown-item>
            <el-dropdown-item divided command="logout">
              <el-icon><SwitchButton /></el-icon> 退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>

    <!-- Status dialog -->
    <el-dialog v-model="showStatusDialog" title="营业状态设置" width="440px" :close-on-click-modal="false">
      <div class="status-options">
        <div
          class="status-card"
          :class="{ active: tempStatus === 1 }"
          @click="tempStatus = 1"
        >
          <span class="status-dot online" />
          <div class="status-info">
            <strong>营业中</strong>
            <p>餐厅正常接收订单，用户可随时下单</p>
          </div>
        </div>
        <div
          class="status-card"
          :class="{ active: tempStatus === 0 }"
          @click="tempStatus = 0"
        >
          <span class="status-dot offline" />
          <div class="status-info">
            <strong>休息中</strong>
            <p>暂停接收新订单，仅接受预定订单</p>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showStatusDialog = false">取消</el-button>
        <el-button type="primary" @click="saveStatus">保存</el-button>
      </template>
    </el-dialog>

    <!-- Password dialog -->
    <el-dialog v-model="showPasswordDialog" title="修改密码" width="400px">
      <el-form :model="passwordForm" label-width="80px">
        <el-form-item label="原密码">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPasswordDialog = false">取消</el-button>
        <el-button type="primary" @click="changePassword">确认</el-button>
      </template>
    </el-dialog>

    <!-- AI Chat Panel -->
    <AiChat :visible="showAiChat" @close="showAiChat = false" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useAppStore } from '@/stores/app'
import { useUserStore } from '@/stores/user'
import { getStatus, setStatus } from '@/api/users'
import { editPassword } from '@/api/employee'
import AiChat from '@/components/AiChat/index.vue'

const appStore = useAppStore()
const userStore = useUserStore()

const showAiChat = ref(false)

const sidebarOpened = computed(() => appStore.sidebarOpened)
const userName = computed(() => userStore.userInfo?.name || userStore.userInfo?.userName)

const shopStatus = ref(1)
const tempStatus = ref(1)
const showStatusDialog = ref(false)
const showPasswordDialog = ref(false)
const passwordForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })

let websocket: WebSocket | null = null

function toggleSidebar() {
  appStore.toggleSidebar()
}

async function fetchStatus() {
  try {
    const { data } = await getStatus()
    shopStatus.value = data.data
    tempStatus.value = data.data
  } catch { /* ignore */ }
}

async function saveStatus() {
  try {
    const { data } = await setStatus(tempStatus.value)
    if (data.code === 1) {
      shopStatus.value = tempStatus.value
      showStatusDialog.value = false
      ElMessage.success('营业状态已更新')
    }
  } catch { /* ignore */ }
}

async function changePassword() {
  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  try {
    await editPassword(passwordForm.value)
    ElMessage.success('密码修改成功')
    showPasswordDialog.value = false
    passwordForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
  } catch { /* ignore */ }
}

function handleCommand(command: string) {
  if (command === 'logout') {
    userStore.logout()
  } else if (command === 'password') {
    showPasswordDialog.value = true
  }
}

function initWebSocket() {
  const socketUrl = `${import.meta.env.VITE_SOCKET_URL || 'ws://localhost:8082/ws/'}${Math.random().toString(36).substr(2)}`
  try {
    websocket = new WebSocket(socketUrl)
    websocket.onmessage = (msg) => {
      const jsonMsg = JSON.parse(msg.data)
      if (jsonMsg.type === 1) {
        appStore.setStatusNumber(1)
        // Play notification sound
        const audio = new Audio('/notification.mp3')
        audio.play().catch(() => {})
        ElMessage({
          message: `新订单提醒：${jsonMsg.content}`,
          type: 'warning',
          duration: 5000,
          showClose: true,
        })
      }
    }
    websocket.onopen = () => console.log('WebSocket connected')
    websocket.onclose = () => console.log('WebSocket disconnected')
  } catch { /* ignore */ }
}

onMounted(() => {
  fetchStatus()
  initWebSocket()
})

onUnmounted(() => {
  websocket?.close()
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

.navbar {
  height: $navbar-height;
  background: $color-bg-card;
  border-bottom: 1px solid $color-border;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  position: sticky;
  top: 0;
  z-index: 999;
  backdrop-filter: blur(8px);
}

.navbar-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.hamburger {
  cursor: pointer;
  padding: 8px;
  border-radius: $radius-sm;
  color: $color-text-secondary;
  transition: all $transition-fast;

  &:hover {
    background: $color-bg-hover;
    color: $color-text-primary;
  }
}

.business-status {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 6px 14px;
  border-radius: $radius-full;
  background: $color-bg-content;
  border: 1px solid $color-border-light;
  transition: all $transition-fast;

  &:hover {
    border-color: $color-border;
    box-shadow: $shadow-sm;
  }

  .status-dot {
    width: 8px;
    height: 8px;
    border-radius: 50%;
    background: $color-text-tertiary;

    &.online {
      background: $color-success;
      box-shadow: 0 0 6px rgba($color-success, 0.5);
      animation: pulse 2s infinite;
    }
  }

  .status-text {
    font-size: $font-size-sm;
    font-weight: 500;
    color: $color-text-secondary;
  }
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.ai-chat-trigger {
  cursor: pointer;
  padding: 8px;
  border-radius: $radius-sm;
  color: $color-text-secondary;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all $transition-fast;

  &:hover {
    background: $color-bg-hover;
    color: $color-primary;
  }
}

.navbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.msg-badge {
  cursor: pointer;
  color: $color-text-secondary;
  transition: color $transition-fast;

  &:hover { color: $color-text-primary; }
}

.user-trigger {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 12px 4px 4px;
  border-radius: $radius-full;
  transition: all $transition-fast;

  &:hover {
    background: $color-bg-hover;
  }

  .user-avatar-sm {
    width: 30px;
    height: 30px;
    border-radius: $radius-md;
    background: $gradient-primary;
    color: white;
    display: flex;
    align-items: center;
    justify-content: center;
    font-weight: 600;
    font-size: 12px;
  }

  .user-name-text {
    font-size: $font-size-sm;
    font-weight: 500;
    color: $color-text-primary;
  }

  .arrow-icon {
    color: $color-text-tertiary;
    font-size: 12px;
  }
}

.status-options {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.status-card {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 16px;
  border: 2px solid $color-border-light;
  border-radius: $radius-lg;
  cursor: pointer;
  transition: all $transition-fast;

  &:hover { border-color: $color-border; }
  &.active {
    border-color: $color-primary;
    background: rgba($color-primary, 0.04);
  }

  .status-dot {
    width: 10px;
    height: 10px;
    border-radius: 50%;
    margin-top: 4px;

    &.online { background: $color-success; }
    &.offline { background: $color-text-tertiary; }
  }

  strong {
    display: block;
    font-size: 14px;
    margin-bottom: 4px;
  }

  p {
    font-size: 12px;
    color: $color-text-secondary;
    margin: 0;
  }
}
</style>

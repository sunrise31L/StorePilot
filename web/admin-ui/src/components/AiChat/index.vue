<template>
  <Teleport to="body">
    <Transition name="panel-slide">
      <div v-if="visible" class="ai-chat-overlay" @click.self="close">
        <div class="ai-chat-panel">
          <!-- Header -->
          <div class="chat-header">
            <div class="header-left">
              <div class="header-icon">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
                  <path d="M8 10h.01M12 10h.01M16 10h.01"/>
                </svg>
              </div>
              <div>
                <span class="header-title">AI 助手</span>
                <span class="header-subtitle">数据分析 · 智能问答</span>
              </div>
            </div>
            <button class="header-close" @click="close">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round">
                <line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/>
              </svg>
            </button>
          </div>

          <!-- Messages -->
          <div ref="msgContainer" class="chat-messages">
            <div v-if="messages.length === 0" class="chat-empty">
              <div class="empty-icon">
                <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" opacity="0.3">
                  <path d="M12 2a6 6 0 0 0-6 6v8a6 6 0 0 0 12 0V8a6 6 0 0 0-6-6z"/>
                  <rect x="9" y="12" width="6" height="4" rx="1"/>
                  <circle cx="12" cy="7" r="1"/>
                </svg>
              </div>
              <p class="empty-title">你好，我是 AI 助手</p>
              <p class="empty-desc">我可以帮你分析营业数据、查询热销商品、了解订单趋势</p>
              <div class="empty-hints">
                <button v-for="hint in hints" :key="hint" class="hint-btn" @click="send(hint)">
                  {{ hint }}
                </button>
              </div>
            </div>

            <div v-for="(msg, i) in messages" :key="i" class="msg-item" :class="msg.role">
              <div class="msg-avatar">
                <span v-if="msg.role === 'assistant'">AI</span>
                <span v-else>{{ userName?.charAt(0) || '我' }}</span>
              </div>
              <div class="msg-bubble" :class="msg.role">
                <div class="msg-text" v-html="renderContent(msg.content)" />
              </div>
            </div>

            <!-- Typing indicator -->
            <div v-if="streaming" class="msg-item assistant">
              <div class="msg-avatar"><span>AI</span></div>
              <div class="msg-bubble assistant typing">
                <span class="dot" /><span class="dot" /><span class="dot" />
              </div>
            </div>
          </div>

          <!-- Input -->
          <div class="chat-input">
            <textarea
              ref="inputEl"
              v-model="input"
              class="input-textarea"
              placeholder="输入你的问题…"
              :rows="1"
              @keydown.enter.exact.prevent="send(input)"
              @input="autoResize"
            />
            <button class="send-btn" :disabled="!input.trim() || streaming" @click="send(input)">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor">
                <path d="M2.01 21L23 12 2.01 3 2 10l15 2-15 2z"/>
              </svg>
            </button>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup lang="ts">
import { ref, nextTick, watch } from 'vue'
import { chat, type ChatMessage } from '@/api/ai'
import { useUserStore } from '@/stores/user'

const props = defineProps<{ visible: boolean }>()
const emit = defineEmits<{ close: [] }>()

const userStore = useUserStore()
const userName = ref(userStore.userInfo?.name || '管理员')

const messages = ref<ChatMessage[]>([])
const input = ref('')
const streaming = ref(false)
const msgContainer = ref<HTMLElement>()
const inputEl = ref<HTMLTextAreaElement>()

const hints = [
  '今日营业额是多少？',
  '最近7天哪些商品卖得最好？',
  '帮我分析一下订单趋势',
  '分类为"热菜"的商品有哪些？',
]

function close() {
  emit('close')
}

async function send(text: string) {
  const content = text.trim()
  if (!content || streaming.value) return

  // 如果是提示按钮触发的，不重复添加消息
  if (text !== input.value) {
    messages.value.push({ role: 'user', content })
  } else {
    messages.value.push({ role: 'user', content })
    input.value = ''
    if (inputEl.value) {
      inputEl.value.style.height = 'auto'
    }
  }

  await scrollBottom()
  streaming.value = true

  try {
    const assistantMsg: ChatMessage = { role: 'assistant', content: '' }
    messages.value.push(assistantMsg)

    const { data } = await chat(messages.value.slice(0, -1))
    assistantMsg.content = data.data
    await scrollBottom()
  } catch {
    const last = messages.value[messages.value.length - 1]
    if (last && last.role === 'assistant') {
      last.content = '抱歉，AI 服务暂时不可用，请稍后再试。'
    }
  } finally {
    streaming.value = false
  }
}

function autoResize() {
  const el = inputEl.value
  if (!el) return
  el.style.height = 'auto'
  el.style.height = Math.min(el.scrollHeight, 120) + 'px'
}

async function scrollBottom() {
  await nextTick()
  if (msgContainer.value) {
    msgContainer.value.scrollTop = msgContainer.value.scrollHeight
  }
}

function renderContent(text: string): string {
  return text
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
    .replace(/\n/g, '<br>')
}

watch(() => props.visible, (v) => {
  if (v) {
    nextTick(() => inputEl.value?.focus())
  }
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

.ai-chat-overlay {
  position: fixed;
  inset: 0;
  z-index: 2000;
  background: rgba(0, 0, 0, 0.3);
  display: flex;
  justify-content: flex-end;
}

.ai-chat-panel {
  width: 440px;
  max-width: 100vw;
  height: 100vh;
  background: $color-bg-card;
  display: flex;
  flex-direction: column;
  box-shadow: -4px 0 24px rgba(0, 0, 0, 0.08);
}

// Header
.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border-bottom: 1px solid $color-border;
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-icon {
  width: 36px;
  height: 36px;
  border-radius: $radius-md;
  background: $gradient-primary;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
}

.header-title {
  display: block;
  font-size: 15px;
  font-weight: 600;
  color: $color-text-primary;
}

.header-subtitle {
  display: block;
  font-size: 11px;
  color: $color-text-tertiary;
  margin-top: 1px;
}

.header-close {
  width: 32px;
  height: 32px;
  border: none;
  background: none;
  cursor: pointer;
  border-radius: $radius-sm;
  color: $color-text-secondary;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all $transition-fast;

  &:hover {
    background: $color-bg-hover;
    color: $color-text-primary;
  }
}

// Messages
.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;

  &::-webkit-scrollbar {
    width: 4px;
  }
  &::-webkit-scrollbar-thumb {
    background: $color-border;
    border-radius: 2px;
  }
}

.chat-empty {
  text-align: center;
  padding-top: 60px;

  .empty-icon {
    margin-bottom: 16px;
    color: $color-text-tertiary;
  }

  .empty-title {
    font-size: 16px;
    font-weight: 600;
    color: $color-text-primary;
    margin-bottom: 8px;
  }

  .empty-desc {
    font-size: 13px;
    color: $color-text-secondary;
    margin-bottom: 24px;
  }
}

.empty-hints {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
}

.hint-btn {
  padding: 8px 16px;
  border-radius: $radius-full;
  border: 1px solid $color-border;
  background: $color-bg-card;
  font-size: 13px;
  color: $color-text-secondary;
  cursor: pointer;
  transition: all $transition-fast;

  &:hover {
    border-color: $color-primary;
    color: $color-primary;
    background: rgba($color-primary, 0.04);
  }
}

// Message items
.msg-item {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;

  &.user {
    flex-direction: row-reverse;
  }
}

.msg-avatar {
  width: 32px;
  height: 32px;
  border-radius: $radius-md;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;

  .user & {
    background: $gradient-primary;
    color: white;
  }
  .assistant & {
    background: linear-gradient(135deg, #10B981, #34D399);
    color: white;
  }
}

.msg-bubble {
  max-width: 80%;
  padding: 10px 14px;
  border-radius: $radius-lg;
  font-size: 13px;
  line-height: 1.6;
  color: $color-text-primary;

  &.user {
    background: $gradient-primary;
    color: white;
    border-bottom-right-radius: 4px;
  }

  &.assistant {
    background: $color-bg-content;
    border: 1px solid $color-border-light;
    border-bottom-left-radius: 4px;
  }

  &.typing {
    padding: 12px 16px;

    .dot {
      display: inline-block;
      width: 6px;
      height: 6px;
      border-radius: 50%;
      background: $color-text-tertiary;
      margin-right: 4px;
      animation: bounce 1.4s infinite ease-in-out both;

      &:nth-child(1) { animation-delay: -0.32s; }
      &:nth-child(2) { animation-delay: -0.16s; }
      &:nth-child(3) { animation-delay: 0s; margin-right: 0; }
    }
  }
}

@keyframes bounce {
  0%, 80%, 100% { transform: scale(0); }
  40% { transform: scale(1); }
}

// Input
.chat-input {
  display: flex;
  align-items: flex-end;
  gap: 8px;
  padding: 12px 20px 16px;
  border-top: 1px solid $color-border;
  flex-shrink: 0;
}

.input-textarea {
  flex: 1;
  border: 1px solid $color-border;
  border-radius: $radius-lg;
  padding: 10px 14px;
  font-size: 13px;
  font-family: inherit;
  resize: none;
  outline: none;
  line-height: 1.5;
  max-height: 120px;
  background: $color-bg-content;
  transition: border-color $transition-fast;

  &:focus {
    border-color: $color-primary;
  }

  &::placeholder {
    color: $color-text-tertiary;
  }
}

.send-btn {
  width: 38px;
  height: 38px;
  border: none;
  border-radius: $radius-md;
  background: $gradient-primary;
  color: white;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: all $transition-fast;

  &:hover:not(:disabled) {
    opacity: 0.9;
    transform: scale(1.04);
  }

  &:disabled {
    opacity: 0.4;
    cursor: not-allowed;
  }
}

// Transition
.panel-slide-enter-active,
.panel-slide-leave-active {
  transition: all 0.3s ease;

  .ai-chat-panel {
    transition: transform 0.3s ease;
  }
}
.panel-slide-enter-from,
.panel-slide-leave-to {
  background: transparent;

  .ai-chat-panel {
    transform: translateX(100%);
  }
}
</style>

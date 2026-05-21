import request from '@/utils/request'

export interface ChatMessage {
  role: 'user' | 'assistant'
  content: string
}

export const chat = (messages: ChatMessage[]) =>
  request<{ code: number; data: string; msg: string | null }>({
    url: '/ai/chat',
    method: 'post',
    data: messages,
  })

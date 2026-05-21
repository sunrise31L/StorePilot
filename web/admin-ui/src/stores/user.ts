import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi, smsLogin as smsLoginApi } from '@/api/employee'
import { getToken, setToken, removeToken, setUserInfo, removeUserInfo } from '@/utils/cookies'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(getToken() || '')
  const userInfo = ref<any>(null)
  const roles = ref<string[]>(['admin'])

  async function login(loginForm: { username: string; password: string }) {
    try {
      const { data } = await loginApi(loginForm)
      if (String(data.code) === '1') {
        token.value = data.data.token
        userInfo.value = data.data
        setToken(data.data.token)
        setUserInfo(data.data)
        return data
      } else {
        throw new Error(data.msg || '登录失败')
      }
    } catch (error: any) {
      throw error
    }
  }

  async function smsLogin(loginForm: { phone: string; code: string }) {
    try {
      const { data } = await smsLoginApi(loginForm)
      if (String(data.code) === '1') {
        token.value = data.data.token
        userInfo.value = data.data
        setToken(data.data.token)
        setUserInfo(data.data)
        return data
      } else {
        throw new Error(data.msg || '登录失败')
      }
    } catch (error: any) {
      throw error
    }
  }

  async function logout() {
    token.value = ''
    userInfo.value = null
    removeToken()
    removeUserInfo()
    router.push('/login')
  }

  function getUserInfo(): any {
    return userInfo.value
  }

  return {
    token,
    userInfo,
    roles,
    login,
    smsLogin,
    logout,
    getUserInfo,
  }
})

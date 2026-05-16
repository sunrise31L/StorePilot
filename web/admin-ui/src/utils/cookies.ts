import Cookies from 'js-cookie'

const TOKEN_KEY = 'token'
const USER_INFO_KEY = 'user_info'
const SIDEBAR_KEY = 'sidebar_status'

export function getToken(): string | undefined {
  return Cookies.get(TOKEN_KEY)
}

export function setToken(token: string): void {
  Cookies.set(TOKEN_KEY, token)
}

export function removeToken(): void {
  Cookies.remove(TOKEN_KEY)
}

export function getUserInfo(): any {
  const info = Cookies.get(USER_INFO_KEY)
  return info ? JSON.parse(info) : null
}

export function setUserInfo(info: any): void {
  Cookies.set(USER_INFO_KEY, JSON.stringify(info), { expires: 7 })
}

export function removeUserInfo(): void {
  Cookies.remove(USER_INFO_KEY)
}

export function getSidebarStatus(): string {
  return Cookies.get(SIDEBAR_KEY) || 'opened'
}

export function setSidebarStatus(status: string): void {
  Cookies.set(SIDEBAR_KEY, status)
}

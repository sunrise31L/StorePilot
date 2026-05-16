import axios from 'axios'
import { getToken } from '@/utils/cookies'
import { ElMessage } from 'element-plus'
import router from '@/router'

const service = axios.create({
  baseURL: '/admin',
  timeout: 600000,
})

// Request interceptor
service.interceptors.request.use(
  (config: any) => {
    const token = getToken()
    if (token) {
      config.headers['token'] = token
    }

    // GET params handling
    if (config.method === 'get' && config.params) {
      let url = config.url + '?'
      for (const propName of Object.keys(config.params)) {
        const value = config.params[propName]
        const part = encodeURIComponent(propName) + '='
        if (value !== null && typeof value !== 'undefined') {
          if (typeof value === 'object') {
            for (const key of Object.keys(value)) {
              const params = propName + '[' + key + ']'
              const subPart = encodeURIComponent(params) + '='
              url += subPart + encodeURIComponent(value[key]) + '&'
            }
          } else {
            url += part + encodeURIComponent(value) + '&'
          }
        }
      }
      url = url.slice(0, -1)
      config.params = {}
      config.url = url
    }
    return config
  },
  (error: any) => {
    return Promise.reject(error)
  }
)

// Response interceptor
service.interceptors.response.use(
  (response: any) => {
    if (response.data && response.data.status === 401) {
      router.push('/login')
    }
    if (response.data && response.data.code === 0) {
      ElMessage.error(response.data.msg || '操作失败')
    }
    return response
  },
  (error: any) => {
    if (error && error.response) {
      switch (error.response.status) {
        case 401:
          router.push('/login')
          break
      }
    }
    return Promise.reject(error)
  }
)

export default service

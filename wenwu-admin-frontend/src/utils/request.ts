import axios, { AxiosError, InternalAxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'
import { getToken, removeToken, setToken } from './token'
import router from '@/router'

const request = axios.create({
  baseURL: '/api/admin',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
})

// 请求拦截器：自动注入 Token
request.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截器：统一错误处理
request.interceptors.response.use(
  (response) => {
    return response
  },
  async (error: AxiosError<{ message?: string }>) => {
    if (error.response) {
      const { status, data } = error.response

      switch (status) {
        case 401:
          removeToken()
          ElMessage.error('登录已过期，请重新登录')
          router.push('/login')
          break
        case 403:
          ElMessage.error(data?.message || '无操作权限')
          break
        case 404:
          ElMessage.warning('请求的资源不存在')
          break
        case 409:
          ElMessage.warning(data?.message || '数据冲突，请刷新后重试')
          break
        case 500:
          ElMessage.error('服务器内部错误，请联系技术支持')
          break
        default:
          ElMessage.error(data?.message || `请求失败 (${status})`)
      }
    } else if (error.request) {
      ElMessage.error('网络连接失败，请检查网络')
    }
    return Promise.reject(error)
  }
)

export default request

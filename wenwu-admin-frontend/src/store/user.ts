import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '@/utils/request'
import { getToken, setToken, setRefreshToken, removeToken, getRefreshToken } from '@/utils/token'
import router from '@/router'

interface LoginRequest {
  username: string
  password: string
  captcha: string
  captchaUuid: string
}

interface UserInfo {
  id: number
  username: string
  realName?: string
  roleCode?: string
}

export const useUserStore = defineStore('user', () => {
  const user = ref<UserInfo | null>(null)
  const isLoggedIn = ref(!!getToken())

  async function login(loginData: LoginRequest) {
    const res = await request.post('/auth/login', loginData)
    const data = res.data.data
    setToken(data.accessToken)
    setRefreshToken(data.refreshToken)
    user.value = data.user
    isLoggedIn.value = true
    return data
  }

  async function fetchUserInfo() {
    try {
      const res = await request.get('/auth/me')
      user.value = res.data.data
      return res.data.data
    } catch {
      return null
    }
  }

  function logout() {
    const token = getToken()
    if (token) {
      request.post('/auth/logout').catch(() => {})
    }
    removeToken()
    user.value = null
    isLoggedIn.value = false
    router.push('/login')
  }

  return { user, isLoggedIn, login, fetchUserInfo, logout }
})

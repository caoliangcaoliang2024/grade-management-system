import { defineStore } from 'pinia'
import request from '@/api/request'

/**
 * 用户登录状态（token + 基本信息持久化到 localStorage）
 */
export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('gms_token') || '',
    user: JSON.parse(localStorage.getItem('gms_user') || 'null')
  }),
  getters: {
    role: (state) => state.user?.role || '',
    isAdmin: (state) => state.user?.role === 'ADMIN',
    isTeacher: (state) => state.user?.role === 'TEACHER',
    isStudent: (state) => state.user?.role === 'STUDENT',
    displayName: (state) => state.user?.realName || state.user?.username || ''
  },
  actions: {
    async login(form) {
      const res = await request.post('/auth/login', form)
      this.token = res.data.token
      this.user = res.data.user
      localStorage.setItem('gms_token', this.token)
      localStorage.setItem('gms_user', JSON.stringify(this.user))
      return res.data.user
    },
    async fetchInfo() {
      const res = await request.get('/auth/info')
      this.user = res.data
      localStorage.setItem('gms_user', JSON.stringify(this.user))
      return res.data
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('gms_token')
      localStorage.removeItem('gms_user')
    }
  }
})
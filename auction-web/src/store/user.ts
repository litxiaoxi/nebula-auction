import { defineStore } from 'pinia'
import { login as loginReq } from '@/api/auth'
import { getBalance as getBalanceReq, getMyInfo as getInfoReq } from '@/api/user'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: null as any,
    balance: null as number | null
  }),
  actions: {
    async login(loginForm: any) {
      const res: any = await loginReq(loginForm)
      this.token = res.data
      localStorage.setItem('token', res.data)
      await this.getUserInfo()
      await this.getBalance()
    },
    async getUserInfo() {
      const res: any = await getInfoReq()
      this.userInfo = res.data
      return res.data
    },
    async getBalance() {
      const res: any = await getBalanceReq()
      this.balance = res.data
      return res.data
    },
    logout() {
      this.token = ''
      this.userInfo = null
      this.balance = null
      localStorage.removeItem('token')
    }
  }
})

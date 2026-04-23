import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getUserInfo as fetchUserInfo } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))
  const initialized = ref(false)

  const setToken = (newToken) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const setUser = (newUser) => {
    user.value = newUser
    localStorage.setItem('user', JSON.stringify(newUser))
  }

  const logout = () => {
    token.value = ''
    user.value = null
    initialized.value = false
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  const getUserInfo = async () => {
    try {
      const res = await fetchUserInfo()
      setUser(res.data)
      initialized.value = true
      return res.data
    } catch (error) {
      console.error('获取用户信息失败', error)
      throw error
    }
  }

  return {
    token,
    user,
    initialized,
    setToken,
    setUser,
    logout,
    getUserInfo
  }
})

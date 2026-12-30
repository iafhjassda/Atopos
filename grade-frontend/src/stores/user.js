import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('grade_token') || '',
    user: JSON.parse(localStorage.getItem('grade_user') || 'null')
  }),
  getters: {
    role: state => state.user?.role || '',
    realName: state => state.user?.realName || '',
    relatedId: state => state.user?.relatedId || null,
    isAdmin: state => state.user?.role === 'ADMIN',
    isTeacher: state => state.user?.role === 'TEACHER',
    isStudent: state => state.user?.role === 'STUDENT'
  },
  actions: {
    setLogin(data) {
      this.token = data.token
      this.user = data.user
      localStorage.setItem('grade_token', data.token)
      localStorage.setItem('grade_user', JSON.stringify(data.user))
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('grade_token')
      localStorage.removeItem('grade_user')
    }
  }
})


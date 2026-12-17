import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { get, post } from '@/api/http'
import type { User } from '@/api/types'

interface LoginResult { token: string; user: User }
export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('flowdesk-token') || '')
  const user = ref<User | null>(JSON.parse(localStorage.getItem('flowdesk-user') || 'null'))
  const isLoggedIn = computed(() => !!token.value && !!user.value)
  const isStaff = computed(() => ['ADMIN', 'AGENT'].includes(user.value?.role || ''))
  const isAdmin = computed(() => user.value?.role === 'ADMIN')
  async function login(username: string, password: string) {
    const data = await post<LoginResult>('/auth/login', { username, password })
    token.value = data.token; user.value = data.user
    localStorage.setItem('flowdesk-token', data.token); localStorage.setItem('flowdesk-user', JSON.stringify(data.user))
  }
  async function refreshMe() {
    if (!token.value) return
    const data = await get<User>('/auth/me'); user.value = data; localStorage.setItem('flowdesk-user', JSON.stringify(data))
  }
  function logout() { token.value = ''; user.value = null; localStorage.removeItem('flowdesk-token'); localStorage.removeItem('flowdesk-user') }
  return { token, user, isLoggedIn, isStaff, isAdmin, login, refreshMe, logout }
})

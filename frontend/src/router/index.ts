import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import LoginView from '@/views/LoginView.vue'
import MainLayout from '@/components/MainLayout.vue'
import DashboardView from '@/views/DashboardView.vue'
import TicketsView from '@/views/TicketsView.vue'
import TicketDetailView from '@/views/TicketDetailView.vue'
import KnowledgeView from '@/views/KnowledgeView.vue'
import UsersView from '@/views/UsersView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: LoginView, meta: { guestOnly: true } },
    { path: '/', component: MainLayout, meta: { requiresAuth: true }, children: [
      { path: '', redirect: '/dashboard' }, { path: 'dashboard', component: DashboardView, meta: { title: '运营概览' } },
      { path: 'tickets', component: TicketsView, meta: { title: '工单中心' } },
      { path: 'tickets/:id', component: TicketDetailView, meta: { title: '工单详情' } },
      { path: 'knowledge', component: KnowledgeView, meta: { title: '知识库' } },
      { path: 'users', component: UsersView, meta: { title: '用户管理', adminOnly: true } },
    ] },
    { path: '/:pathMatch(.*)*', redirect: '/' },
  ],
})
router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth && !auth.isLoggedIn) return '/login'
  if (to.meta.guestOnly && auth.isLoggedIn) return '/dashboard'
  if (to.meta.adminOnly && !auth.isAdmin) return '/dashboard'
  return true
})
export default router

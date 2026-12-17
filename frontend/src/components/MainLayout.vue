<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import dayjs from 'dayjs'
import { get, patch, post } from '@/api/http'
import type { Notification } from '@/api/types'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()
const notifications = ref<Notification[]>([])
const unread = computed(() => notifications.value.filter(n => !n.read).length)
const title = computed(() => String(route.meta.title || '工作台'))
async function loadNotifications() { notifications.value = await get<Notification[]>('/notifications') }
async function markRead(item: Notification) {
  if (!item.read) { await patch(`/notifications/${item.id}/read`); item.read = true }
}
async function markAllRead() { await post('/notifications/read-all'); notifications.value.forEach(n => { n.read = true }) }
function logout() { auth.logout(); router.push('/login') }
onMounted(() => { loadNotifications().catch(() => undefined) })
</script>

<template>
  <div class="app-shell">
    <aside class="sidebar">
      <div class="brand"><div class="brand-mark">F</div><div><strong>FlowDesk</strong><span>ENTERPRISE SERVICE DESK</span></div></div>
      <div class="workspace-label">工作空间</div>
      <el-menu :default-active="route.path" router class="nav-menu">
        <el-menu-item index="/dashboard"><el-icon><DataLine /></el-icon><span>运营概览</span></el-menu-item>
        <el-menu-item index="/tickets"><el-icon><Tickets /></el-icon><span>工单中心</span></el-menu-item>
        <el-menu-item index="/knowledge"><el-icon><Reading /></el-icon><span>知识库</span></el-menu-item>
        <el-menu-item v-if="auth.isAdmin" index="/users"><el-icon><UserFilled /></el-icon><span>用户管理</span></el-menu-item>
      </el-menu>
      <div class="sidebar-bottom"><div class="service-status"><i></i><span>系统运行正常</span><small>DEMO ENVIRONMENT</small></div></div>
    </aside>

    <main class="main-area">
      <header class="topbar">
        <div><div class="breadcrumb">FlowDesk <span>/</span> {{ title }}</div><h1>{{ title }}</h1></div>
        <div class="top-actions">
          <el-popover placement="bottom-end" :width="340" trigger="click" @show="loadNotifications">
            <template #reference><el-badge :value="unread" :hidden="unread === 0"><el-button circle text><el-icon size="20"><Bell /></el-icon></el-button></el-badge></template>
            <div class="notice-head"><strong>消息通知</strong><el-button link type="primary" @click="markAllRead">全部已读</el-button></div>
            <div v-if="notifications.length" class="notice-list">
              <div v-for="item in notifications.slice(0, 8)" :key="item.id" class="notice-item" :class="{ unread: !item.read }" @click="markRead(item)">
                <b>{{ item.title }}</b><p>{{ item.content }}</p><small>{{ dayjs(item.createdAt).format('MM-DD HH:mm') }}</small>
              </div>
            </div><el-empty v-else description="暂无通知" :image-size="56" />
          </el-popover>
          <div class="profile"><div class="avatar">{{ auth.user?.displayName?.slice(0, 1) || 'U' }}</div><div><strong>{{ auth.user?.displayName }}</strong><small>{{ auth.user?.role === 'ADMIN' ? '系统管理员' : auth.user?.role === 'AGENT' ? '服务工程师' : '客户用户' }}</small></div></div>
          <el-button text @click="logout"><el-icon><SwitchButton /></el-icon>退出</el-button>
        </div>
      </header>
      <section class="page-content"><router-view /></section>
      <footer class="footer">FlowDesk · 企业服务工单管理平台 <span>Portfolio Demo / v1.0</span></footer>
    </main>
  </div>
</template>

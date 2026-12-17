<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { get, post } from '@/api/http'
import type { User } from '@/api/types'

const users = ref<User[]>([]); const loading = ref(false); const dialogVisible = ref(false); const saving = ref(false)
const form = reactive({ username: '', password: '', displayName: '', email: '', role: 'AGENT' })
async function load() { loading.value = true; try { users.value = await get<User[]>('/users') } finally { loading.value = false } }
async function create() {
  saving.value = true
  try { await post('/users', form); ElMessage.success('用户创建成功'); dialogVisible.value = false; Object.assign(form, { username: '', password: '', displayName: '', email: '', role: 'AGENT' }); await load() }
  finally { saving.value = false }
}
onMounted(load)
</script>

<template>
  <div class="users-page">
    <div class="welcome-row"><div><div class="section-kicker">ACCESS CONTROL</div><h2>用户与角色管理</h2><p>维护服务台成员账号及角色范围，遵循最小权限原则。</p></div><el-button type="primary" @click="dialogVisible=true"><el-icon><Plus /></el-icon>创建用户</el-button></div>
    <div class="panel"><div class="panel-heading"><div><strong>系统用户</strong><small>当前启用账号</small></div><span class="panel-chip">{{ users.length }} MEMBERS</span></div>
      <el-table :data="users" v-loading="loading"><el-table-column label="用户" min-width="220"><template #default="s"><div class="user-cell"><div class="avatar">{{ s.row.displayName.slice(0,1) }}</div><div><b>{{ s.row.displayName }}</b><small>{{ s.row.username }}</small></div></div></template></el-table-column><el-table-column prop="email" label="邮箱" min-width="200"/><el-table-column label="角色" width="140"><template #default="s"><el-tag :type="s.row.role==='ADMIN'?'danger':s.row.role==='AGENT'?'primary':'info'">{{ s.row.role==='ADMIN'?'管理员':s.row.role==='AGENT'?'客服人员':'客户' }}</el-tag></template></el-table-column><el-table-column label="状态" width="100"><template #default="s"><el-tag type="success">正常</el-tag></template></el-table-column></el-table>
    </div>
    <el-dialog v-model="dialogVisible" title="创建系统用户" width="520px"><el-form :model="form" label-position="top"><el-form-item label="用户名"><el-input v-model="form.username" /></el-form-item><el-form-item label="显示名称"><el-input v-model="form.displayName" /></el-form-item><el-form-item label="登录密码"><el-input v-model="form.password" type="password" show-password /></el-form-item><el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item><el-form-item label="角色"><el-select v-model="form.role" class="w-full"><el-option label="客服人员" value="AGENT"/><el-option label="客户" value="REQUESTER"/><el-option label="管理员" value="ADMIN"/></el-select></el-form-item></el-form><template #footer><el-button @click="dialogVisible=false">取消</el-button><el-button type="primary" :loading="saving" :disabled="!form.username.trim() || !form.password || !form.displayName.trim()" @click="create">创建账号</el-button></template></el-dialog>
  </div>
</template>

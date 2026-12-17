<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import dayjs from 'dayjs'
import { ElMessage } from 'element-plus'
import { get, post } from '@/api/http'
import type { Page, Ticket, User } from '@/api/types'
import { useAuthStore } from '@/stores/auth'

const router = useRouter(); const auth = useAuthStore()
const loading = ref(false); const creating = ref(false); const dialogVisible = ref(false)
const tickets = ref<Ticket[]>([]); const agents = ref<User[]>([])
const pagination = reactive({ page: 1, size: 10, total: 0 })
const filters = reactive({ keyword: '', status: '', priority: '' })
const form = reactive({ subject: '', description: '', category: '网络与 VPN', priority: 'MEDIUM' })
const statusOptions = [{ label: '待分配', value: 'NEW' }, { label: '已分配', value: 'ASSIGNED' }, { label: '处理中', value: 'IN_PROGRESS' }, { label: '待客户反馈', value: 'PENDING_CUSTOMER' }, { label: '已解决', value: 'RESOLVED' }, { label: '已关闭', value: 'CLOSED' }]
const categoryOptions = ['网络与 VPN', '账号与权限', '终端设备', '邮件与协作', '会议室设备', '业务系统', '其他']
const statusLabel = (v: string) => statusOptions.find(x => x.value === v)?.label || v
const priorityLabel = (v: string) => ({ URGENT: '紧急', HIGH: '高', MEDIUM: '中', LOW: '低' } as Record<string, string>)[v] || v
const statusType = (v: string) => ({ NEW: 'warning', ASSIGNED: 'info', IN_PROGRESS: 'primary', PENDING_CUSTOMER: 'warning', RESOLVED: 'success', CLOSED: 'info' } as Record<string, 'success'|'info'|'warning'|'primary'>)[v] || 'info'
const priorityType = (v: string) => ({ URGENT: 'danger', HIGH: 'warning', MEDIUM: 'primary', LOW: 'info' } as Record<string, 'danger'|'warning'|'primary'|'info'>)[v] || 'info'
async function load() {
  loading.value = true
  try {
    const data = await get<Page<Ticket>>('/tickets', { ...filters, page: pagination.page, size: pagination.size })
    tickets.value = data.records; pagination.total = data.total
  } finally { loading.value = false }
}
async function loadAgents() { if (auth.isStaff) agents.value = await get<User[]>('/users', { role: 'AGENT' }) }
async function createTicket() {
  creating.value = true
  try {
    await post<Ticket>('/tickets', form)
    ElMessage.success('工单提交成功'); dialogVisible.value = false
    Object.assign(form, { subject: '', description: '', category: '网络与 VPN', priority: 'MEDIUM' })
    pagination.page = 1; await load()
  } finally { creating.value = false }
}
function openDetail(ticket: Ticket) { router.push(`/tickets/${ticket.id}`) }
function resetFilter() { Object.assign(filters, { keyword: '', status: '', priority: '' }); pagination.page = 1; load() }
onMounted(() => { load(); loadAgents() })
</script>

<template>
  <div class="list-page">
    <div class="welcome-row"><div><div class="section-kicker">REQUEST MANAGEMENT</div><h2>工单中心</h2><p>统一受理、分派和跟踪每一项服务请求。</p></div><el-button type="primary" @click="dialogVisible=true"><el-icon><Plus /></el-icon>新建工单</el-button></div>
    <div class="panel filter-panel">
      <div class="filter-fields"><el-input v-model="filters.keyword" placeholder="搜索编号、标题或描述" clearable @keyup.enter="pagination.page=1; load()"><template #prefix><el-icon><Search /></el-icon></template></el-input>
        <el-select v-model="filters.status" placeholder="全部状态" clearable><el-option v-for="o in statusOptions" :key="o.value" :label="o.label" :value="o.value" /></el-select>
        <el-select v-model="filters.priority" placeholder="全部优先级" clearable><el-option label="紧急" value="URGENT"/><el-option label="高" value="HIGH"/><el-option label="中" value="MEDIUM"/><el-option label="低" value="LOW"/></el-select>
        <el-button type="primary" @click="pagination.page=1; load()">筛选</el-button><el-button @click="resetFilter">重置</el-button></div>
      <div class="table-caption"><span>工单列表 <b>{{ pagination.total }}</b></span><small>{{ auth.isStaff ? '当前视图：全部服务请求' : '当前视图：我提交的请求' }}</small></div>
      <el-table v-loading="loading" :data="tickets" row-key="id" @row-click="openDetail" class="ticket-table">
        <el-table-column prop="ticketNo" label="工单编号" width="170"><template #default="scope"><span class="ticket-no">{{ scope.row.ticketNo }}</span></template></el-table-column>
        <el-table-column prop="subject" label="问题主题" min-width="220"><template #default="scope"><div class="subject-cell"><strong>{{ scope.row.subject }}</strong><small>{{ scope.row.category }}</small></div></template></el-table-column>
        <el-table-column label="优先级" width="90"><template #default="scope"><el-tag :type="priorityType(scope.row.priority)" effect="light" round>{{ priorityLabel(scope.row.priority) }}</el-tag></template></el-table-column>
        <el-table-column label="状态" width="115"><template #default="scope"><el-tag :type="statusType(scope.row.status)" effect="light">{{ statusLabel(scope.row.status) }}</el-tag></template></el-table-column>
        <el-table-column label="处理人" width="120"><template #default="scope"><span>{{ scope.row.assigneeName || '待指派' }}</span></template></el-table-column>
        <el-table-column label="SLA" width="100"><template #default="scope"><span v-if="scope.row.responseBreached || scope.row.resolutionBreached" class="sla-breach"><i></i>已超时</span><span v-else class="sla-normal">正常</span></template></el-table-column>
        <el-table-column label="创建时间" width="145"><template #default="scope"><span class="time-text">{{ dayjs(scope.row.createdAt).format('YYYY-MM-DD HH:mm') }}</span></template></el-table-column>
        <el-table-column label="操作" width="95" fixed="right"><template #default="scope"><el-button link type="primary" @click.stop="openDetail(scope.row)">查看详情</el-button></template></el-table-column>
      </el-table>
      <div class="pagination-row"><span>共 {{ pagination.total }} 条记录</span><el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.size" :total="pagination.total" :page-sizes="[10,20,50]" layout="sizes, prev, pager, next" @current-change="load" @size-change="pagination.page=1; load()" /></div>
    </div>

    <el-dialog v-model="dialogVisible" title="创建服务工单" width="620px" destroy-on-close>
      <el-form :model="form" label-position="top">
        <el-form-item label="问题主题" required><el-input v-model="form.subject" maxlength="160" show-word-limit placeholder="简要描述遇到的问题" /></el-form-item>
        <el-row :gutter="16"><el-col :span="12"><el-form-item label="问题分类"><el-select v-model="form.category" class="w-full"><el-option v-for="c in categoryOptions" :key="c" :label="c" :value="c" /></el-select></el-form-item></el-col><el-col :span="12"><el-form-item label="优先级"><el-select v-model="form.priority" class="w-full"><el-option label="低" value="LOW"/><el-option label="中" value="MEDIUM"/><el-option label="高" value="HIGH"/><el-option label="紧急" value="URGENT"/></el-select></el-form-item></el-col></el-row>
        <el-form-item label="问题描述" required><el-input v-model="form.description" type="textarea" :rows="5" maxlength="5000" show-word-limit placeholder="请填写问题现象、影响范围、已尝试的操作等信息" /></el-form-item>
        <div class="sla-hint"><el-icon><InfoFilled /></el-icon> 系统将根据优先级自动计算首次响应时限和解决时限。</div>
      </el-form>
      <template #footer><el-button @click="dialogVisible=false">取消</el-button><el-button type="primary" :loading="creating" :disabled="!form.subject.trim() || !form.description.trim()" @click="createTicket">提交工单</el-button></template>
    </el-dialog>
  </div>
</template>

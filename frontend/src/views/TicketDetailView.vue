<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import dayjs from 'dayjs'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, patch, post } from '@/api/http'
import type { TicketDetail, Ticket, User } from '@/api/types'
import { useAuthStore } from '@/stores/auth'

const route = useRoute(); const router = useRouter(); const auth = useAuthStore()
const detail = ref<TicketDetail | null>(null); const agents = ref<User[]>([]); const loading = ref(false)
const detailError = ref('')
const comment = reactive({ content: '', internalNote: false }); const worklog = reactive({ minutes: 30, description: '' })
const assigneeId = ref<string>()
const t = computed(() => detail.value?.ticket)
const staffActions = computed(() => {
  const status = t.value?.status
  if (!status || !auth.isStaff) return []
  const options: Record<string, { label: string; value: string }[]> = {
    NEW: [{ label: '开始处理', value: 'IN_PROGRESS' }], ASSIGNED: [{ label: '开始处理', value: 'IN_PROGRESS' }],
    IN_PROGRESS: [{ label: '等待客户反馈', value: 'PENDING_CUSTOMER' }, { label: '标记已解决', value: 'RESOLVED' }],
    PENDING_CUSTOMER: [{ label: '继续处理', value: 'IN_PROGRESS' }, { label: '标记已解决', value: 'RESOLVED' }],
    RESOLVED: [{ label: '重新打开', value: 'IN_PROGRESS' }, { label: '关闭工单', value: 'CLOSED' }], CLOSED: [{ label: '重新打开', value: 'IN_PROGRESS' }],
  }
  return options[status] || []
})
async function load() {
  loading.value = true
  detailError.value = ''
  try {
    detail.value = await get<TicketDetail>(`/tickets/${route.params.id}`)
    assigneeId.value = detail.value.ticket.assigneeId
  } catch (error) {
    detail.value = null
    detailError.value = error instanceof Error ? error.message : '工单详情暂时无法加载，请稍后重试。'
  } finally { loading.value = false }
}
async function loadAgents() { if (auth.isStaff) agents.value = await get<User[]>('/users', { role: 'AGENT' }) }
async function changeStatus(status: string) {
  await ElMessageBox.confirm(`确认将工单状态更新为「${status}」？`, '状态流转确认', { type: 'warning' })
  await patch<Ticket>(`/tickets/${route.params.id}/status`, { status, note: '通过工单详情页面操作' }); ElMessage.success('状态已更新'); await load()
}
async function assign() {
  if (!assigneeId.value) return
  await patch<Ticket>(`/tickets/${route.params.id}/assignee`, { assigneeId: assigneeId.value }); ElMessage.success('工单已指派'); await load()
}
async function sendComment() {
  if (!comment.content.trim()) return
  await post(`/tickets/${route.params.id}/comments`, comment); comment.content = ''; comment.internalNote = false; ElMessage.success('回复已发送'); await load()
}
async function addWorklog() {
  if (!worklog.description.trim()) return
  await post(`/tickets/${route.params.id}/worklogs`, worklog); worklog.description = ''; ElMessage.success('工时已登记'); await load()
}
const statusLabel = (v?: string) => ({ NEW: '待分配', ASSIGNED: '已分配', IN_PROGRESS: '处理中', PENDING_CUSTOMER: '待客户反馈', RESOLVED: '已解决', CLOSED: '已关闭' } as Record<string, string>)[v || ''] || v || '-'
const priorityLabel = (v?: string) => ({ URGENT: '紧急', HIGH: '高', MEDIUM: '中', LOW: '低' } as Record<string, string>)[v || ''] || v || '-'
const actionLabel = (v: string) => ({ CREATED: '创建工单', ASSIGNED: '分派处理人', STATUS_CHANGED: '状态变更', COMMENTED: '添加回复', INTERNAL_NOTE: '添加内部备注', WORKLOG_ADDED: '登记处理工时' } as Record<string, string>)[v] || v
onMounted(() => { load(); loadAgents() })
watch(() => route.params.id, () => load())
</script>

<template>
  <div v-loading="loading" class="detail-page" v-if="detail">
    <div class="detail-back"><el-button text @click="router.push('/tickets')"><el-icon><ArrowLeft /></el-icon>返回工单列表</el-button><span class="ticket-no">{{ t?.ticketNo }}</span></div>
    <div class="detail-heading"><div><div class="section-kicker">TICKET DETAIL</div><h2>{{ t?.subject }}</h2><div class="heading-tags"><el-tag>{{ statusLabel(t?.status) }}</el-tag><el-tag type="warning" effect="light">{{ priorityLabel(t?.priority) }}优先级</el-tag><span>{{ t?.category }}</span></div></div>
      <div v-if="auth.isStaff" class="heading-actions"><el-select v-model="assigneeId" placeholder="选择处理人" clearable style="width:150px"><el-option v-for="agent in agents" :key="agent.id" :label="agent.displayName" :value="agent.id" /></el-select><el-button @click="assign" :disabled="!assigneeId">指派</el-button><el-dropdown v-if="staffActions.length" @command="changeStatus"><el-button type="primary">流转状态<el-icon class="el-icon--right"><ArrowDown /></el-icon></el-button><template #dropdown><el-dropdown-menu><el-dropdown-item v-for="a in staffActions" :key="a.value" :command="a.value">{{ a.label }}</el-dropdown-item></el-dropdown-menu></template></el-dropdown></div>
      <el-button v-else-if="t?.status === 'RESOLVED'" type="primary" @click="changeStatus('CLOSED')">确认解决并关闭</el-button>
    </div>
    <div class="detail-grid">
      <div class="detail-main">
        <div class="panel description-panel"><div class="panel-heading"><strong>问题描述</strong><small>客户提交的原始信息</small></div><p class="description-text">{{ t?.description }}</p><div class="ticket-meta"><div><small>提交人</small><b>{{ t?.requesterName }}</b></div><div><small>当前处理人</small><b>{{ t?.assigneeName || '待分配' }}</b></div><div><small>创建时间</small><b>{{ dayjs(t?.createdAt).format('YYYY-MM-DD HH:mm') }}</b></div><div><small>最后更新</small><b>{{ dayjs(t?.updatedAt).format('YYYY-MM-DD HH:mm') }}</b></div></div></div>
        <div class="panel"><div class="panel-heading"><div><strong>沟通记录</strong><small>客户回复与内部协作</small></div><span class="panel-chip">{{ detail.comments.length }} COMMENTS</span></div>
          <div v-if="detail.comments.length" class="comment-list"><div v-for="item in detail.comments" :key="item.id" class="comment-item"><div class="avatar small-avatar">{{ item.authorName.slice(0,1) }}</div><div class="comment-body"><div class="comment-author"><b>{{ item.authorName }}</b><el-tag v-if="item.internalNote" type="warning" size="small">内部备注</el-tag><small>{{ dayjs(item.createdAt).format('YYYY-MM-DD HH:mm') }}</small></div><p>{{ item.content }}</p></div></div></div><el-empty v-else description="暂无沟通记录" :image-size="60" />
          <div class="comment-editor"><el-input v-model="comment.content" type="textarea" :rows="3" placeholder="输入回复内容，补充处理进展或向客户确认信息..."/><div class="editor-actions"><el-checkbox v-if="auth.isStaff" v-model="comment.internalNote">仅内部可见</el-checkbox><el-button type="primary" :disabled="!comment.content.trim()" @click="sendComment">发送回复</el-button></div></div>
        </div>
        <div v-if="auth.isStaff" class="panel"><div class="panel-heading"><div><strong>处理工时</strong><small>记录排查、沟通及修复耗时</small></div></div><div class="worklog-form"><el-input-number v-model="worklog.minutes" :min="1" :max="1440" controls-position="right"/><span>分钟</span><el-input v-model="worklog.description" placeholder="填写本次处理工作内容"/><el-button @click="addWorklog" :disabled="!worklog.description.trim()">登记工时</el-button></div><div v-if="detail.worklogs.length" class="worklog-list"><div v-for="item in detail.worklogs" :key="item.id"><span>{{ item.userName }} · {{ dayjs(item.createdAt).format('MM-DD HH:mm') }}</span><b>{{ item.minutes }} 分钟</b><p>{{ item.description }}</p></div></div></div>
      </div>
      <aside class="detail-side">
        <div class="panel sla-panel"><div class="panel-heading"><strong>SLA 服务时限</strong></div><div class="sla-line"><div><small>首次响应时限</small><b>{{ t?.responseDueAt ? dayjs(t.responseDueAt).format('MM-DD HH:mm') : '-' }}</b></div><el-tag v-if="t?.responseBreached" type="danger">已超时</el-tag><el-tag v-else type="success">{{ t?.firstRespondedAt ? '已响应' : '未超时' }}</el-tag></div><el-divider/><div class="sla-line"><div><small>解决时限</small><b>{{ t?.resolveDueAt ? dayjs(t.resolveDueAt).format('MM-DD HH:mm') : '-' }}</b></div><el-tag v-if="t?.resolutionBreached" type="danger">已超时</el-tag><el-tag v-else type="success">{{ t?.resolvedAt ? '已解决' : '未超时' }}</el-tag></div></div>
        <div class="panel timeline-panel"><div class="panel-heading"><strong>操作轨迹</strong></div><el-timeline><el-timeline-item v-for="item in detail.history" :key="item.id" :timestamp="dayjs(item.createdAt).format('MM-DD HH:mm')" placement="top" size="small"><b>{{ actionLabel(item.action) }}</b><p>{{ item.operatorName }}<span v-if="item.fromStatus || item.toStatus"> · {{ statusLabel(item.fromStatus) }} → {{ statusLabel(item.toStatus) }}</span></p><small v-if="item.detail">{{ item.detail }}</small></el-timeline-item></el-timeline></div>
      </aside>
    </div>
  </div>
  <el-empty v-else-if="detailError && !loading" :description="detailError">
    <el-button type="primary" @click="router.push('/tickets')">返回工单列表</el-button>
    <el-button @click="load">重试</el-button>
  </el-empty>
  <el-skeleton v-else :rows="8" animated />
</template>

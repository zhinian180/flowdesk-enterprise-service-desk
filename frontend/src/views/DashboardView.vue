<script setup lang="ts">
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { get } from '@/api/http'
import type { Dashboard } from '@/api/types'
import { ElMessage } from 'element-plus'

const summary = ref<Dashboard | null>(null)
const trendEl = ref<HTMLDivElement>()
const priorityEl = ref<HTMLDivElement>()
let trendChart: echarts.ECharts | undefined
let priorityChart: echarts.ECharts | undefined
const statusLabels: Record<string, string> = { NEW: '待分配', ASSIGNED: '已分配', IN_PROGRESS: '处理中', PENDING_CUSTOMER: '待客户反馈', RESOLVED: '已解决', CLOSED: '已关闭' }
async function load() {
  summary.value = await get<Dashboard>('/dashboard/summary')
  await nextTick()
  renderCharts()
}
function renderCharts() {
  if (!summary.value) return
  if (trendEl.value) {
    trendChart?.dispose(); trendChart = echarts.init(trendEl.value)
    trendChart.setOption({ tooltip: { trigger: 'axis' }, grid: { left: 34, right: 18, top: 24, bottom: 24 }, xAxis: { type: 'category', data: summary.value.createdTrend.map(x => x.date.slice(5)), axisLine: { lineStyle: { color: '#e4eaf2' } }, axisLabel: { color: '#8592a6' } }, yAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { color: '#edf1f6' } }, axisLabel: { color: '#8592a6' } }, series: [{ name: '新增工单', type: 'line', smooth: true, data: summary.value.createdTrend.map(x => x.count), symbolSize: 7, lineStyle: { width: 3 }, areaStyle: { opacity: 0.08 } }] })
  }
  if (priorityEl.value) {
    priorityChart?.dispose(); priorityChart = echarts.init(priorityEl.value)
    priorityChart.setOption({ tooltip: { trigger: 'item' }, legend: { bottom: 0, textStyle: { color: '#748197' } }, series: [{ type: 'pie', radius: ['48%', '72%'], center: ['50%', '44%'], label: { show: false }, data: summary.value.priorityDistribution.map(x => ({ name: ({ URGENT: '紧急', HIGH: '高', MEDIUM: '中', LOW: '低' } as Record<string, string>)[x.priority], value: x.count })) }] })
  }
}
function resize() { trendChart?.resize(); priorityChart?.resize() }
onMounted(() => { load().catch(() => ElMessage.error('看板加载失败')); window.addEventListener('resize', resize) })
onBeforeUnmount(() => { window.removeEventListener('resize', resize); trendChart?.dispose(); priorityChart?.dispose() })
</script>

<template>
  <div v-if="summary" class="dashboard-page">
    <div class="welcome-row"><div><div class="section-kicker">SERVICE OVERVIEW</div><h2>服务运营总览</h2><p>跟踪工单处理进展，及时发现服务风险。</p></div><el-button @click="load"><el-icon><Refresh /></el-icon>刷新数据</el-button></div>
    <div class="metric-grid">
      <div class="metric-card"><div class="metric-icon navy"><el-icon><Tickets /></el-icon></div><span>工单总量</span><strong>{{ summary.total }}</strong><small>全部累计工单</small></div>
      <div class="metric-card"><div class="metric-icon orange"><el-icon><Clock /></el-icon></div><span>待处理工单</span><strong>{{ summary.open }}</strong><small>尚未完成的服务请求</small></div>
      <div class="metric-card"><div class="metric-icon blue"><el-icon><Loading /></el-icon></div><span>处理中</span><strong>{{ summary.inProgress }}</strong><small>工程师正在跟进</small></div>
      <div class="metric-card"><div class="metric-icon green"><el-icon><CircleCheck /></el-icon></div><span>已解决</span><strong>{{ summary.resolved + summary.closed }}</strong><small>已解决或已关闭</small></div>
    </div>
    <div class="risk-row"><div class="risk-card"><div class="risk-icon"><el-icon><WarningFilled /></el-icon></div><div><small>首次响应 SLA 超时</small><strong>{{ summary.responseBreaches }}</strong></div><span>需优先关注</span></div><div class="risk-card"><div class="risk-icon"><el-icon><AlarmClock /></el-icon></div><div><small>解决时限 SLA 超时</small><strong>{{ summary.resolutionBreaches }}</strong></div><span>持续跟进</span></div></div>
    <div class="chart-grid">
      <div class="panel chart-panel"><div class="panel-heading"><div><strong>工单新增趋势</strong><small>近 7 天创建量</small></div><span class="panel-chip">LAST 7 DAYS</span></div><div ref="trendEl" class="chart-canvas"></div></div>
      <div class="panel chart-panel"><div class="panel-heading"><div><strong>工单优先级分布</strong><small>按紧急程度统计</small></div><span class="panel-chip">PRIORITY</span></div><div ref="priorityEl" class="chart-canvas"></div></div>
    </div>
    <div class="panel status-panel"><div class="panel-heading"><div><strong>工单状态分布</strong><small>当前业务流程中的数量</small></div></div><div class="status-grid"><div v-for="(value, key) in summary.statusDistribution" :key="key" class="status-item"><span>{{ statusLabels[key] || key }}</span><strong>{{ value }}</strong><div class="progress-track"><i :style="{ width: summary.total ? `${value / summary.total * 100}%` : '0%' }"></i></div></div></div></div>
  </div>
  <el-skeleton v-else :rows="8" animated />
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore(); const router = useRouter()
const loading = ref(false)
const form = reactive({ username: '', password: '' })
async function submit() {
  loading.value = true
  try { await auth.login(form.username, form.password); ElMessage.success('登录成功'); router.push('/dashboard') }
  finally { loading.value = false }
}
</script>

<template>
  <div class="login-page">
    <div class="login-visual">
      <div class="login-brand"><div class="brand-mark">F</div><strong>FlowDesk</strong></div>
      <div class="login-copy"><div class="eyebrow">SERVICE OPERATIONS PLATFORM</div><h1>让每一次服务请求<br />都有回应。</h1><p>从请求受理、任务协同到服务质量分析，构建可追踪、可度量的企业服务闭环。</p></div>
      <div class="login-visual-foot">SERVICE WITH CLARITY · BUILT FOR TEAMS</div>
    </div>
    <div class="login-form-wrap">
      <div class="login-form-card">
        <div class="eyebrow blue">WELCOME BACK</div><h2>登录工作台</h2><p class="muted">进入工单协作与服务运营工作台</p>
        <el-form :model="form" label-position="top" @keyup.enter="submit">
          <el-form-item label="账号"><el-input v-model="form.username" size="large" placeholder="请输入用户名"><template #prefix><el-icon><User /></el-icon></template></el-input></el-form-item>
          <el-form-item label="密码"><el-input v-model="form.password" type="password" show-password size="large" placeholder="请输入密码"><template #prefix><el-icon><Lock /></el-icon></template></el-input></el-form-item>
          <el-button type="primary" size="large" class="login-submit" :loading="loading" @click="submit">登录系统 <el-icon class="el-icon--right"><ArrowRight /></el-icon></el-button>
        </el-form>
      </div>
      <div class="login-copyright">© 2026 FlowDesk · Portfolio Project</div>
    </div>
  </div>
</template>

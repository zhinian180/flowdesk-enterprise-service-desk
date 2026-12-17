<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import dayjs from 'dayjs'
import { ElMessage } from 'element-plus'
import { get, post } from '@/api/http'
import type { Article } from '@/api/types'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore(); const articles = ref<Article[]>([]); const keyword = ref(''); const active = ref<Article | null>(null)
const dialogVisible = ref(false); const loading = ref(false); const saving = ref(false)
const form = reactive({ title: '', category: '常见问题', content: '', tags: '', published: true })
async function load() { loading.value = true; try { articles.value = await get<Article[]>('/knowledge', { keyword: keyword.value }) } finally { loading.value = false } }
async function createArticle() {
  saving.value = true
  try { await post('/knowledge', form); ElMessage.success('知识文章已发布'); dialogVisible.value = false; Object.assign(form, { title: '', category: '常见问题', content: '', tags: '', published: true }); await load() }
  finally { saving.value = false }
}
onMounted(load)
</script>

<template>
  <div class="knowledge-page">
    <div class="welcome-row"><div><div class="section-kicker">KNOWLEDGE CENTER</div><h2>服务知识库</h2><p>将高频问题的解决方案沉淀为可复用的服务知识。</p></div><el-button v-if="auth.isStaff" type="primary" @click="dialogVisible=true"><el-icon><Plus /></el-icon>新建文章</el-button></div>
    <div class="knowledge-search"><el-input v-model="keyword" size="large" placeholder="搜索问题、解决方案或关键词" clearable @keyup.enter="load"><template #prefix><el-icon><Search /></el-icon></template></el-input><el-button type="primary" size="large" @click="load">搜索知识</el-button></div>
    <div class="knowledge-layout">
      <div class="article-grid" v-loading="loading">
        <div v-for="article in articles" :key="article.id" class="article-card" :class="{ selected: active?.id === article.id }" @click="active=article">
          <div class="article-icon"><el-icon><Document /></el-icon></div><span class="article-category">{{ article.category }}</span><h3>{{ article.title }}</h3><p>{{ article.content.slice(0, 110) }}{{ article.content.length > 110 ? '...' : '' }}</p><div class="article-footer"><span>{{ article.tags || '服务知识' }}</span><small>{{ dayjs(article.updatedAt).format('YYYY-MM-DD') }}</small></div>
        </div>
        <el-empty v-if="!loading && !articles.length" description="没有找到匹配的知识文章" />
      </div>
      <div v-if="active" class="panel article-detail"><div class="detail-top"><span class="article-category">{{ active.category }}</span><el-button text @click="active=null"><el-icon><Close /></el-icon></el-button></div><h2>{{ active.title }}</h2><small class="muted">更新于 {{ dayjs(active.updatedAt).format('YYYY-MM-DD HH:mm') }}</small><el-divider/><p class="article-content">{{ active.content }}</p><div class="article-tags">{{ active.tags }}</div></div>
      <div v-else class="knowledge-hint"><div class="hint-icon"><el-icon><Reading /></el-icon></div><h3>知识驱动服务效率</h3><p>选择一篇文章查看完整解决步骤。客服人员可以将高频问题整理进知识库，减少重复排查。</p></div>
    </div>
    <el-dialog v-model="dialogVisible" title="新建知识文章" width="640px"><el-form :model="form" label-position="top"><el-form-item label="文章标题" required><el-input v-model="form.title" maxlength="180" /></el-form-item><el-form-item label="分类"><el-input v-model="form.category" /></el-form-item><el-form-item label="内容" required><el-input v-model="form.content" type="textarea" :rows="8" placeholder="按步骤记录问题现象、排查方法和解决方案" /></el-form-item><el-form-item label="标签"><el-input v-model="form.tags" placeholder="用逗号分隔，例如 VPN,网络,DNS" /></el-form-item><el-checkbox v-model="form.published">立即发布</el-checkbox></el-form><template #footer><el-button @click="dialogVisible=false">取消</el-button><el-button type="primary" :loading="saving" :disabled="!form.title.trim() || !form.content.trim()" @click="createArticle">保存文章</el-button></template></el-dialog>
  </div>
</template>

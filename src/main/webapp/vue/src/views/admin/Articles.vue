<template>
  <div class="articles-admin">
    <div class="page-header">
      <h2>📝 文章管理</h2>
      <button class="add-btn" @click="$router.push('/admin/article/new')">+ 新建文章</button>
    </div>

    <div class="filters">
      <select v-model="filters.category" @change="loadArticles">
        <option value="">全部分类</option>
        <option value="PC">PC游戏</option>
        <option value="Switch">Switch</option>
        <option value="PS">PS游戏</option>
        <option value="Xbox">Xbox</option>
        <option value="修改器">修改器</option>
        <option value="虚拟机">虚拟机</option>
      </select>
      <select v-model="filters.published" @change="loadArticles">
        <option value="">全部状态</option>
        <option value="true">已发布</option>
        <option value="false">未发布</option>
      </select>
      <button @click="loadArticles">筛选</button>
    </div>

    <div v-if="loading" class="loading">加载中...</div>
    <div v-else-if="articles.length === 0" class="empty-state">
      暂无文章，<button @click="$router.push('/admin/article/new')">新建一篇</button>
    </div>
    <div v-else class="articles-table">
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>标题</th>
            <th>分类</th>
            <th>状态</th>
            <th>浏览</th>
            <th>日期</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="article in articles" :key="article.id">
            <td>{{ article.id }}</td>
            <td class="title-cell">{{ article.title }}</td>
            <td>{{ article.category }}</td>
            <td>
              <span :class="['status', article.published ? 'published' : 'draft']">
                {{ article.published ? '已发布' : '草稿' }}
              </span>
            </td>
            <td>{{ article.views || 0 }}</td>
            <td>{{ formatDate(article.createdAt) }}</td>
            <td>
              <button @click="editArticle(article.id)">编辑</button>
              <button @click="togglePublish(article)" class="publish-btn">
                {{ article.published ? '取消发布' : '发布' }}
              </button>
              <button @click="deleteArticle(article.id)" class="delete-btn">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="pagination" v-if="totalPages > 1">
      <button @click="page--" :disabled="page <= 1">上一页</button>
      <span>第 {{ page }} / {{ totalPages }} 页</span>
      <button @click="page++" :disabled="page >= totalPages">下一页</button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import api from '@/assets/js/api'

const router = useRouter()

const loading = ref(false)
const articles = ref([])
const page = ref(1)
const pageSize = ref(15)
const totalPages = ref(1)
const filters = ref({ category: '', published: '' })

onMounted(() => loadArticles())

watch(page, () => loadArticles())

function loadArticles() {
  loading.value = true
  const params = { page: page.value - 1, size: pageSize.value, includeAll: true }
  if (filters.value.category) params.category = filters.value.category
  if (filters.value.published !== '') {
    params.published = filters.value.published === 'true'
  }
  
  api.getArticles(params).then(res => {
    articles.value = res.data.data.content || []
    const total = res.data.data.totalElements || 0
    totalPages.value = Math.ceil(total / pageSize.value) || 1
  }).catch(err => {
    console.error('加载文章失败:', err)
  }).finally(() => {
    loading.value = false
  })
}

function editArticle(id) {
  router.push(`/admin/article/edit/${id}`)
}

function togglePublish(article) {
  api.updateArticle(article.id, { ...article, published: !article.published }).then(() => {
    loadArticles()
  }).catch(err => {
    alert(err.response?.data?.message || '操作失败')
  })
}

function deleteArticle(id) {
  if (confirm('确定删除这篇文章？')) {
    api.deleteArticle(id).then(() => {
      loadArticles()
    }).catch(err => {
      alert(err.response?.data?.message || '删除失败')
    })
  }
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}
</script>

<style lang="scss" scoped>
.articles-admin {
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;

  h2 { font-size: 20px; }

  .add-btn {
    padding: 10px 20px;
    background: #ff6b35;
    color: white;
    border: none;
    border-radius: 6px;
    cursor: pointer;
    font-size: 14px;

    &:hover { background: #ff5722; }
  }
}

.filters {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;

  select, button {
    padding: 8px 12px;
    border: 1px solid #ddd;
    border-radius: 4px;
    font-size: 13px;
  }

  button {
    background: white;
    cursor: pointer;

    &:hover { background: #f0f2f5; }
  }
}

.loading, .empty-state {
  text-align: center;
  padding: 40px;
  color: #666;
  background: white;
  border-radius: 8px;

  button {
    color: #ff6b35;
    background: none;
    border: none;
    cursor: pointer;
    text-decoration: underline;
  }
}

.articles-table {
  background: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);

  table {
    width: 100%;
    border-collapse: collapse;

    th, td {
      padding: 12px 15px;
      text-align: left;
      border-bottom: 1px solid #eee;
      font-size: 13px;
    }

    th {
      background: #f8f9fa;
      font-weight: 600;
      color: #666;
    }

    .title-cell {
      max-width: 300px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .status {
      padding: 3px 8px;
      border-radius: 3px;
      font-size: 12px;

      &.published { background: #e8f5e9; color: #4caf50; }
      &.draft { background: #fff3e0; color: #ff9800; }
    }

    button {
      padding: 5px 10px;
      border: 1px solid #ddd;
      border-radius: 4px;
      background: white;
      cursor: pointer;
      font-size: 12px;
      margin-right: 5px;

      &:hover { background: #f0f2f5; }

      &.publish-btn { border-color: #4caf50; color: #4caf50; }
      &.delete-btn { border-color: #f44336; color: #f44336; }
    }
  }
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 15px;
  margin-top: 20px;

  button {
    padding: 8px 16px;
    border: 1px solid #ddd;
    border-radius: 4px;
    background: white;
    cursor: pointer;

    &:disabled {
      opacity: 0.5;
      cursor: not-allowed;
    }

    &:hover:not(:disabled) { background: #f0f2f5; }
  }

  span { color: #666; font-size: 14px; }
}
</style>
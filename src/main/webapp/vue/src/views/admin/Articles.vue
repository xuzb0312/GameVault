<template>
  <div class="articles-admin">
    <!-- 统一顶部导航 -->
    <header class="site-header">
      <div class="header-container">
        <a href="#/" class="logo">🎮 GameVault</a>
        <nav class="nav-menu">
          <a href="#/" class="nav-item">首页</a>
          <a href="#/category/pc" class="nav-item">PC游戏</a>
          <a href="#/category/switch" class="nav-item">Switch</a>
          <a href="#/category/ps" class="nav-item">PS游戏</a>
          <a href="#/category/xbox" class="nav-item">Xbox</a>
        </nav>
        <div class="header-right">
          <div class="user-info">
            <span>{{ username }}</span>
            <a href="#/admin" class="admin-link">← 管理后台</a>
            <a href="#/login" @click.prevent="logout">退出</a>
          </div>
        </div>
      </div>
    </header>

    <div class="admin-content">
    <div class="header">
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
      </select>
      <select v-model="filters.published">
        <option value="">全部状态</option>
        <option value="true">已发布</option>
        <option value="false">未发布</option>
      </select>
      <button @click="loadArticles">筛选</button>
    </div>

    <div class="articles-table">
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
            <td>{{ article.views }}</td>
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

    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '@/assets/js/api'

const router = useRouter()
const username = ref(localStorage.getItem('username') || 'admin')

onMounted(() => loadArticles())
const articles = ref([])
const filters = ref({ category: '', published: '' })

function loadArticles() {
  const params = { page: page.value, size: 15 }
  if (filters.value.category) params.category = filters.value.category
  
  api.getArticles(params).then(res => {
    let content = res.data.data.content
    if (filters.value.published === 'true') content = content.filter(a => a.published)
    if (filters.value.published === 'false') content = content.filter(a => !a.published)
    articles.value = content
  })
}

function editArticle(id) {
  router.push(`/admin/article/edit/${id}`)
}

function togglePublish(article) {
  api.updateArticle(article.id, { ...article, published: !article.published }).then(() => {
    loadArticles()
  })
}

function deleteArticle(id) {
  if (confirm('确定删除这篇文章？')) {
    api.deleteArticle(id).then(() => loadArticles())
  }
}

function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('username')
  window.location.href = '/'
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}
</script>

<style lang="scss" scoped>
* { margin: 0; padding: 0; box-sizing: border-box; }

.articles-admin {
  min-height: 100vh;
  background: #f0f2f5;
}

.site-header {
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
  color: white;
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: 0 2px 10px rgba(0,0,0,0.3);

  .header-container {
    max-width: 1400px;
    margin: 0 auto;
    padding: 0 20px;
    display: flex;
    align-items: center;
    height: 60px;
  }

  .logo {
    font-size: 22px;
    font-weight: bold;
    color: #ff6b35;
    margin-right: 40px;
    text-decoration: none;
  }

  .nav-menu {
    display: flex;
    gap: 5px;
    flex: 1;

    .nav-item {
      padding: 8px 16px;
      color: #ccc;
      text-decoration: none;
      border-radius: 4px;
      font-size: 14px;
      transition: all 0.3s;

      &:hover { color: white; background: rgba(255,255,255,0.1); }
    }
  }

  .header-right {
    .user-info {
      display: flex;
      gap: 15px;
      align-items: center;
      color: #ccc;
      font-size: 14px;

      .admin-link { color: gold; font-weight: bold; }
      a { color: #ff6b35; text-decoration: none; &:hover { color: #ff5722; } }
    }
  }
}

.admin-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;
}

.articles-admin {
  .header {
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
      background: #f0f2f5;
      cursor: pointer;

      &:hover { background: #e0e2e5; }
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
}
</style>
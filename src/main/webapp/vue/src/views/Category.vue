<template>
  <div class="page-with-header">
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
          <a href="#/login" class="login-btn" v-if="!isLoggedIn">登录</a>
          <a href="#/register" class="register-btn" v-if="!isLoggedIn">注册</a>
          <div class="user-info" v-if="isLoggedIn">
            <span>{{ username }}</span>
            <a href="#/admin" v-if="username === 'admin'" class="admin-link">管理</a>
            <a href="#/login" @click.prevent="logout">退出</a>
          </div>
        </div>
      </div>
    </header>

    <div class="page-content">
      <div class="content-wrapper">
        <div class="category-header">
          <h2>📂 {{ categoryName }}</h2>
          <span class="count">{{ articles.length }} 个游戏</span>
        </div>

        <div class="article-grid" v-if="articles.length">
          <div v-for="article in articles" :key="article.id" class="article-card" @click="goToArticle(article.id)">
            <div class="card-cover" :style="{ backgroundImage: 'url(' + getFullUrl(article.coverImage) + ')' }">
              <span v-if="article.requireVIP" class="vip-tag">VIP</span>
              <span class="free-tag" v-else>免费</span>
            </div>
            <div class="card-info">
              <h3>{{ article.title }}</h3>
              <p class="summary">{{ article.summary }}</p>
              <div class="meta">
                <span>👁 {{ article.views }}</span>
                <span>📅 {{ formatDate(article.createdAt) }}</span>
              </div>
            </div>
          </div>
        </div>

        <div v-if="!articles.length && !loading" class="empty">
          <p>暂无游戏</p>
        </div>

        <div class="load-more" v-if="hasMore" @click="loadMore">
          {{ loading ? '加载中...' : '加载更多' }}
        </div>
      </div>
    </div>

    <footer class="site-footer">
      <p>GameVault - 游戏分析分享平台 | 仅供学习交流</p>
    </footer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import api from '@/assets/js/api'

const route = useRoute()
const articles = ref([])
const loading = ref(false)
const currentPage = ref(0)
const hasMore = ref(true)
const isLoggedIn = ref(!!localStorage.getItem('token'))
const username = ref(localStorage.getItem('username') || '')

const categoryMap = { pc: 'PC游戏', switch: 'Switch', ps: 'PS游戏', xbox: 'Xbox', tools: '修改器', hypervisor: '虚拟机' }
const categoryName = computed(() => categoryMap[route.params.category] || route.params.category)

onMounted(() => loadArticles())

watch(() => route.params.category, () => {
  articles.value = []
  currentPage.value = 0
  hasMore.value = true
  loadArticles()
})

function loadArticles() {
  loading.value = true
  api.getArticles({ category: route.params.category, page: currentPage.value, size: 12 }).then(res => {
    const data = res.data.data
    if (currentPage.value === 0) {
      articles.value = data.content
    } else {
      articles.value = [...articles.value, ...data.content]
    }
    hasMore.value = data.currentPage < data.totalPages - 1
    currentPage.value++
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

function loadMore() {
  loadArticles()
}

function goToArticle(id) {
  window.location.href = `/#/article/${id}`
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('username')
  window.location.href = '/'
}

function getFullUrl(path) {
  if (!path) return '/images/default.jpg'
  if (path.startsWith('http')) return path
  if (path.includes('://') && path.includes('/uploads/')) return path
  if (path.startsWith('/api/uploads/')) return `http://localhost:8080${path}`
  return `http://localhost:8080/api${path}`
}
</script>

<style lang="scss" scoped>
* { margin: 0; padding: 0; box-sizing: border-box; }

.page-with-header { min-height: 100vh; background: #f0f2f5; }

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
  .logo { font-size: 22px; font-weight: bold; color: #ff6b35; margin-right: 40px; text-decoration: none; }
  .nav-menu { display: flex; gap: 5px; flex: 1; .nav-item { padding: 8px 16px; color: #ccc; text-decoration: none; border-radius: 4px; font-size: 14px; transition: all 0.3s; &:hover, &.active { color: white; background: rgba(255,255,255,0.1); } } }
  .header-right { display: flex; gap: 10px; align-items: center; .login-btn, .register-btn { padding: 8px 16px; border-radius: 4px; font-size: 14px; text-decoration: none; transition: all 0.3s; } .login-btn { color: #ccc; &:hover { color: white; } } .register-btn { background: #ff6b35; color: white; &:hover { background: #ff5722; } } .user-info { display: flex; gap: 15px; align-items: center; color: #ccc; font-size: 14px; .admin-link { color: gold; font-weight: bold; } a { color: #ff6b35; text-decoration: none; } } }
}

.page-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;
}

.content-wrapper {
  .category-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    h2 { font-size: 20px; }
    .count { color: #999; font-size: 14px; }
  }
}

.article-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  
  .article-card {
    background: white;
    border-radius: 8px;
    overflow: hidden;
    cursor: pointer;
    transition: all 0.3s;
    box-shadow: 0 2px 8px rgba(0,0,0,0.08);
    &:hover { transform: translateY(-5px); box-shadow: 0 4px 15px rgba(0,0,0,0.15); }
    
    .card-cover {
      height: 150px;
      background-size: cover;
      background-position: center;
      position: relative;
      .vip-tag { position: absolute; top: 10px; right: 10px; background: gold; color: #333; padding: 2px 8px; border-radius: 4px; font-size: 12px; font-weight: bold; }
      .free-tag { position: absolute; top: 10px; right: 10px; background: #4caf50; color: white; padding: 2px 8px; border-radius: 4px; font-size: 12px; font-weight: bold; }
    }
    
    .card-info {
      padding: 15px;
      h3 { font-size: 14px; margin-bottom: 8px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
      .summary { font-size: 12px; color: #666; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; margin-bottom: 10px; }
      .meta { display: flex; justify-content: space-between; font-size: 12px; color: #999; }
    }
  }
}

.empty {
  text-align: center;
  padding: 60px 20px;
  color: #999;
  background: white;
  border-radius: 8px;
}

.load-more {
  text-align: center;
  padding: 20px;
  color: #666;
  cursor: pointer;
  font-size: 14px;
  &:hover { color: #ff6b35; }
}

.site-footer {
  background: #1a1a2e;
  color: #666;
  text-align: center;
  padding: 20px;
  margin-top: 40px;
  p { font-size: 13px; }
}
</style>
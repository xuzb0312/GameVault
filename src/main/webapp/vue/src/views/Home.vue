<template>
  <div class="home">
    <!-- 顶部导航 -->
    <header class="site-header">
      <div class="header-container">
        <div class="logo">🎮 GameVault</div>
        <nav class="nav-menu">
          <a href="#" class="nav-item active">首页</a>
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

    <!-- 主内容区 -->
    <div class="main-container">
      <!-- 左侧内容 -->
      <div class="content-wrapper">
        <!-- 置顶推荐 -->
        <div class="featured-section" v-if="featuredArticles.length">
          <div class="section-header">
            <span class="hot-icon">🔥</span>
            <span class="section-title">IGN必玩推荐榜</span>
          </div>
          <div class="featured-grid">
            <div v-for="article in featuredArticles" :key="article.id" class="featured-item" @click="goToArticle(article.id)">
              <div class="featured-cover" :style="{ backgroundImage: 'url(' + getFullUrl(article.coverImage) + ')' }">
                <span v-if="article.requireVIP" class="vip-tag">VIP</span>
                <span class="free-tag" v-else>免费</span>
              </div>
              <div class="featured-info">
                <h3>{{ article.title }}</h3>
                <p class="article-summary">{{ article.summary }}</p>
                <div class="featured-meta">
                  <span class="author">区长</span>
                  <span class="date">{{ formatDate(article.createdAt) }}</span>
                  <span class="price" v-if="!article.requireVIP">免费</span>
                  <span class="price vip" v-else>VIP</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 最新游戏列表 -->
        <div class="latest-section">
          <div class="section-header">
            <span class="hot-icon">📚</span>
            <span class="section-title">最新游戏</span>
          </div>
          <div class="article-list">
            <div v-for="article in articles" :key="article.id" class="article-item" @click="goToArticle(article.id)">
              <div class="article-cover" :style="{ backgroundImage: 'url(' + getFullUrl(article.coverImage) + ')' }">
                <span v-if="article.requireVIP" class="vip-tag">VIP</span>
              </div>
              <div class="article-info">
                <h3>{{ article.title }}</h3>
                <p class="article-summary">{{ article.summary }}</p>
                <div class="article-meta">
                  <span>👁 {{ article.views }}</span>
                  <span>📅 {{ formatDate(article.createdAt) }}</span>
                  <span class="price" v-if="!article.requireVIP">免费</span>
                  <span class="price vip" v-else>VIP专享</span>
                </div>
              </div>
            </div>
          </div>
          <div class="load-more" v-if="hasMore" @click="loadMore">
            <span v-if="loading">加载中...</span>
            <span v-else>加载更多</span>
          </div>
        </div>
      </div>

      <!-- 右侧边栏 -->
      <aside class="sidebar">
        <div class="sidebar-section">
          <div class="section-header">
            <span class="section-title">📂 游戏分类</span>
          </div>
          <div class="category-list">
            <a href="#/category/pc" class="category-item">PC PLAY</a>
            <a href="#/category/switch" class="category-item">Switch</a>
            <a href="#/category/ps" class="category-item">PS游戏</a>
            <a href="#/category/xbox" class="category-item">Xbox</a>
            <a href="#/category/hypervisor" class="category-item">虚拟机</a>
            <a href="#/category/tools" class="category-item">修改器</a>
          </div>
        </div>

        <div class="sidebar-section">
          <div class="section-header">
            <span class="hot-icon">🔥</span>
            <span class="section-title">热门游戏</span>
          </div>
          <div class="hot-list">
            <div v-for="(article, index) in hotArticles" :key="article.id" class="hot-item" @click="goToArticle(article.id)">
              <span class="hot-num">{{ index + 1 }}</span>
              <span class="hot-title">{{ article.title }}</span>
              <span class="hot-views">{{ article.views }}热度</span>
            </div>
          </div>
        </div>

        <div class="sidebar-section notice">
          <p>⚠️ 本站点仅为个人学习交流，所有资源均转载自互联网</p>
          <p>📧 如有侵权请联系删除</p>
        </div>
      </aside>
    </div>

    <!-- 底部 -->
    <footer class="site-footer">
      <p>GameVault - 游戏分析分享平台 | 仅供学习交流</p>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/assets/js/api'

const articles = ref([])
const featuredArticles = ref([])
const hotArticles = ref([])
const loading = ref(false)
const currentPage = ref(0)
const hasMore = ref(true)
const isLoggedIn = ref(!!localStorage.getItem('token'))
const username = ref(localStorage.getItem('username') || '')

onMounted(() => {
  loadLatestArticles()
})

function loadLatestArticles() {
  loading.value = true
  api.getArticles({ page: currentPage.value, size: 12 }).then(res => {
    const data = res.data.data
    if (currentPage.value === 0) {
      featuredArticles.value = data.content.slice(0, 4)
      articles.value = data.content
      hotArticles.value = [...data.content].sort((a, b) => b.views - a.views).slice(0, 8)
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
  loadLatestArticles()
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
  isLoggedIn.value = false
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
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.home {
  min-height: 100vh;
  background: #f0f2f5;
  color: #333;
}

// 顶部导航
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
  }

  .nav-menu {
    display: flex;
    gap: 5px;
    flex: 1;

    .nav-item {
      padding: 8px 16px;
      color: #ccc;
      font-size: 14px;
      border-radius: 4px;
      transition: all 0.3s;

      &:hover, &.active {
        color: white;
        background: rgba(255,255,255,0.1);
      }
    }
  }

  .header-right {
    display: flex;
    gap: 10px;
    align-items: center;

    .login-btn, .register-btn {
      padding: 8px 16px;
      border-radius: 4px;
      font-size: 14px;
      transition: all 0.3s;
    }

    .login-btn {
      color: #ccc;
      &:hover { color: white; }
    }

    .register-btn {
      background: #ff6b35;
      color: white;
      &:hover { background: #ff5722; }
    }

    .user-info {
      display: flex;
      gap: 15px;
      align-items: center;
      color: #ccc;
      font-size: 14px;

      .admin-link {
        color: gold;
        font-weight: bold;
      }

      a { color: #ff6b35; }
    }
  }
}

// 主内容区
.main-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;
  display: flex;
  gap: 20px;
}

.content-wrapper {
  flex: 1;
  min-width: 0;
}

.sidebar {
  width: 300px;
  flex-shrink: 0;
}

// 区块标题
.section-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 0;
  border-bottom: 2px solid #ff6b35;
  margin-bottom: 15px;

  .hot-icon { font-size: 18px; }
  .section-title { font-size: 16px; font-weight: bold; color: #333; }
}

// 置顶推荐
.featured-section {
  background: white;
  border-radius: 8px;
  padding: 15px 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);

  .featured-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 15px;
  }

  .featured-item {
    background: #f8f9fa;
    border-radius: 6px;
    overflow: hidden;
    cursor: pointer;
    transition: all 0.3s;

    &:hover {
      transform: translateY(-3px);
      box-shadow: 0 4px 12px rgba(0,0,0,0.15);
    }
  }

  .featured-cover {
    height: 120px;
    background-size: cover;
    background-position: center;
    position: relative;

    .vip-tag, .free-tag {
      position: absolute;
      bottom: 8px;
      right: 8px;
      padding: 3px 8px;
      border-radius: 3px;
      font-size: 11px;
      font-weight: bold;
    }

    .vip-tag {
      background: gold;
      color: #333;
    }

    .free-tag {
      background: #4caf50;
      color: white;
    }
  }

  .featured-info {
    padding: 12px;

    h3 {
      font-size: 13px;
      margin-bottom: 6px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .article-summary {
      font-size: 12px;
      color: #666;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      margin-bottom: 8px;
    }

    .featured-meta {
      display: flex;
      gap: 10px;
      font-size: 11px;
      color: #999;

      .price {
        margin-left: auto;
        color: #4caf50;
        font-weight: bold;

        &.vip { color: gold; }
      }
    }
  }
}

// 最新游戏列表
.latest-section {
  background: white;
  border-radius: 8px;
  padding: 15px 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);

  .article-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }

  .article-item {
    display: flex;
    gap: 15px;
    padding: 12px;
    background: #f8f9fa;
    border-radius: 6px;
    cursor: pointer;
    transition: all 0.3s;

    &:hover {
      background: #f0f2f5;
      transform: translateX(3px);
    }
  }

  .article-cover {
    width: 160px;
    height: 100px;
    background-size: cover;
    background-position: center;
    border-radius: 4px;
    position: relative;
    flex-shrink: 0;

    .vip-tag {
      position: absolute;
      top: 5px;
      right: 5px;
      background: gold;
      color: #333;
      padding: 2px 6px;
      border-radius: 3px;
      font-size: 10px;
      font-weight: bold;
    }
  }

  .article-info {
    flex: 1;
    min-width: 0;

    h3 {
      font-size: 14px;
      margin-bottom: 6px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .article-summary {
      font-size: 12px;
      color: #666;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      margin-bottom: 8px;
    }

    .article-meta {
      display: flex;
      gap: 15px;
      font-size: 12px;
      color: #999;

      .price {
        color: #4caf50;
        font-weight: bold;

        &.vip { color: gold; }
      }
    }
  }

  .load-more {
    text-align: center;
    padding: 20px;
    color: #666;
    cursor: pointer;
    font-size: 14px;

    &:hover { color: #ff6b35; }
  }
}

// 侧边栏
.sidebar {
  display: flex;
  flex-direction: column;
  gap: 20px;

  .sidebar-section {
    background: white;
    border-radius: 8px;
    padding: 15px;
    box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  }

  .category-list {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;

    .category-item {
      padding: 8px 14px;
      background: #f0f2f5;
      border-radius: 4px;
      font-size: 13px;
      color: #333;
      transition: all 0.3s;

      &:hover {
        background: #ff6b35;
        color: white;
      }
    }
  }

  .hot-list {
    display: flex;
    flex-direction: column;
    gap: 10px;

    .hot-item {
      display: flex;
      align-items: center;
      gap: 10px;
      padding: 8px;
      background: #f8f9fa;
      border-radius: 4px;
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        background: #f0f2f5;
        transform: translateX(3px);
      }

      .hot-num {
        width: 20px;
        height: 20px;
        background: #ff6b35;
        color: white;
        border-radius: 3px;
        text-align: center;
        line-height: 20px;
        font-size: 12px;
        font-weight: bold;
      }

      .hot-title {
        flex: 1;
        font-size: 13px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .hot-views {
        font-size: 11px;
        color: #999;
      }
    }
  }

  .notice {
    p {
      font-size: 12px;
      color: #999;
      line-height: 1.8;
    }
  }
}

// 底部
.site-footer {
  background: #1a1a2e;
  color: #666;
  text-align: center;
  padding: 20px;
  margin-top: 40px;

  p { font-size: 13px; }
}
</style>
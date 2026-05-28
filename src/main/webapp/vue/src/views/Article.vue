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

    <div class="page-content" v-if="article">
      <div class="article-detail">
        <div class="article-header">
          <h1>{{ article.title }}</h1>
          <div class="meta">
            <span>作者：{{ article.author }}</span>
            <span>分类：{{ article.category }}</span>
            <span>标签：{{ article.tags }}</span>
            <span>浏览：{{ article.views }}</span>
            <span>{{ formatDate(article.createdAt) }}</span>
          </div>
          <div v-if="article.requireVIP" class="vip-notice">
            🔒 此内容为VIP专享
          </div>
        </div>

        <div class="article-body" v-html="renderedContent"></div>

        <div class="download-section" v-if="showDownloadLink">
          <h3>📥 下载连接</h3>
          <a :href="article.downloadLink" target="_blank" class="download-btn">点击下载</a>
        </div>
        <div class="vip-locked" v-else-if="article.requireVIP">
          <p>❤️ 开通VIP会员解锁所有下载链接</p>
          <button class="vip-btn">开通VIP</button>
        </div>
      </div>
    </div>

    <div v-else class="loading">
      <p>加载中...</p>
    </div>

    <footer class="site-footer">
      <p>GameVault - 游戏分析分享平台 | 仅供学习交流</p>
    </footer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import api from '@/assets/js/api'

const route = useRoute()
const article = ref(null)
const isLoggedIn = ref(!!localStorage.getItem('token'))
const username = ref(localStorage.getItem('username') || '')

onMounted(() => {
  loadArticle()
})

function loadArticle() {
  api.getArticle(route.params.id).then(res => {
    article.value = res.data.data
  }).catch(() => {
    console.error('加载失败')
  })
}

function getFullUrl(path) {
  if (!path) return ''
  if (path.startsWith('http')) return path
  // 兼容完整URL格式（http://localhost:8080/api/uploads/xxx.png）
  if (path.includes('://') && path.includes('/uploads/')) {
    return path
  }
  // 避免重复拼接：/api/uploads/xxx.png -> http://localhost:8080/api/uploads/xxx.png
  if (path.startsWith('/api/uploads/')) {
    return `http://localhost:8080${path}`
  }
  return `http://localhost:8080/api${path}`
}

const showDownloadLink = computed(() => {
  if (!article.value?.downloadLink) return false
  if (!article.value?.requireVIP) return true
  return isLoggedIn.value
})

const renderedContent = computed(() => {
  if (!article.value?.content) return ''
  let content = article.value.content
  // 简单Markdown渲染
  content = content.replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
  content = content.replace(/\*(.*?)\*/g, '<em>$1</em>')
  content = content.replace(/^## (.*)/gm, '<h2>$1</h2>')
  content = content.replace(/^# (.*)/gm, '<h1>$1</h1>')
  content = content.replace(/```([\s\S]*?)```/g, '<pre><code>$1</code></pre>')
  content = content.replace(/`([^`]+)`/g, '<code>$1</code>')
  content = content.replace(/!\[(.*?)\]\((.*?)\)/g, (match, alt, src) => `<img src="${getFullUrl(src)}" alt="${alt}" style="max-width:100%">`)
  content = content.replace(/\[(.*?)\]\((.*?)\)/g, '<a href="$2">$1</a>')
  content = content.replace(/^- (.*)/gm, '<li>$1</li>')
  content = content.replace(/\n/g, '<br>')
  return content
})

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
</script>

<style lang="scss" scoped>
* { margin: 0; padding: 0; box-sizing: border-box; }

.page-with-header { min-height: 100vh; background: #f0f2f5; display: flex; flex-direction: column; }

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
  flex: 1;
  max-width: 900px;
  margin: 0 auto;
  padding: 30px 20px;
  width: 100%;
}

.article-detail {
  background: white;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);

  .article-header {
    margin-bottom: 25px;
    padding-bottom: 20px;
    border-bottom: 1px solid #eee;

    h1 { font-size: 26px; margin-bottom: 15px; }
    .meta { display: flex; gap: 20px; color: #999; font-size: 14px; flex-wrap: wrap; }
    .vip-notice { margin-top: 15px; padding: 12px; background: #fff3cd; border-radius: 6px; color: #856404; font-size: 14px; }
  }

  .article-cover {
    margin-bottom: 25px;
    img { width: 100%; border-radius: 8px; }
  }

  .article-body {
    line-height: 1.8;
    font-size: 15px;
    color: #333;
    :deep(h1), :deep(h2) { margin: 20px 0 15px; }
    :deep(pre) { background: #f5f5f5; padding: 15px; border-radius: 6px; overflow-x: auto; }
    :deep(code) { background: #f5f5f5; padding: 2px 6px; border-radius: 3px; font-family: Consolas, monospace; }
    :deep(img) { max-width: 100%; border-radius: 6px; }
    :deep(a) { color: #ff6b35; }
  }

  .download-section {
    margin-top: 30px;
    padding: 25px;
    background: #e8f5e9;
    border-radius: 8px;
    h3 { margin-bottom: 15px; }
    .download-btn { display: inline-block; padding: 12px 40px; background: #4caf50; color: white; border-radius: 6px; font-size: 16px; text-decoration: none; &:hover { background: #45a049; } }
  }

  .vip-locked {
    margin-top: 30px;
    padding: 30px;
    background: #fff3cd;
    border-radius: 8px;
    text-align: center;
    p { margin-bottom: 15px; color: #856404; }
    .vip-btn { padding: 12px 40px; background: gold; color: #333; border: none; border-radius: 6px; font-size: 16px; cursor: pointer; }
  }
}

.loading {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
}

.site-footer {
  background: #1a1a2e;
  color: #666;
  text-align: center;
  padding: 20px;
  p { font-size: 13px; }
}
</style>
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

    <div class="page-content" v-if="user">
      <div class="profile-card">
        <div class="avatar">
          <img :src="user.avatar || '/images/default-avatar.png'" :alt="user.nickname">
        </div>
        <div class="info">
          <h2>{{ user.nickname || user.username }}</h2>
          <p>@{{ user.username }}</p>
          <p>{{ user.bio || '这个人很懒，什么都没写' }}</p>
          <div class="tags">
            <span :class="['role-tag', user.role.toLowerCase()]">{{ user.role }}</span>
            <span v-if="user.isVIP" class="vip-tag">VIP会员</span>
          </div>
          <p class="join-date">加入于：{{ formatDate(user.createdAt) }}</p>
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
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import api from '@/assets/js/api'

const route = useRoute()
const user = ref(null)
const isLoggedIn = ref(!!localStorage.getItem('token'))
const username = ref(localStorage.getItem('username') || '')

onMounted(() => {
  api.getUser(route.params.username).then(res => {
    user.value = res.data.data
  }).catch(() => {
    console.error('用户不存在')
  })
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
  max-width: 800px;
  margin: 0 auto;
  padding: 40px 20px;
  width: 100%;
}

.profile-card {
  background: white;
  border-radius: 12px;
  padding: 40px;
  display: flex;
  gap: 30px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);

  .avatar {
    width: 120px;
    height: 120px;
    border-radius: 50%;
    overflow: hidden;
    flex-shrink: 0;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }

  .info {
    flex: 1;

    h2 { margin-bottom: 5px; font-size: 22px; }
    p { color: #666; margin-bottom: 10px; }

    .tags { display: flex; gap: 10px; margin-bottom: 15px; }
    .role-tag {
      padding: 4px 12px;
      border-radius: 4px;
      font-size: 12px;
      &.user { background: #e3f2fd; color: #1976d2; }
      &.admin { background: #f3e5f5; color: #7b1fa2; }
      &.vip { background: #fff3e0; color: #f57c00; }
    }
    .vip-tag { padding: 4px 12px; border-radius: 4px; font-size: 12px; background: gold; color: #333; }
    .join-date { font-size: 12px; color: #999; }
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
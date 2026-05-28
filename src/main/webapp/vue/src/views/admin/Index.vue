<template>
  <div class="admin-layout">
    <aside class="admin-sidebar">
      <div class="logo">🎮 GameVault</div>
      <div class="admin-badge">后台管理</div>
      <nav class="admin-nav">
        <router-link to="/admin" class="nav-item" :class="{ active: $route.path === '/admin' }">
          📊 控制台
        </router-link>
        <router-link to="/admin/articles" class="nav-item" :class="{ active: $route.path.includes('/admin/articles') || $route.path.includes('/admin/article') }">
          📝 文章管理
        </router-link>
        <router-link to="/admin/images" class="nav-item" :class="{ active: $route.path.includes('/admin/images') }">
          🖼️ 图片管理
        </router-link>
        <router-link to="/" class="nav-item">
          ← 返回首页
        </router-link>
      </nav>
      <div class="user-info">
        <p>当前用户：{{ username }}</p>
        <button @click="logout">退出登录</button>
      </div>
    </aside>
    <main class="admin-main">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const username = ref(localStorage.getItem('username') || 'admin')

function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('username')
  router.push('/login')
}
</script>

<style lang="scss" scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
  background: #f0f2f5;
}

.admin-sidebar {
  width: 240px;
  background: #1a1a2e;
  color: white;
  padding: 20px;
  display: flex;
  flex-direction: column;
  flex-shrink: 0;

  .logo {
    font-size: 20px;
    font-weight: bold;
    color: #ff6b35;
    text-align: center;
    margin-bottom: 5px;
  }

  .admin-badge {
    text-align: center;
    font-size: 12px;
    color: #888;
    margin-bottom: 30px;
  }

  .admin-nav {
    flex: 1;

    .nav-item {
      display: block;
      padding: 12px 15px;
      color: #ccc;
      text-decoration: none;
      border-radius: 6px;
      margin-bottom: 5px;
      transition: all 0.3s;
      font-size: 14px;

      &:hover, &.active {
        background: rgba(255,107,53,0.2);
        color: #ff6b35;
      }
    }
  }

  .user-info {
    padding-top: 20px;
    border-top: 1px solid #333;

    p {
      font-size: 12px;
      color: #888;
      margin-bottom: 10px;
    }

    button {
      width: 100%;
      padding: 8px;
      background: #333;
      color: #ccc;
      border: none;
      border-radius: 4px;
      cursor: pointer;
      font-size: 13px;

      &:hover {
        background: #444;
        color: white;
      }
    }
  }
}

.admin-main {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  min-width: 0;
}
</style>
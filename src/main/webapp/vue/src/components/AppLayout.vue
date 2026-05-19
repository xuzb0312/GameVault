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
      <slot></slot>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const isLoggedIn = ref(!!localStorage.getItem('token'))
const username = ref(localStorage.getItem('username') || '')

function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('username')
  window.location.href = '/'
}
</script>

<style lang="scss">
* { margin: 0; padding: 0; box-sizing: border-box; }

.page-with-header {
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
      text-decoration: none;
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

      .admin-link { color: gold; font-weight: bold; }
      a { color: #ff6b35; text-decoration: none; }
    }
  }
}

.page-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;
}
</style>
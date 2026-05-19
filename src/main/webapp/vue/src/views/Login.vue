<template>
  <div class="login-page">
    <div class="login-box">
      <div class="logo">🎮 GameVault</div>
      <h2>登录账号</h2>
      <form @submit.prevent="handleLogin">
        <div class="form-group">
          <label>用户名</label>
          <input v-model="form.username" type="text" placeholder="请输入用户名" required />
        </div>
        <div class="form-group">
          <label>密码</label>
          <input v-model="form.password" type="password" placeholder="请输入密码" required />
        </div>
        <button type="submit" class="submit-btn" :disabled="loading">
          {{ loading ? '登录中...' : '登录' }}
        </button>
      </form>
      <div class="footer">
        还没有账号？<router-link to="/register">立即注册</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import api from '@/assets/js/api'

const router = useRouter()
const form = ref({ username: '', password: '' })
const loading = ref(false)

async function handleLogin() {
  if (!form.value.username || !form.value.password) {
    alert('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const res = await api.login(form.value)
    localStorage.setItem('token', res.data.data.token)
    localStorage.setItem('username', form.value.username)
    router.push('/')
  } catch (err) {
    alert(err.response?.data?.message || '登录失败，请检查用户名和密码')
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
  
  .login-box {
    background: white;
    padding: 40px;
    border-radius: 12px;
    box-shadow: 0 10px 40px rgba(0,0,0,0.3);
    width: 400px;
    
    .logo {
      text-align: center;
      font-size: 24px;
      font-weight: bold;
      color: #ff6b35;
      margin-bottom: 10px;
    }
    
    h2 {
      text-align: center;
      margin-bottom: 30px;
      color: #333;
    }
    
    .form-group {
      margin-bottom: 20px;
      
      label {
        display: block;
        margin-bottom: 8px;
        color: #666;
        font-size: 14px;
      }
      
      input {
        width: 100%;
        padding: 12px 15px;
        border: 1px solid #ddd;
        border-radius: 6px;
        font-size: 14px;
        outline: none;
        transition: border-color 0.3s;
        
        &:focus {
          border-color: #ff6b35;
        }
      }
    }
    
    .submit-btn {
      width: 100%;
      padding: 12px;
      background: #ff6b35;
      color: white;
      border: none;
      border-radius: 6px;
      font-size: 16px;
      cursor: pointer;
      transition: background 0.3s;
      
      &:hover:not(:disabled) {
        background: #ff5722;
      }
      
      &:disabled {
        opacity: 0.6;
        cursor: not-allowed;
      }
    }
    
    .footer {
      text-align: center;
      margin-top: 20px;
      color: #666;
      font-size: 14px;
      
      a {
        color: #ff6b35;
        font-weight: bold;
      }
    }
  }
}
</style>
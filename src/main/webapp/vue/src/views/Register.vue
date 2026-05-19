<template>
  <div class="register-page">
    <div class="register-box">
      <div class="logo">🎮 GameVault</div>
      <h2>注册账号</h2>
      <form @submit.prevent="handleRegister">
        <div class="form-group">
          <label>用户名</label>
          <input v-model="form.username" type="text" placeholder="请输入用户名" required />
        </div>
        <div class="form-group">
          <label>邮箱</label>
          <input v-model="form.email" type="email" placeholder="请输入邮箱" required />
        </div>
        <div class="form-group">
          <label>昵称（选填）</label>
          <input v-model="form.nickname" type="text" placeholder="请输入昵称" />
        </div>
        <div class="form-group">
          <label>密码</label>
          <input v-model="form.password" type="password" placeholder="请输入密码（至少6位）" required />
        </div>
        <div class="form-group">
          <label>确认密码</label>
          <input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" required />
        </div>
        <button type="submit" class="submit-btn" :disabled="loading">
          {{ loading ? '注册中...' : '注册' }}
        </button>
      </form>
      <div class="footer">
        已有账号？<router-link to="/login">立即登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import api from '@/assets/js/api'

const router = useRouter()
const form = ref({ username: '', email: '', nickname: '', password: '', confirmPassword: '' })
const loading = ref(false)

async function handleRegister() {
  if (!form.value.username || !form.value.email || !form.value.password) {
    alert('请填写必填项')
    return
  }
  if (form.value.password !== form.value.confirmPassword) {
    alert('两次输入的密码不一致')
    return
  }
  if (form.value.password.length < 6) {
    alert('密码至少6位')
    return
  }
  loading.value = true
  try {
    const { confirmPassword, ...registerData } = form.value
    const res = await api.register(registerData)
    localStorage.setItem('token', res.data.data.token)
    localStorage.setItem('username', form.value.username)
    router.push('/')
  } catch (err) {
    alert(err.response?.data?.message || '注册失败')
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
  
  .register-box {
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
      margin-bottom: 18px;
      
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
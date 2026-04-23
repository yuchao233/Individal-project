<template>
  <div class="login-page">
    <div class="login-bg">
      <div class="particles">
        <div class="particle" v-for="i in 20" :key="i" :style="getParticleStyle(i)"></div>
      </div>
      <div class="grid-lines"></div>
    </div>
    <div class="login-container">
      <div class="login-card">
        <div class="card-header">
          <div class="logo">
            <el-icon class="logo-icon"><Search /></el-icon>
          </div>
          <h1 class="title">欢迎回来</h1>
          <p class="subtitle">登录您的账户继续使用</p>
        </div>
        <el-form ref="formRef" :model="form" :rules="rules" class="login-form">
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="请输入用户名"
              size="large"
              :prefix-icon="User"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              :prefix-icon="Lock"
              show-password
              @keyup.enter="handleLogin"
            />
          </el-form-item>
          <el-form-item>
            <el-button
              type="primary"
              size="large"
              :loading="loading"
              class="login-btn"
              @click="handleLogin"
            >
              <span v-if="!loading">登 录</span>
              <span v-else>登录中...</span>
            </el-button>
          </el-form-item>
        </el-form>
        <div class="card-footer">
          <span class="text">还没有账户？</span>
          <router-link to="/register" class="link">立即注册</router-link>
        </div>
      </div>
      <div class="decoration">
        <div class="corner corner-tl"></div>
        <div class="corner corner-tr"></div>
        <div class="corner corner-bl"></div>
        <div class="corner corner-br"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { login } from '@/api/user'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const getParticleStyle = (index) => {
  const size = Math.random() * 4 + 2
  return {
    width: `${size}px`,
    height: `${size}px`,
    left: `${Math.random() * 100}%`,
    top: `${Math.random() * 100}%`,
    animationDelay: `${Math.random() * 5}s`,
    animationDuration: `${Math.random() * 10 + 10}s`
  }
}

const handleLogin = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const res = await login(form)
        userStore.setToken(res.data.token)
        userStore.setUser(res.data.user)
        ElMessage.success('登录成功')
        if (res.data.user.role === 1) {
          router.push('/admin')
        } else {
          router.push('/home')
        }
      } catch (error) {
        console.error(error)
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #0a1628 0%, #0d2137 50%, #0a1628 100%);
}

.login-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  
  .particles {
    position: absolute;
    width: 100%;
    height: 100%;
    
    .particle {
      position: absolute;
      background: $primary-color;
      border-radius: 50%;
      opacity: 0.3;
      animation: float-particle linear infinite;
      will-change: transform, opacity;
    }
  }
  
  .grid-lines {
    position: absolute;
    width: 100%;
    height: 100%;
    background-image: 
      linear-gradient(rgba(0, 212, 255, 0.03) 1px, transparent 1px),
      linear-gradient(90deg, rgba(0, 212, 255, 0.03) 1px, transparent 1px);
    background-size: 80px 80px;
  }
}

@keyframes float-particle {
  0% {
    transform: translate3d(0, 0, 0);
    opacity: 0;
  }
  10% {
    opacity: 0.3;
  }
  90% {
    opacity: 0.3;
  }
  100% {
    transform: translate3d(50px, -100vh, 0);
    opacity: 0;
  }
}

.login-container {
  position: relative;
  z-index: 10;
  width: 420px;
}

.login-card {
  background: linear-gradient(145deg, rgba(0, 40, 80, 0.7), rgba(0, 20, 40, 0.9));
  border: 1px solid rgba(0, 212, 255, 0.3);
  border-radius: 16px;
  padding: 48px 40px;
  position: relative;
  backdrop-filter: blur(10px);
  box-shadow: 0 0 30px rgba(0, 212, 255, 0.1);
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 3px;
    background: linear-gradient(90deg, transparent, $primary-color, transparent);
    border-radius: 16px 16px 0 0;
  }
  
  .card-header {
    text-align: center;
    margin-bottom: 36px;
    
    .logo {
      width: 80px;
      height: 80px;
      margin: 0 auto 20px;
      background: linear-gradient(135deg, rgba(0, 212, 255, 0.2), rgba(0, 150, 200, 0.1));
      border: 2px solid rgba(0, 212, 255, 0.4);
      border-radius: 20px;
      display: flex;
      align-items: center;
      justify-content: center;
      
      .logo-icon {
        font-size: 40px;
        color: $primary-color;
      }
    }
    
    .title {
      font-size: 28px;
      font-weight: 700;
      color: $text-primary;
      margin-bottom: 8px;
    }
    
    .subtitle {
      font-size: 14px;
      color: $text-muted;
    }
  }
  
  .login-form {
    .el-form-item {
      margin-bottom: 24px;
    }
    
    .login-btn {
      width: 100%;
      height: 48px;
      font-size: 16px;
      font-weight: 600;
      background: linear-gradient(135deg, $primary-color, #0099cc);
      border: none;
      border-radius: 8px;
      transition: all 0.3s ease;
      
      &:hover {
        background: linear-gradient(135deg, #40e0ff, $primary-color);
      }
    }
  }
  
  .card-footer {
    text-align: center;
    margin-top: 24px;
    padding-top: 24px;
    border-top: 1px solid rgba(0, 212, 255, 0.1);
    
    .text {
      color: $text-muted;
      font-size: 14px;
    }
    
    .link {
      color: $primary-color;
      font-size: 14px;
      text-decoration: none;
      margin-left: 4px;
      
      &:hover {
        text-decoration: underline;
      }
    }
  }
}

.decoration {
  .corner {
    position: absolute;
    width: 30px;
    height: 30px;
    
    &::before, &::after {
      content: '';
      position: absolute;
      background: $primary-color;
    }
    
    &::before {
      width: 100%;
      height: 2px;
    }
    
    &::after {
      width: 2px;
      height: 100%;
    }
  }
  
  .corner-tl {
    top: -10px;
    left: -10px;
    
    &::before { top: 0; left: 0; }
    &::after { top: 0; left: 0; }
  }
  
  .corner-tr {
    top: -10px;
    right: -10px;
    
    &::before { top: 0; right: 0; }
    &::after { top: 0; right: 0; }
  }
  
  .corner-bl {
    bottom: -10px;
    left: -10px;
    
    &::before { bottom: 0; left: 0; }
    &::after { bottom: 0; left: 0; }
  }
  
  .corner-br {
    bottom: -10px;
    right: -10px;
    
    &::before { bottom: 0; right: 0; }
    &::after { bottom: 0; right: 0; }
  }
}
</style>

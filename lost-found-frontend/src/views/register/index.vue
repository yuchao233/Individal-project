<template>
  <div class="register-page">
    <div class="register-bg">
      <div class="particles">
        <div class="particle" v-for="i in 20" :key="i" :style="getParticleStyle(i)"></div>
      </div>
      <div class="grid-lines"></div>
    </div>
    <div class="register-container">
      <div class="register-card">
        <div class="card-header">
          <div class="logo">
            <el-icon class="logo-icon"><Search /></el-icon>
          </div>
          <h1 class="title">创建账户</h1>
          <p class="subtitle">加入我们，找回您的失物</p>
        </div>
        <el-form ref="formRef" :model="form" :rules="rules" class="register-form">
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="请输入用户名"
              size="large"
              :prefix-icon="User"
            />
          </el-form-item>
          <el-form-item prop="nickname">
            <el-input
              v-model="form.nickname"
              placeholder="请输入昵称"
              size="large"
              :prefix-icon="UserFilled"
            />
          </el-form-item>
          <el-form-item prop="phone">
            <el-input
              v-model="form.phone"
              placeholder="请输入手机号"
              size="large"
              :prefix-icon="Phone"
            />
          </el-form-item>
          <el-form-item prop="email">
            <el-input
              v-model="form.email"
              placeholder="请输入邮箱"
              size="large"
              :prefix-icon="Message"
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
            />
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="请确认密码"
              size="large"
              :prefix-icon="Lock"
              show-password
              @keyup.enter="handleRegister"
            />
          </el-form-item>
          <el-form-item>
            <el-button
              type="primary"
              size="large"
              :loading="loading"
              class="register-btn"
              @click="handleRegister"
            >
              <span v-if="!loading">注 册</span>
              <span v-else>注册中...</span>
            </el-button>
          </el-form-item>
        </el-form>
        <div class="card-footer">
          <span class="text">已有账户？</span>
          <router-link to="/login" class="link">立即登录</router-link>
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
import { User, UserFilled, Phone, Message, Lock } from '@element-plus/icons-vue'
import { register } from '@/api/user'

const router = useRouter()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  nickname: '',
  phone: '',
  email: '',
  password: '',
  confirmPassword: ''
})

const validatePass = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== form.password) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在3到20个字符', trigger: 'blur' }
  ],
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在6到20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validatePass, trigger: 'blur' }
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

const handleRegister = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await register(form)
        ElMessage.success('注册成功，请登录')
        router.push('/login')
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

.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #0a1628 0%, #0d2137 50%, #0a1628 100%);
  padding: 40px 0;
}

.register-bg {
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

.register-container {
  position: relative;
  z-index: 10;
  width: 420px;
}

.register-card {
  background: linear-gradient(145deg, rgba(0, 40, 80, 0.7), rgba(0, 20, 40, 0.9));
  border: 1px solid rgba(0, 212, 255, 0.3);
  border-radius: 16px;
  padding: 40px;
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
    margin-bottom: 28px;
    
    .logo {
      width: 70px;
      height: 70px;
      margin: 0 auto 16px;
      background: linear-gradient(135deg, rgba(0, 212, 255, 0.2), rgba(0, 150, 200, 0.1));
      border: 2px solid rgba(0, 212, 255, 0.4);
      border-radius: 18px;
      display: flex;
      align-items: center;
      justify-content: center;
      
      .logo-icon {
        font-size: 36px;
        color: $primary-color;
      }
    }
    
    .title {
      font-size: 26px;
      font-weight: 700;
      color: $text-primary;
      margin-bottom: 6px;
    }
    
    .subtitle {
      font-size: 14px;
      color: $text-muted;
    }
  }
  
  .register-form {
    .el-form-item {
      margin-bottom: 18px;
    }
    
    .register-btn {
      width: 100%;
      height: 48px;
      font-size: 16px;
      font-weight: 600;
      background: linear-gradient(135deg, $primary-color, #0099cc);
      border: none;
      border-radius: 8px;
      margin-top: 8px;
      transition: all 0.3s ease;
      
      &:hover {
        background: linear-gradient(135deg, #40e0ff, $primary-color);
      }
    }
  }
  
  .card-footer {
    text-align: center;
    margin-top: 20px;
    padding-top: 20px;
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

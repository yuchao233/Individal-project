<template>
  <div class="main-layout">
    <header class="main-header">
      <div class="header-left">
        <div class="logo" @click="$router.push('/home')">
          <el-icon class="logo-icon"><Search /></el-icon>
          <span class="logo-text">工科院失物招领系统</span>
        </div>
      </div>
      <nav class="header-nav">
        <router-link to="/home" class="nav-item" :class="{ active: $route.path === '/home' }">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </router-link>
        <router-link to="/lost" class="nav-item" :class="{ active: $route.path.startsWith('/lost') }">
          <el-icon><Warning /></el-icon>
          <span>失物广场</span>
        </router-link>
        <router-link to="/found" class="nav-item" :class="{ active: $route.path.startsWith('/found') }">
          <el-icon><CircleCheck /></el-icon>
          <span>招领广场</span>
        </router-link>
        <router-link to="/notice" class="nav-item" :class="{ active: $route.path === '/notice' }">
          <el-icon><Bell /></el-icon>
          <span>公告中心</span>
        </router-link>
      </nav>
      <div class="header-right">
        <template v-if="userStore.token">
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="36" :src="getAvatarUrl(userStore.user?.avatar) || defaultAvatar">
                {{ userStore.user?.nickname?.charAt(0) || userStore.user?.username?.charAt(0) }}
              </el-avatar>
              <span class="username">{{ userStore.user?.nickname || userStore.user?.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="user">
                  <el-icon><User /></el-icon>
                  个人中心
                </el-dropdown-item>
                <el-dropdown-item command="admin" v-if="userStore.user?.role === 1">
                  <el-icon><Setting /></el-icon>
                  后台管理
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button type="primary" @click="$router.push('/login')" class="login-btn">登录</el-button>
          <el-button @click="$router.push('/register')" class="register-btn">注册</el-button>
        </template>
      </div>
    </header>
    <main class="main-content">
      <router-view />
    </main>
    <footer class="main-footer">
      <div class="footer-content">
        <p>&copy; 2024 工科院失物招领系统 All Rights Reserved</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { useUserStore } from '@/stores/user'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const router = useRouter()
const defaultAvatar = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAxMDAgMTAwIj48Y2lyY2xlIGN4PSI1MCIgY3k9IjUwIiByPSI1MCIgZmlsbD0iIzAwZDRmZiIvPjx0ZXh0IHg9IjUwIiB5PSI2NSIgZm9udC1zaXplPSI0MCIgZmlsbD0iI2ZmZiIgdGV4dC1hbmNob3I9Im1pZGRsZSI+VTwvdGV4dD48L3N2Zz4='

const getAvatarUrl = (avatar) => {
  if (!avatar) return defaultAvatar
  if (avatar.startsWith('http')) return avatar
  if (avatar.startsWith('/api')) return avatar
  return '/api' + avatar
}

const handleCommand = (command) => {
  if (command === 'user') {
    router.push('/user')
  } else if (command === 'admin') {
    router.push('/admin')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      ElMessage.success('已退出登录')
      router.push('/home')
    }).catch(() => {})
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.main-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: $bg-dark;
}

.main-header {
  height: 70px;
  background: linear-gradient(180deg, rgba(0, 40, 80, 0.95), rgba(0, 20, 40, 0.98));
  border-bottom: 1px solid rgba(0, 212, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 40px;
  position: sticky;
  top: 0;
  z-index: 100;
  backdrop-filter: blur(10px);
  
  &::after {
    content: '';
    position: absolute;
    bottom: 0;
    left: 0;
    right: 0;
    height: 1px;
    background: linear-gradient(90deg, transparent, $primary-color, transparent);
  }
}

.header-left {
  .logo {
    display: flex;
    align-items: center;
    gap: 12px;
    cursor: pointer;
    
    .logo-icon {
      font-size: 32px;
      color: $primary-color;
      filter: drop-shadow(0 0 10px rgba(0, 212, 255, 0.5));
    }
    
    .logo-text {
      font-size: 22px;
      font-weight: 700;
      background: linear-gradient(135deg, $primary-color, #40e0ff);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      letter-spacing: 2px;
    }
  }
}

.header-nav {
  display: flex;
  gap: 8px;
  
  .nav-item {
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 10px 20px;
    color: $text-secondary;
    text-decoration: none;
    border-radius: 8px;
    transition: all 0.3s ease;
    position: relative;
    
    .el-icon {
      font-size: 18px;
    }
    
    &:hover {
      color: $primary-color;
      background: rgba(0, 212, 255, 0.1);
    }
    
    &.active {
      color: $primary-color;
      background: rgba(0, 212, 255, 0.15);
      
      &::after {
        content: '';
        position: absolute;
        bottom: 0;
        left: 50%;
        transform: translateX(-50%);
        width: 30px;
        height: 2px;
        background: $primary-color;
        border-radius: 1px;
      }
    }
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
  
  .user-info {
    display: flex;
    align-items: center;
    gap: 10px;
    cursor: pointer;
    padding: 6px 12px;
    border-radius: 8px;
    transition: all 0.3s ease;
    
    &:hover {
      background: rgba(0, 212, 255, 0.1);
    }
    
    .username {
      color: $text-primary;
      font-size: 14px;
    }
    
    .el-icon {
      color: $text-muted;
      font-size: 14px;
    }
  }
  
  .login-btn {
    background: linear-gradient(135deg, $primary-color, #0099cc);
    border: none;
    
    &:hover {
      background: linear-gradient(135deg, #40e0ff, $primary-color);
    }
  }
  
  .register-btn {
    background: transparent;
    border: 1px solid rgba(0, 212, 255, 0.5);
    color: $primary-color;
    
    &:hover {
      background: rgba(0, 212, 255, 0.1);
      border-color: $primary-color;
    }
  }
}

.main-content {
  flex: 1;
  padding: 24px;
  background-image: 
    linear-gradient(rgba(0, 212, 255, 0.02) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 212, 255, 0.02) 1px, transparent 1px);
  background-size: 50px 50px;
}

.main-footer {
  height: 60px;
  background: rgba(0, 20, 40, 0.8);
  border-top: 1px solid rgba(0, 212, 255, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  
  .footer-content {
    p {
      color: $text-muted;
      font-size: 14px;
    }
  }
}
</style>

<template>
  <div class="admin-layout">
    <aside class="admin-sidebar">
      <div class="sidebar-header">
        <div class="logo">
          <el-icon class="logo-icon"><Setting /></el-icon>
          <span class="logo-text">管理后台</span>
        </div>
      </div>
      <el-menu
        :default-active="$route.path"
        class="sidebar-menu"
        router
      >
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据统计</span>
        </el-menu-item>
        <el-menu-item index="/admin/user">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/lost">
          <el-icon><Warning /></el-icon>
          <span>失物管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/found">
          <el-icon><CircleCheck /></el-icon>
          <span>招领管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/category">
          <el-icon><Grid /></el-icon>
          <span>分类管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/notice">
          <el-icon><Bell /></el-icon>
          <span>公告管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/report">
          <el-icon><Flag /></el-icon>
          <span>举报管理</span>
        </el-menu-item>
      </el-menu>
      <div class="sidebar-footer">
        <el-button @click="$router.push('/home')" text>
          <el-icon><Back /></el-icon>
          返回前台
        </el-button>
      </div>
    </aside>
    <div class="admin-main">
      <header class="admin-header">
        <div class="header-left">
          <h2 class="page-title">{{ $route.meta.title }}</h2>
        </div>
        <div class="header-right">
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="36" :src="getAvatarUrl(userStore.user?.avatar)">
                {{ userStore.user?.nickname?.charAt(0) || userStore.user?.username?.charAt(0) || 'A' }}
              </el-avatar>
              <span>{{ userStore.user?.nickname || userStore.user?.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  个人中心
                </el-dropdown-item>
                <el-dropdown-item command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>
      <main class="admin-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { useUserStore } from '@/stores/user'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const router = useRouter()
const defaultAvatar = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAxMDAgMTAwIj48Y2lyY2xlIGN4PSI1MCIgY3k9IjUwIiByPSI1MCIgZmlsbD0iIzAwZDRmZiIvPjx0ZXh0IHg9IjUwIiB5PSI2NSIgZm9udC1zaXplPSI0MCIgZmlsbD0iI2ZmZiIgdGV4dC1hbmNob3I9Im1pZGRsZSI+QTwvdGV4dD48L3N2Zz4='

const getAvatarUrl = (avatar) => {
  if (!avatar) return defaultAvatar
  if (avatar.startsWith('http')) return avatar
  if (avatar.startsWith('/api')) return avatar
  return '/api' + avatar
}

const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      ElMessage.success('已退出登录')
      router.push('/login')
    }).catch(() => {})
  } else if (command === 'profile') {
    router.push('/admin/profile')
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.admin-layout {
  display: flex;
  min-height: 100vh;
  background: $bg-dark;
}

.admin-sidebar {
  width: 220px;
  background: linear-gradient(180deg, rgba(0, 30, 60, 0.98), rgba(0, 15, 30, 0.98));
  border-right: 1px solid rgba(0, 212, 255, 0.2);
  display: flex;
  flex-direction: column;
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  z-index: 100;
  
  .sidebar-header {
    height: 70px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-bottom: 1px solid rgba(0, 212, 255, 0.2);
    
    .logo {
      display: flex;
      align-items: center;
      gap: 10px;
      
      .logo-icon {
        font-size: 28px;
        color: $primary-color;
      }
      
      .logo-text {
        font-size: 18px;
        font-weight: 600;
        color: $primary-color;
      }
    }
  }
  
  .sidebar-menu {
    flex: 1;
    border-right: none;
    background: transparent;
    padding: 12px;
    
    .el-menu-item {
      height: 50px;
      line-height: 50px;
      margin-bottom: 4px;
      border-radius: 8px;
      color: $text-secondary;
      
      .el-icon {
        font-size: 18px;
        margin-right: 10px;
      }
      
      &:hover {
        background: rgba(0, 212, 255, 0.1);
        color: $primary-color;
      }
      
      &.is-active {
        background: linear-gradient(135deg, rgba(0, 212, 255, 0.2), rgba(0, 150, 200, 0.1));
        color: $primary-color;
        border-right: none;
        
        &::before {
          content: '';
          position: absolute;
          left: 0;
          top: 50%;
          transform: translateY(-50%);
          width: 3px;
          height: 24px;
          background: $primary-color;
          border-radius: 0 3px 3px 0;
        }
      }
    }
  }
  
  .sidebar-footer {
    padding: 16px;
    border-top: 1px solid rgba(0, 212, 255, 0.2);
    
    .el-button {
      width: 100%;
      color: $text-muted;
      
      &:hover {
        color: $primary-color;
      }
    }
  }
}

.admin-main {
  flex: 1;
  margin-left: 220px;
  display: flex;
  flex-direction: column;
}

.admin-header {
  height: 70px;
  background: rgba(0, 30, 60, 0.8);
  border-bottom: 1px solid rgba(0, 212, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  position: sticky;
  top: 0;
  z-index: 50;
  
  .page-title {
    font-size: 20px;
    font-weight: 600;
    color: $text-primary;
  }
  
  .user-info {
    display: flex;
    align-items: center;
    gap: 10px;
    cursor: pointer;
    padding: 6px 12px;
    border-radius: 8px;
    
    &:hover {
      background: rgba(0, 212, 255, 0.1);
    }
    
    span {
      color: $text-primary;
    }
  }
}

.admin-content {
  flex: 1;
  padding: 24px;
  background-image: 
    linear-gradient(rgba(0, 212, 255, 0.02) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 212, 255, 0.02) 1px, transparent 1px);
  background-size: 50px 50px;
}
</style>

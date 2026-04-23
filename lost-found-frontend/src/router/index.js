import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/register/index.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/home/index.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'lost',
        name: 'Lost',
        component: () => import('@/views/lost/index.vue'),
        meta: { title: '失物广场' }
      },
      {
        path: 'lost/detail/:id',
        name: 'LostDetail',
        component: () => import('@/views/lost/detail.vue'),
        meta: { title: '失物详情' }
      },
      {
        path: 'found',
        name: 'Found',
        component: () => import('@/views/found/index.vue'),
        meta: { title: '招领广场' }
      },
      {
        path: 'found/detail/:id',
        name: 'FoundDetail',
        component: () => import('@/views/found/detail.vue'),
        meta: { title: '招领详情' }
      },
      {
        path: 'notice',
        name: 'Notice',
        component: () => import('@/views/notice/index.vue'),
        meta: { title: '公告中心' }
      },
      {
        path: 'user',
        name: 'UserCenter',
        component: () => import('@/views/user/index.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      }
    ]
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/admin/dashboard.vue'),
        meta: { title: '数据统计' }
      },
      {
        path: 'user',
        name: 'UserManage',
        component: () => import('@/views/admin/user.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'lost',
        name: 'LostManage',
        component: () => import('@/views/admin/lost.vue'),
        meta: { title: '失物管理' }
      },
      {
        path: 'found',
        name: 'FoundManage',
        component: () => import('@/views/admin/found.vue'),
        meta: { title: '招领管理' }
      },
      {
        path: 'category',
        name: 'CategoryManage',
        component: () => import('@/views/admin/category.vue'),
        meta: { title: '分类管理' }
      },
      {
        path: 'notice',
        name: 'NoticeManage',
        component: () => import('@/views/admin/notice.vue'),
        meta: { title: '公告管理' }
      },
      {
        path: 'report',
        name: 'ReportManage',
        component: () => import('@/views/admin/report.vue'),
        meta: { title: '举报管理' }
      },
      {
        path: 'profile',
        name: 'AdminProfile',
        component: () => import('@/views/admin/profile.vue'),
        meta: { title: '个人中心' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 工科院失物招领系统` : '工科院失物招领系统'
  
  const userStore = useUserStore()
  
  if (userStore.token && !userStore.initialized) {
    try {
      await userStore.getUserInfo()
    } catch (error) {
      userStore.logout()
      next('/login')
      return
    }
  }
  
  if (to.meta.requiresAuth && !userStore.token) {
    next('/login')
  } else if (to.meta.requiresAdmin && userStore.user?.role !== 1) {
    next('/home')
  } else {
    next()
  }
})

export default router

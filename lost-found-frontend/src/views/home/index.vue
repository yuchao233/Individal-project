<template>
  <div class="home-page">
    <div class="banner-section">
      <div class="banner-content">
        <h1 class="banner-title">工科院失物招领系统</h1>
        <p class="banner-subtitle">快速发布，轻松找回，让每一件失物都能回家</p>
        <div class="banner-actions">
          <el-button type="primary" size="large" @click="$router.push('/lost')">
            <el-icon><Warning /></el-icon>
            我丢东西了
          </el-button>
          <el-button size="large" class="secondary-btn" @click="$router.push('/found')">
            <el-icon><CircleCheck /></el-icon>
            我捡到东西了
          </el-button>
        </div>
      </div>
      <div class="banner-stats">
        <div class="stat-item">
          <div class="stat-value">{{ stats.userCount || 0 }}</div>
          <div class="stat-label">注册用户</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ stats.lostCount || 0 }}</div>
          <div class="stat-label">失物信息</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ stats.foundCount || 0 }}</div>
          <div class="stat-label">招领信息</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ stats.successCount || 0 }}</div>
          <div class="stat-label">成功找回</div>
        </div>
      </div>
    </div>
    
    <div class="notice-section" v-if="noticeList.length">
      <div class="section-header">
        <h2 class="section-title">
          <el-icon><Bell /></el-icon>
          系统公告
        </h2>
      </div>
      <div class="notice-list">
        <div class="notice-item" v-for="item in noticeList" :key="item.id" @click="showNotice(item)">
          <el-tag type="primary" size="small" v-if="item.isTop === 1">置顶</el-tag>
          <span class="notice-title">{{ item.title }}</span>
          <span class="notice-time">{{ formatDate(item.createTime) }}</span>
        </div>
      </div>
    </div>
    
    <div class="category-section">
      <div class="section-header">
        <h2 class="section-title">
          <el-icon><Grid /></el-icon>
          物品分类
        </h2>
      </div>
      <div class="category-list">
        <div
          class="category-item"
          v-for="item in categoryList"
          :key="item.id"
          @click="goToLost(item.id)"
        >
          <div class="category-icon">
            <el-icon :size="32">
              <component :is="getIcon(item.icon)" />
            </el-icon>
          </div>
          <div class="category-name">{{ item.name }}</div>
        </div>
      </div>
    </div>
    
    <div class="items-section">
      <div class="section-header">
        <h2 class="section-title">
          <el-icon><Warning /></el-icon>
          最新失物
        </h2>
        <el-button text type="primary" @click="$router.push('/lost')">
          查看更多 <el-icon><ArrowRight /></el-icon>
        </el-button>
      </div>
      <div class="items-grid">
        <div
          class="item-card"
          v-for="item in lostList"
          :key="item.id"
          @click="$router.push(`/lost/detail/${item.id}`)"
        >
          <div class="item-image" v-if="getFirstImage(item.images)">
            <el-image :src="getFirstImage(item.images)" fit="cover" />
          </div>
          <div class="item-image placeholder" v-else>
            <el-icon :size="48"><Picture /></el-icon>
          </div>
          <div class="item-content">
            <div class="item-title">{{ item.title }}</div>
            <div class="item-meta">
              <span class="item-location">
                <el-icon><Location /></el-icon>
                {{ item.lostLocation }}
              </span>
              <span class="item-time">{{ formatDate(item.createTime) }}</span>
            </div>
            <div class="item-footer">
              <el-tag :type="getStatusType(item.status)" size="small">
                {{ getStatusText(item.status) }}
              </el-tag>
              <span class="item-views">
                <el-icon><View /></el-icon>
                {{ item.viewCount }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <div class="items-section">
      <div class="section-header">
        <h2 class="section-title">
          <el-icon><CircleCheck /></el-icon>
          最新招领
        </h2>
        <el-button text type="primary" @click="$router.push('/found')">
          查看更多 <el-icon><ArrowRight /></el-icon>
        </el-button>
      </div>
      <div class="items-grid">
        <div
          class="item-card"
          v-for="item in foundList"
          :key="item.id"
          @click="$router.push(`/found/detail/${item.id}`)"
        >
          <div class="item-image" v-if="getFirstImage(item.images)">
            <el-image :src="getFirstImage(item.images)" fit="cover" />
          </div>
          <div class="item-image placeholder" v-else>
            <el-icon :size="48"><Picture /></el-icon>
          </div>
          <div class="item-content">
            <div class="item-title">{{ item.title }}</div>
            <div class="item-meta">
              <span class="item-location">
                <el-icon><Location /></el-icon>
                {{ item.foundLocation }}
              </span>
              <span class="item-time">{{ formatDate(item.createTime) }}</span>
            </div>
            <div class="item-footer">
              <el-tag :type="getStatusType(item.status)" size="small">
                {{ getStatusText(item.status) }}
              </el-tag>
              <span class="item-views">
                <el-icon><View /></el-icon>
                {{ item.viewCount }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <el-dialog v-model="noticeVisible" :title="currentNotice.title" width="600px">
      <div class="notice-content">{{ currentNotice.content }}</div>
      <div class="notice-time">发布时间：{{ formatDate(currentNotice.createTime) }}</div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getLostPage } from '@/api/lost'
import { getFoundPage } from '@/api/found'
import { getCategoryList } from '@/api/category'
import { getNoticeTop } from '@/api/notice'
import { getDashboardStats } from '@/api/stats'
import dayjs from 'dayjs'

const router = useRouter()

const stats = ref({})
const noticeList = ref([])
const categoryList = ref([])
const lostList = ref([])
const foundList = ref([])
const noticeVisible = ref(false)
const currentNotice = ref({})

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD') : '-'
}

const getFirstImage = (images) => {
  if (!images) return ''
  const path = images.split(',')[0]
  if (path.startsWith('http')) return path
  if (path.startsWith('/api')) return path
  return '/api' + path
}

const getStatusType = (status) => {
  const types = { 0: 'warning', 1: 'primary', 2: 'success' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 0: '待审核', 1: '寻找中', 2: '已找回' }
  return texts[status] || '未知'
}

const getIcon = (icon) => {
  const icons = {
    'id-card': 'Postcard',
    'phone': 'Iphone',
    'key': 'Key',
    'wallet': 'Wallet',
    'bag': 'Briefcase',
    'clothes': 'Shirt',
    'book': 'Notebook',
    'jewelry': 'Star',
    'pen': 'EditPen',
    'other': 'More'
  }
  return icons[icon] || 'Document'
}

const showNotice = (item) => {
  currentNotice.value = item
  noticeVisible.value = true
}

const goToLost = (categoryId) => {
  router.push({ path: '/lost', query: { categoryId } })
}

const loadStats = async () => {
  try {
    const res = await getDashboardStats()
    stats.value = {
      userCount: res.data.userStats?.total || 0,
      lostCount: res.data.lostStats?.total || 0,
      foundCount: res.data.foundStats?.total || 0,
      successCount: (res.data.lostStats?.found || 0) + (res.data.foundStats?.claimed || 0)
    }
  } catch (error) {
    console.error(error)
  }
}

const loadNotice = async () => {
  try {
    const res = await getNoticeTop()
    noticeList.value = res.data.slice(0, 3)
  } catch (error) {
    console.error(error)
  }
}

const loadCategory = async () => {
  try {
    const res = await getCategoryList()
    categoryList.value = res.data
  } catch (error) {
    console.error(error)
  }
}

const loadLost = async () => {
  try {
    const res = await getLostPage({ pageNum: 1, pageSize: 4, auditStatus: 1, status: 1 })
    lostList.value = res.data.records
  } catch (error) {
    console.error(error)
  }
}

const loadFound = async () => {
  try {
    const res = await getFoundPage({ pageNum: 1, pageSize: 4, auditStatus: 1, status: 1 })
    foundList.value = res.data.records
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  loadStats()
  loadNotice()
  loadCategory()
  loadLost()
  loadFound()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.home-page {
  .banner-section {
    background: linear-gradient(135deg, rgba(0, 60, 120, 0.6), rgba(0, 30, 60, 0.8));
    border: 1px solid rgba(0, 212, 255, 0.3);
    border-radius: 16px;
    padding: 60px 40px;
    margin-bottom: 24px;
    position: relative;
    overflow: hidden;
    
    &::before {
      content: '';
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      height: 3px;
      background: linear-gradient(90deg, transparent, $primary-color, transparent);
    }
    
    .banner-content {
      text-align: center;
      margin-bottom: 40px;
      
      .banner-title {
        font-size: 42px;
        font-weight: 700;
        background: linear-gradient(135deg, $primary-color, #40e0ff);
        -webkit-background-clip: text;
        -webkit-text-fill-color: transparent;
        margin-bottom: 16px;
      }
      
      .banner-subtitle {
        font-size: 18px;
        color: $text-secondary;
        margin-bottom: 32px;
      }
      
      .banner-actions {
        display: flex;
        justify-content: center;
        gap: 20px;
        
        .secondary-btn {
          background: transparent;
          border: 1px solid rgba(0, 212, 255, 0.5);
          color: $primary-color;
          
          &:hover {
            background: rgba(0, 212, 255, 0.1);
          }
        }
      }
    }
    
    .banner-stats {
      display: flex;
      justify-content: center;
      gap: 60px;
      
      .stat-item {
        text-align: center;
        
        .stat-value {
          font-size: 36px;
          font-weight: 700;
          color: $primary-color;
        }
        
        .stat-label {
          font-size: 14px;
          color: $text-muted;
          margin-top: 4px;
        }
      }
    }
  }
  
  .notice-section {
    background: linear-gradient(145deg, rgba(0, 40, 80, 0.4), rgba(0, 20, 40, 0.6));
    border: 1px solid rgba(0, 212, 255, 0.2);
    border-radius: 12px;
    padding: 20px;
    margin-bottom: 24px;
    
    .notice-list {
      .notice-item {
        display: flex;
        align-items: center;
        gap: 12px;
        padding: 12px 0;
        border-bottom: 1px solid rgba(0, 212, 255, 0.1);
        cursor: pointer;
        transition: all 0.3s;
        
        &:last-child {
          border-bottom: none;
        }
        
        &:hover {
          background: rgba(0, 212, 255, 0.05);
          padding-left: 8px;
        }
        
        .notice-title {
          flex: 1;
          color: $text-primary;
        }
        
        .notice-time {
          color: $text-muted;
          font-size: 13px;
        }
      }
    }
  }
  
  .category-section {
    margin-bottom: 24px;
    
    .category-list {
      display: grid;
      grid-template-columns: repeat(5, 1fr);
      gap: 16px;
      
      .category-item {
        background: linear-gradient(145deg, rgba(0, 40, 80, 0.4), rgba(0, 20, 40, 0.6));
        border: 1px solid rgba(0, 212, 255, 0.2);
        border-radius: 12px;
        padding: 24px;
        text-align: center;
        cursor: pointer;
        transition: all 0.3s;
        
        &:hover {
          transform: translateY(-5px);
          border-color: $primary-color;
          box-shadow: 0 10px 30px rgba(0, 212, 255, 0.2);
        }
        
        .category-icon {
          width: 60px;
          height: 60px;
          margin: 0 auto 12px;
          background: linear-gradient(135deg, rgba(0, 212, 255, 0.2), rgba(0, 150, 200, 0.1));
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          color: $primary-color;
        }
        
        .category-name {
          color: $text-primary;
          font-size: 14px;
        }
      }
    }
  }
  
  .items-section {
    margin-bottom: 24px;
    
    .section-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 16px;
      
      .section-title {
        font-size: 18px;
        font-weight: 600;
        color: $primary-color;
        display: flex;
        align-items: center;
        gap: 8px;
      }
    }
    
    .items-grid {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 20px;
      
      .item-card {
        background: linear-gradient(145deg, rgba(0, 40, 80, 0.4), rgba(0, 20, 40, 0.6));
        border: 1px solid rgba(0, 212, 255, 0.2);
        border-radius: 12px;
        overflow: hidden;
        cursor: pointer;
        transition: all 0.3s;
        
        &:hover {
          transform: translateY(-5px);
          border-color: $primary-color;
          box-shadow: 0 10px 30px rgba(0, 212, 255, 0.2);
        }
        
        .item-image {
          height: 160px;
          overflow: hidden;
          
          &.placeholder {
            background: rgba(0, 40, 80, 0.5);
            display: flex;
            align-items: center;
            justify-content: center;
            color: $text-muted;
          }
          
          :deep(.el-image) {
            width: 100%;
            height: 100%;
          }
        }
        
        .item-content {
          padding: 16px;
          
          .item-title {
            font-size: 15px;
            font-weight: 500;
            color: $text-primary;
            margin-bottom: 8px;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
          }
          
          .item-meta {
            display: flex;
            justify-content: space-between;
            font-size: 12px;
            color: $text-muted;
            margin-bottom: 12px;
            
            .item-location {
              display: flex;
              align-items: center;
              gap: 4px;
            }
          }
          
          .item-footer {
            display: flex;
            justify-content: space-between;
            align-items: center;
            
            .item-views {
              display: flex;
              align-items: center;
              gap: 4px;
              font-size: 12px;
              color: $text-muted;
            }
          }
        }
      }
    }
  }
  
  .notice-content {
    white-space: pre-wrap;
    line-height: 1.8;
    color: $text-primary;
  }
  
  .notice-time {
    margin-top: 16px;
    text-align: right;
    color: $text-muted;
    font-size: 13px;
  }
}

@media (max-width: 1200px) {
  .home-page {
    .category-list {
      grid-template-columns: repeat(4, 1fr);
    }
    
    .items-grid {
      grid-template-columns: repeat(3, 1fr);
    }
  }
}

@media (max-width: 900px) {
  .home-page {
    .category-list {
      grid-template-columns: repeat(3, 1fr);
    }
    
    .items-grid {
      grid-template-columns: repeat(2, 1fr);
    }
  }
}
</style>

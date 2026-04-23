<template>
  <div class="found-detail-page">
    <div class="detail-card" v-loading="loading">
      <div class="detail-header">
        <h1 class="detail-title">{{ detail.title }}</h1>
        <div class="detail-meta">
          <el-tag v-if="detail.isTop === 1" type="danger">置顶</el-tag>
          <el-tag :type="getStatusType(detail.status)">{{ getStatusText(detail.status) }}</el-tag>
          <span class="meta-item">
            <el-icon><View /></el-icon>
            {{ detail.viewCount }} 浏览
          </span>
          <span class="meta-item">
            <el-icon><Clock /></el-icon>
            {{ formatDate(detail.createTime) }}
          </span>
        </div>
      </div>
      
      <div class="detail-body">
        <div class="images-section" v-if="detail.images">
          <el-image
            v-for="(img, index) in detail.images.split(',')"
            :key="index"
            :src="getImageUrl(img)"
            :preview-src-list="detail.images.split(',').map(i => getImageUrl(i))"
            fit="cover"
            class="detail-image"
          />
        </div>
        
        <div class="info-section">
          <div class="info-item">
            <span class="label">物品名称：</span>
            <span class="value">{{ detail.itemName }}</span>
          </div>
          <div class="info-item">
            <span class="label">物品分类：</span>
            <span class="value">{{ detail.categoryName }}</span>
          </div>
          <div class="info-item">
            <span class="label">拾获时间：</span>
            <span class="value">{{ formatDate(detail.foundTime) }}</span>
          </div>
          <div class="info-item">
            <span class="label">拾获地点：</span>
            <span class="value">{{ detail.foundLocation }}</span>
          </div>
          <div class="info-item">
            <span class="label">物品描述：</span>
            <span class="value">{{ detail.description || '暂无描述' }}</span>
          </div>
          <div class="info-item">
            <span class="label">联系方式：</span>
            <span class="value">
              {{ detail.hideContact ? '联系方式已隐藏，请通过系统私信联系' : detail.contactInfo }}
            </span>
          </div>
        </div>
        
        <div class="publisher-section">
          <div class="publisher-info">
            <el-avatar :size="40" :src="getAvatarUrl(detail.userAvatar)">
              {{ detail.userName?.charAt(0) }}
            </el-avatar>
            <div class="publisher-detail">
              <div class="publisher-name">{{ detail.userName || '匿名用户' }}</div>
              <div class="publisher-time">发布于 {{ formatDate(detail.createTime) }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <div class="action-bar">
      <el-button @click="$router.back()">
        <el-icon><Back /></el-icon>
        返回列表
      </el-button>
      <el-button type="danger" @click="handleReport" v-if="userStore.token && detail.userId !== userStore.user?.id">
        <el-icon><Warning /></el-icon>
        举报
      </el-button>
    </div>
    
    <el-dialog v-model="reportVisible" title="举报信息" width="500px">
      <el-form :model="reportForm" :rules="reportRules" ref="reportFormRef" label-width="80px">
        <el-form-item label="举报原因" prop="reason">
          <el-input
            v-model="reportForm.reason"
            type="textarea"
            :rows="4"
            placeholder="请输入举报原因"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reportVisible = false">取消</el-button>
        <el-button type="primary" :loading="reportLoading" @click="submitReport">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getFoundDetail } from '@/api/found'
import { addReport } from '@/api/report'
import { useUserStore } from '@/stores/user'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const detail = ref({})
const reportVisible = ref(false)
const reportLoading = ref(false)
const reportFormRef = ref()

const reportForm = reactive({
  reason: ''
})

const reportRules = {
  reason: [{ required: true, message: '请输入举报原因', trigger: 'blur' }]
}

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm:ss') : '-'
}

const getStatusType = (status) => {
  const types = { 0: 'warning', 1: 'success', 2: 'info' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 0: '待审核', 1: '待认领', 2: '已认领' }
  return texts[status] || '未知'
}

const getAvatarUrl = (avatar) => {
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  if (avatar.startsWith('/api')) return avatar
  return '/api' + avatar
}

const getImageUrl = (path) => {
  if (!path) return ''
  if (path.startsWith('http')) return path
  if (path.startsWith('/api')) return path
  return '/api' + path
}

const loadDetail = async () => {
  loading.value = true
  try {
    const res = await getFoundDetail(route.params.id)
    detail.value = res.data
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleReport = () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  reportForm.reason = ''
  reportVisible.value = true
}

const submitReport = async () => {
  if (!reportFormRef.value) return
  await reportFormRef.value.validate(async (valid) => {
    if (valid) {
      reportLoading.value = true
      try {
        await addReport({
          itemType: 2,
          itemId: detail.value.id,
          reason: reportForm.reason
        })
        ElMessage.success('举报成功，我们会尽快处理')
        reportVisible.value = false
      } catch (error) {
        console.error(error)
      } finally {
        reportLoading.value = false
      }
    }
  })
}

onMounted(() => {
  loadDetail()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.found-detail-page {
  max-width: 900px;
  margin: 0 auto;
  
  .detail-card {
    background: linear-gradient(145deg, rgba(0, 40, 80, 0.4), rgba(0, 20, 40, 0.6));
    border: 1px solid rgba(0, 255, 136, 0.2);
    border-radius: 12px;
    overflow: hidden;
    
    .detail-header {
      padding: 24px;
      border-bottom: 1px solid rgba(0, 255, 136, 0.2);
      
      .detail-title {
        font-size: 24px;
        font-weight: 600;
        color: $text-primary;
        margin-bottom: 16px;
      }
      
      .detail-meta {
        display: flex;
        align-items: center;
        gap: 16px;
        flex-wrap: wrap;
        
        .meta-item {
          display: flex;
          align-items: center;
          gap: 4px;
          font-size: 14px;
          color: $text-muted;
        }
      }
    }
    
    .detail-body {
      padding: 24px;
      
      .images-section {
        display: flex;
        gap: 12px;
        margin-bottom: 24px;
        flex-wrap: wrap;
        
        .detail-image {
          width: 200px;
          height: 200px;
          border-radius: 8px;
          border: 1px solid rgba(0, 255, 136, 0.3);
        }
      }
      
      .info-section {
        margin-bottom: 24px;
        
        .info-item {
          display: flex;
          padding: 12px 0;
          border-bottom: 1px solid rgba(0, 255, 136, 0.1);
          
          &:last-child {
            border-bottom: none;
          }
          
          .label {
            width: 100px;
            color: $text-muted;
            flex-shrink: 0;
          }
          
          .value {
            flex: 1;
            color: $text-primary;
          }
        }
      }
      
      .publisher-section {
        padding: 16px;
        background: rgba(0, 255, 136, 0.05);
        border-radius: 8px;
        
        .publisher-info {
          display: flex;
          align-items: center;
          gap: 12px;
          
          .publisher-detail {
            .publisher-name {
              font-weight: 500;
              color: $text-primary;
            }
            
            .publisher-time {
              font-size: 13px;
              color: $text-muted;
              margin-top: 4px;
            }
          }
        }
      }
    }
  }
  
  .action-bar {
    margin-top: 24px;
    display: flex;
    justify-content: center;
  }
}
</style>

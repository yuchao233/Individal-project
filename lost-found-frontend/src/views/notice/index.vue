<template>
  <div class="notice-page">
    <div class="page-header">
      <h1 class="page-title">公告中心</h1>
    </div>
    
    <div class="notice-list">
      <div
        class="notice-item"
        v-for="item in tableData"
        :key="item.id"
        @click="showDetail(item)"
      >
        <div class="notice-header">
          <el-tag v-if="item.isTop === 1" type="danger" size="small">置顶</el-tag>
          <span class="notice-title">{{ item.title }}</span>
        </div>
        <div class="notice-content">{{ item.content }}</div>
        <div class="notice-footer">
          <span class="publisher">
            <el-icon><User /></el-icon>
            {{ item.publisherName || '管理员' }}
          </span>
          <span class="time">
            <el-icon><Clock /></el-icon>
            {{ formatDate(item.createTime) }}
          </span>
        </div>
      </div>
    </div>
    
    <div class="pagination">
      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    
    <el-dialog v-model="detailVisible" :title="currentNotice.title" width="650px">
      <div class="detail-content">{{ currentNotice.content }}</div>
      <div class="detail-meta">
        <span>发布人：{{ currentNotice.publisherName || '管理员' }}</span>
        <span>发布时间：{{ formatDate(currentNotice.createTime) }}</span>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getNoticePage } from '@/api/notice'
import dayjs from 'dayjs'

const loading = ref(false)
const tableData = ref([])
const detailVisible = ref(false)
const currentNotice = ref({})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm:ss') : '-'
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getNoticePage({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    })
    tableData.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleSizeChange = () => {
  pagination.pageNum = 1
  loadData()
}

const handleCurrentChange = () => {
  loadData()
}

const showDetail = (item) => {
  currentNotice.value = item
  detailVisible.value = true
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.notice-page {
  max-width: 900px;
  margin: 0 auto;
  
  .page-header {
    margin-bottom: 24px;
    
    .page-title {
      font-size: 28px;
      font-weight: 700;
      color: $primary-color;
    }
  }
  
  .notice-list {
    .notice-item {
      background: linear-gradient(145deg, rgba(0, 40, 80, 0.4), rgba(0, 20, 40, 0.6));
      border: 1px solid rgba(0, 212, 255, 0.2);
      border-radius: 12px;
      padding: 20px;
      margin-bottom: 16px;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        border-color: $primary-color;
        box-shadow: 0 5px 20px rgba(0, 212, 255, 0.15);
      }
      
      .notice-header {
        display: flex;
        align-items: center;
        gap: 10px;
        margin-bottom: 12px;
        
        .notice-title {
          font-size: 18px;
          font-weight: 600;
          color: $text-primary;
        }
      }
      
      .notice-content {
        color: $text-secondary;
        line-height: 1.6;
        margin-bottom: 16px;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }
      
      .notice-footer {
        display: flex;
        justify-content: space-between;
        font-size: 13px;
        color: $text-muted;
        
        .publisher, .time {
          display: flex;
          align-items: center;
          gap: 4px;
        }
      }
    }
  }
  
  .pagination {
    display: flex;
    justify-content: center;
    margin-top: 24px;
  }
  
  .detail-content {
    white-space: pre-wrap;
    line-height: 1.8;
    color: $text-primary;
    padding: 16px;
    background: rgba(0, 212, 255, 0.05);
    border-radius: 8px;
  }
  
  .detail-meta {
    margin-top: 16px;
    display: flex;
    justify-content: space-between;
    color: $text-muted;
    font-size: 13px;
  }
}
</style>

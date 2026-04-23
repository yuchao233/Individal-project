<template>
  <div class="found-manage">
    <div class="search-bar">
      <el-input
        v-model="searchForm.keyword"
        placeholder="搜索标题/物品名称"
        clearable
        style="width: 200px"
        @keyup.enter="handleSearch"
      />
      <el-select v-model="searchForm.categoryId" placeholder="分类" clearable style="width: 120px">
        <el-option
          v-for="item in categoryList"
          :key="item.id"
          :label="item.name"
          :value="item.id"
        />
      </el-select>
      <el-select v-model="searchForm.status" placeholder="状态" clearable style="width: 120px">
        <el-option label="待审核" :value="0" />
        <el-option label="已发布" :value="1" />
        <el-option label="已认领" :value="2" />
      </el-select>
      <el-select v-model="searchForm.auditStatus" placeholder="审核状态" clearable style="width: 120px">
        <el-option label="待审核" :value="0" />
        <el-option label="通过" :value="1" />
        <el-option label="驳回" :value="2" />
      </el-select>
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>
    
    <div class="table-container">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="title" label="标题" min-width="150" show-overflow-tooltip />
        <el-table-column prop="itemName" label="物品名称" width="100" />
        <el-table-column prop="categoryName" label="分类" width="80" />
        <el-table-column prop="foundLocation" label="拾获地点" width="120" show-overflow-tooltip />
        <el-table-column prop="userName" label="发布人" width="100" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="auditStatus" label="审核" width="80">
          <template #default="{ row }">
            <el-tag :type="getAuditStatusType(row.auditStatus)" size="small">
              {{ getAuditStatusText(row.auditStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isTop" label="置顶" width="70">
          <template #default="{ row }">
            <el-switch
              :model-value="row.isTop === 1"
              @change="(val) => handleTopChange(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="160">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">
              查看详情
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
    
    <el-dialog v-model="detailVisible" title="招领详情" width="700px">
      <div class="detail-content">
        <div class="detail-section">
          <h3 class="section-title">基本信息</h3>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="标题" :span="2">
              <span class="detail-value">{{ detail.title }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="物品名称">{{ detail.itemName }}</el-descriptions-item>
            <el-descriptions-item label="分类">{{ detail.categoryName }}</el-descriptions-item>
            <el-descriptions-item label="拾获时间">{{ formatDate(detail.foundTime) }}</el-descriptions-item>
            <el-descriptions-item label="拾获地点">{{ detail.foundLocation }}</el-descriptions-item>
            <el-descriptions-item label="发布人">{{ detail.userName }}</el-descriptions-item>
            <el-descriptions-item label="发布时间">{{ formatDate(detail.createTime) }}</el-descriptions-item>
          </el-descriptions>
        </div>
        
        <div class="detail-section">
          <h3 class="section-title">物品描述</h3>
          <div class="description-box">{{ detail.description || '暂无描述' }}</div>
        </div>
        
        <div class="detail-section" v-if="detail.images">
          <h3 class="section-title">物品图片</h3>
          <div class="images">
            <el-image
              v-for="(img, index) in detail.images.split(',')"
              :key="index"
              :src="getImageUrl(img)"
              :preview-src-list="detail.images.split(',').map(getImageUrl)"
              fit="cover"
              class="image-item"
            />
          </div>
        </div>
        
        <div class="detail-section">
          <h3 class="section-title">联系信息</h3>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="联系方式">
              {{ detail.hideContact === 1 ? '已隐藏' : detail.contactInfo }}
            </el-descriptions-item>
            <el-descriptions-item label="浏览量">{{ detail.viewCount }}</el-descriptions-item>
          </el-descriptions>
        </div>
        
        <div class="detail-section">
          <h3 class="section-title">状态信息</h3>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="当前状态">
              <el-tag :type="getStatusType(detail.status)">
                {{ getStatusText(detail.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="审核状态">
              <el-tag :type="getAuditStatusType(detail.auditStatus)">
                {{ getAuditStatusText(detail.auditStatus) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="是否置顶">
              {{ detail.isTop === 1 ? '是' : '否' }}
            </el-descriptions-item>
            <el-descriptions-item label="点赞/收藏">
              {{ detail.likeCount }} / {{ detail.collectCount }}
            </el-descriptions-item>
            <el-descriptions-item label="审核时间" :span="2">
              {{ formatDate(detail.auditTime) || '未审核' }}
            </el-descriptions-item>
            <el-descriptions-item label="审核原因" :span="2" v-if="detail.auditReason">
              {{ detail.auditReason }}
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </div>
      
      <template #footer>
        <div class="dialog-footer">
          <div class="audit-actions" v-if="detail.auditStatus === 0">
            <el-button type="success" @click="handleAuditFromDetail(1)">审核通过</el-button>
            <el-button type="warning" @click="showRejectDialog">审核驳回</el-button>
          </div>
          <div class="other-actions">
            <el-button @click="detailVisible = false">关闭</el-button>
          </div>
        </div>
      </template>
    </el-dialog>
    
    <el-dialog v-model="rejectVisible" title="驳回原因" width="400px">
      <el-input
        v-model="rejectReason"
        type="textarea"
        :rows="4"
        placeholder="请输入驳回原因"
      />
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAuditFromDetail(2)">确定驳回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getFoundPage, auditFound, deleteFound, updateFoundTop } from '@/api/found'
import { getCategoryList } from '@/api/category'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const categoryList = ref([])
const detailVisible = ref(false)
const rejectVisible = ref(false)
const rejectReason = ref('')
const detail = ref({})

const searchForm = reactive({
  keyword: '',
  categoryId: null,
  status: null,
  auditStatus: null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm:ss') : '-'
}

const getImageUrl = (path) => {
  if (!path) return ''
  if (path.startsWith('http')) return path
  if (path.startsWith('/api')) return path
  return '/api' + path
}

const getStatusType = (status) => {
  const types = { 0: 'info', 1: 'primary', 2: 'success' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 0: '待审核', 1: '已发布', 2: '已认领' }
  return texts[status] || '未知'
}

const getAuditStatusType = (status) => {
  const types = { 0: 'warning', 1: 'success', 2: 'danger' }
  return types[status] || 'info'
}

const getAuditStatusText = (status) => {
  const texts = { 0: '待审核', 1: '通过', 2: '驳回' }
  return texts[status] || '未知'
}

const loadCategory = async () => {
  try {
    const res = await getCategoryList()
    categoryList.value = res.data
  } catch (error) {
    console.error(error)
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getFoundPage({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...searchForm
    })
    tableData.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadData()
}

const handleReset = () => {
  Object.assign(searchForm, { keyword: '', categoryId: null, status: null, auditStatus: null })
  pagination.pageNum = 1
  loadData()
}

const handleSizeChange = () => {
  pagination.pageNum = 1
  loadData()
}

const handleCurrentChange = () => {
  loadData()
}

const handleView = (row) => {
  detail.value = row
  detailVisible.value = true
}

const showRejectDialog = () => {
  rejectReason.value = ''
  rejectVisible.value = true
}

const handleAuditFromDetail = async (auditStatus) => {
  if (auditStatus === 2 && !rejectReason.value.trim()) {
    ElMessage.warning('请输入驳回原因')
    return
  }
  
  const text = auditStatus === 1 ? '通过' : '驳回'
  
  try {
    await auditFound(detail.value.id, auditStatus, auditStatus === 2 ? rejectReason.value : null)
    ElMessage.success(`审核${text}成功`)
    detailVisible.value = false
    rejectVisible.value = false
    loadData()
  } catch (error) {
    console.error(error)
  }
}

const handleTopChange = async (row, val) => {
  try {
    await updateFoundTop(row.id, val ? 1 : 0)
    ElMessage.success(val ? '置顶成功' : '取消置顶成功')
    loadData()
  } catch (error) {
    console.error(error)
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该信息吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteFound(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

onMounted(() => {
  loadCategory()
  if (route.query.status !== undefined) {
    searchForm.status = Number(route.query.status)
  }
  if (route.query.auditStatus !== undefined) {
    searchForm.auditStatus = Number(route.query.auditStatus)
  }
  loadData()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.found-manage {
  .search-bar {
    display: flex;
    gap: 12px;
    margin-bottom: 20px;
    flex-wrap: wrap;
  }
  
  .table-container {
    background: linear-gradient(145deg, rgba(0, 40, 80, 0.4), rgba(0, 20, 40, 0.6));
    border: 1px solid rgba(0, 212, 255, 0.2);
    border-radius: 12px;
    padding: 20px;
    
    .pagination {
      margin-top: 20px;
      display: flex;
      justify-content: flex-end;
    }
  }
  
  .detail-content {
    .detail-section {
      margin-bottom: 24px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .section-title {
        font-size: 16px;
        font-weight: 600;
        color: $success-color;
        margin-bottom: 12px;
        padding-left: 12px;
        border-left: 3px solid $success-color;
      }
      
      .description-box {
        background: rgba(0, 40, 80, 0.3);
        border: 1px solid rgba(0, 255, 136, 0.2);
        border-radius: 8px;
        padding: 16px;
        color: $text-secondary;
        line-height: 1.6;
        min-height: 80px;
      }
    }
    
    .images {
      display: flex;
      gap: 12px;
      flex-wrap: wrap;
      
      .image-item {
        width: 120px;
        height: 120px;
        border-radius: 8px;
        border: 1px solid rgba(0, 255, 136, 0.3);
        cursor: pointer;
      }
    }
    
    .detail-value {
      font-weight: 500;
      color: $text-primary;
    }
  }
  
  .dialog-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .audit-actions {
      display: flex;
      gap: 12px;
    }
  }
}
</style>

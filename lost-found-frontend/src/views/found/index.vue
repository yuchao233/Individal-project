<template>
  <div class="found-page">
    <div class="page-header">
      <h1 class="page-title">招领广场</h1>
      <p class="page-subtitle">发布您拾到的物品信息，帮助失主找回物品</p>
    </div>
    
    <div class="search-section">
      <el-input
        v-model="searchForm.keyword"
        placeholder="搜索关键词"
        clearable
        style="width: 200px"
        @keyup.enter="handleSearch"
      />
      <el-select v-model="searchForm.categoryId" placeholder="物品分类" clearable style="width: 140px">
        <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-select v-model="searchForm.status" placeholder="状态" clearable style="width: 120px">
        <el-option label="待认领" :value="1" />
        <el-option label="已认领" :value="2" />
      </el-select>
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <el-button @click="handleReset">重置</el-button>
      <el-button type="primary" @click="handlePublish" v-if="userStore.token">
        <el-icon><Plus /></el-icon>
        发布招领
      </el-button>
    </div>
    
    <div class="items-grid">
      <div
        class="item-card"
        v-for="item in tableData"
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
          <div class="item-header">
            <el-tag v-if="item.isTop === 1" type="danger" size="small">置顶</el-tag>
            <span class="item-title">{{ item.title }}</span>
          </div>
          <div class="item-info">
            <div class="info-row">
              <el-icon><Box /></el-icon>
              <span>{{ item.itemName }}</span>
            </div>
            <div class="info-row">
              <el-icon><Location /></el-icon>
              <span>{{ item.foundLocation }}</span>
            </div>
            <div class="info-row">
              <el-icon><Clock /></el-icon>
              <span>{{ formatDate(item.foundTime) }}</span>
            </div>
          </div>
          <div class="item-footer">
            <div class="user-info">
              <el-avatar :size="24" :src="getAvatarUrl(item.userAvatar)">
                {{ item.userName?.charAt(0) }}
              </el-avatar>
              <span>{{ item.userName }}</span>
            </div>
            <el-tag :type="getStatusType(item.status)" size="small">
              {{ getStatusText(item.status) }}
            </el-tag>
          </div>
        </div>
      </div>
    </div>
    
    <div class="pagination">
      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[12, 24, 48]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    
    <el-dialog v-model="publishVisible" title="发布招领信息" width="650px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="物品名称" prop="itemName">
          <el-input v-model="form.itemName" placeholder="请输入物品名称" />
        </el-form-item>
        <el-form-item label="物品分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="拾获时间" prop="foundTime">
          <el-date-picker
            v-model="form.foundTime"
            type="datetime"
            placeholder="选择拾获时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="拾获地点" prop="foundLocation">
          <el-input v-model="form.foundLocation" placeholder="请输入拾获地点" />
        </el-form-item>
        <el-form-item label="物品描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请描述物品特征" />
        </el-form-item>
        <el-form-item label="物品图片">
          <el-upload
            action="/api/file/upload"
            :headers="{ Authorization: `Bearer ${userStore.token}` }"
            list-type="picture-card"
            :file-list="fileList"
            :on-success="handleUploadSuccess"
            :on-remove="handleRemove"
            :limit="3"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="联系方式" prop="contactInfo">
          <el-input v-model="form.contactInfo" placeholder="请输入联系方式" />
        </el-form-item>
        <el-form-item label="隐藏联系方式">
          <el-switch v-model="form.hideContact" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="publishVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getFoundPage, addFound } from '@/api/found'
import { getCategoryList } from '@/api/category'
import { useUserStore } from '@/stores/user'
import dayjs from 'dayjs'

const userStore = useUserStore()
const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const categoryList = ref([])
const publishVisible = ref(false)
const formRef = ref()
const fileList = ref([])

const searchForm = reactive({
  keyword: '',
  categoryId: null,
  status: null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 12,
  total: 0
})

const form = reactive({
  title: '',
  itemName: '',
  categoryId: null,
  foundTime: '',
  foundLocation: '',
  description: '',
  images: '',
  contactInfo: '',
  hideContact: 0
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  itemName: [{ required: true, message: '请输入物品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  foundTime: [{ required: true, message: '请选择拾获时间', trigger: 'change' }],
  foundLocation: [{ required: true, message: '请输入拾获地点', trigger: 'blur' }],
  contactInfo: [{ required: true, message: '请输入联系方式', trigger: 'blur' }]
}

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-'
}

const getFirstImage = (images) => {
  if (!images) return ''
  const path = images.split(',')[0]
  if (path.startsWith('http')) return path
  if (path.startsWith('/api')) return path
  return '/api' + path
}

const getAvatarUrl = (avatar) => {
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  if (avatar.startsWith('/api')) return avatar
  return '/api' + avatar
}

const getStatusType = (status) => {
  const types = { 0: 'warning', 1: 'success', 2: 'info' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 0: '待审核', 1: '待认领', 2: '已认领' }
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
      auditStatus: 1,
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
  Object.assign(searchForm, { keyword: '', categoryId: null, status: null })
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

const handlePublish = () => {
  Object.assign(form, {
    title: '',
    itemName: '',
    categoryId: null,
    foundTime: '',
    foundLocation: '',
    description: '',
    images: '',
    contactInfo: '',
    hideContact: 0
  })
  fileList.value = []
  publishVisible.value = true
}

const handleUploadSuccess = (response, file, fileList_) => {
  if (response.code === 200) {
    const images = fileList_.map(f => f.response?.data?.url || f.url).filter(Boolean)
    form.images = images.join(',')
  }
}

const handleRemove = (file, fileList_) => {
  const images = fileList_.map(f => f.response?.data?.url || f.url).filter(Boolean)
  form.images = images.join(',')
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        await addFound(form)
        ElMessage.success('发布成功，等待审核')
        publishVisible.value = false
        loadData()
      } catch (error) {
        console.error(error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

onMounted(() => {
  loadCategory()
  loadData()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.found-page {
  .page-header {
    text-align: center;
    margin-bottom: 24px;
    
    .page-title {
      font-size: 28px;
      font-weight: 700;
      color: $success-color;
      margin-bottom: 8px;
    }
    
    .page-subtitle {
      color: $text-muted;
    }
  }
  
  .search-section {
    display: flex;
    gap: 12px;
    margin-bottom: 24px;
    flex-wrap: wrap;
    align-items: center;
  }
  
  .items-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
    margin-bottom: 24px;
    
    .item-card {
      background: linear-gradient(145deg, rgba(0, 40, 80, 0.4), rgba(0, 20, 40, 0.6));
      border: 1px solid rgba(0, 255, 136, 0.2);
      border-radius: 12px;
      overflow: hidden;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        transform: translateY(-5px);
        border-color: $success-color;
        box-shadow: 0 10px 30px rgba(0, 255, 136, 0.2);
      }
      
      .item-image {
        height: 180px;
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
        
        .item-header {
          display: flex;
          align-items: center;
          gap: 8px;
          margin-bottom: 12px;
          
          .item-title {
            font-size: 15px;
            font-weight: 500;
            color: $text-primary;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
            flex: 1;
          }
        }
        
        .item-info {
          margin-bottom: 12px;
          
          .info-row {
            display: flex;
            align-items: center;
            gap: 6px;
            font-size: 13px;
            color: $text-muted;
            margin-bottom: 6px;
            
            .el-icon {
              color: $success-color;
            }
          }
        }
        
        .item-footer {
          display: flex;
          justify-content: space-between;
          align-items: center;
          
          .user-info {
            display: flex;
            align-items: center;
            gap: 8px;
            font-size: 13px;
            color: $text-secondary;
          }
        }
      }
    }
  }
  
  .pagination {
    display: flex;
    justify-content: center;
  }
}

@media (max-width: 1200px) {
  .found-page .items-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 900px) {
  .found-page .items-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>

<template>
  <div class="report-manage">
    <div class="search-bar">
      <el-select v-model="searchForm.status" placeholder="处理状态" clearable style="width: 120px">
        <el-option label="待处理" :value="0" />
        <el-option label="已处理" :value="1" />
      </el-select>
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>
    
    <div class="table-container">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="userName" label="举报人" width="100" />
        <el-table-column prop="itemTitle" label="被举报信息" min-width="150" show-overflow-tooltip />
        <el-table-column prop="itemType" label="类型" width="80">
          <template #default="{ row }">
            <el-tag :type="row.itemType === 1 ? 'warning' : 'success'" size="small">
              {{ row.itemType === 1 ? '失物' : '招领' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="举报原因" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'warning'" size="small">
              {{ row.status === 1 ? '已处理' : '待处理' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="handleResult" label="处理结果" min-width="150" show-overflow-tooltip />
        <el-table-column prop="createTime" label="举报时间" width="160">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 0"
              type="primary"
              size="small"
              @click="handleProcess(row)"
            >
              处理
            </el-button>
            <template v-else>
              <el-button
                type="danger"
                size="small"
                @click="handleDeleteItem(row)"
              >
                删除信息
              </el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>
      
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
    </div>
    
    <el-dialog v-model="processVisible" title="处理举报" width="500px">
      <el-form ref="processFormRef" :model="processForm" :rules="processRules" label-width="80px">
        <el-form-item label="处理结果" prop="handleResult">
          <el-input
            v-model="processForm.handleResult"
            type="textarea"
            :rows="4"
            placeholder="请输入处理结果"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="processVisible = false">取消</el-button>
        <el-button type="primary" :loading="processLoading" @click="handleSubmitProcess">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getReportPage, handleReport, deleteReportedItem } from '@/api/report'
import dayjs from 'dayjs'

const loading = ref(false)
const processLoading = ref(false)
const tableData = ref([])
const processVisible = ref(false)
const processFormRef = ref()

const searchForm = reactive({
  status: null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const processForm = reactive({
  id: null,
  handleResult: ''
})

const processRules = {
  handleResult: [{ required: true, message: '请输入处理结果', trigger: 'blur' }]
}

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm:ss') : '-'
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getReportPage({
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
  searchForm.status = null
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

const handleProcess = (row) => {
  processForm.id = row.id
  processForm.handleResult = ''
  processVisible.value = true
}

const handleSubmitProcess = async () => {
  if (!processFormRef.value) return
  await processFormRef.value.validate(async (valid) => {
    if (valid) {
      processLoading.value = true
      try {
        await handleReport(processForm.id, 1, processForm.handleResult)
        ElMessage.success('处理成功')
        processVisible.value = false
        loadData()
      } catch (error) {
        console.error(error)
      } finally {
        processLoading.value = false
      }
    }
  })
}

const handleDeleteItem = (row) => {
  ElMessageBox.confirm(
    `确定要删除被举报的信息"${row.itemTitle}"吗？`,
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteReportedItem(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.report-manage {
  .search-bar {
    display: flex;
    gap: 12px;
    margin-bottom: 20px;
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
  
  .text-muted {
    color: $text-muted;
    font-size: 12px;
  }
}
</style>

<template>
  <div class="user-page">
    <div class="user-card">
      <div class="user-header">
        <div class="avatar-section">
          <el-upload
            action="/api/file/upload"
            :headers="{ Authorization: `Bearer ${userStore.token}` }"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
          >
            <el-avatar :size="100" :src="getAvatarUrl(userInfo.avatar) || defaultAvatar">
              {{ userInfo.nickname?.charAt(0) || userInfo.username?.charAt(0) || 'U' }}
            </el-avatar>
            <div class="avatar-upload">更换头像</div>
          </el-upload>
        </div>
        <div class="user-info">
          <h2 class="nickname">{{ userInfo.nickname || userInfo.username }}</h2>
          <p class="username">@{{ userInfo.username }}</p>
          <p class="email">{{ userInfo.email }}</p>
        </div>
      </div>
    </div>
    
    <div class="content-section">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="个人信息" name="info">
          <el-form ref="formRef" :model="form" :rules="rules" label-width="80px" style="max-width: 500px">
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="form.nickname" placeholder="请输入昵称" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="submitLoading" @click="handleUpdateInfo">
                保存修改
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        
        <el-tab-pane label="我的发布" name="publish">
          <el-tabs v-model="publishTab" type="card">
            <el-tab-pane label="失物" name="lost">
              <div class="items-list">
                <div class="item-row" v-for="item in lostList" :key="item.id">
                  <div class="item-info">
                    <span class="item-title">{{ item.title }}</span>
                    <span class="item-time">{{ formatDate(item.createTime) }}</span>
                  </div>
                  <div class="item-status">
                    <el-tag :type="getAuditStatusType(item.auditStatus)" size="small">
                      {{ getAuditStatusText(item.auditStatus) }}
                    </el-tag>
                    <el-tag :type="getStatusType(item.status)" size="small">
                      {{ getStatusText(item.status) }}
                    </el-tag>
                  </div>
                  <div class="item-actions">
                    <el-button
                      v-if="item.status === 1"
                      type="success"
                      size="small"
                      @click="handleMarkFound(item)"
                    >
                      标记找回
                    </el-button>
                    <el-button type="primary" size="small" @click="$router.push(`/lost/detail/${item.id}`)">
                      查看
                    </el-button>
                    <el-button type="danger" size="small" @click="handleDeleteLost(item)">
                      删除
                    </el-button>
                  </div>
                </div>
              </div>
            </el-tab-pane>
            <el-tab-pane label="招领" name="found">
              <div class="items-list">
                <div class="item-row" v-for="item in foundList" :key="item.id">
                  <div class="item-info">
                    <span class="item-title">{{ item.title }}</span>
                    <span class="item-time">{{ formatDate(item.createTime) }}</span>
                  </div>
                  <div class="item-status">
                    <el-tag :type="getAuditStatusType(item.auditStatus)" size="small">
                      {{ getAuditStatusText(item.auditStatus) }}
                    </el-tag>
                    <el-tag :type="getStatusType(item.status)" size="small">
                      {{ getStatusText(item.status) }}
                    </el-tag>
                  </div>
                  <div class="item-actions">
                    <el-button
                      v-if="item.status === 1"
                      type="success"
                      size="small"
                      @click="handleMarkClaimed(item)"
                    >
                      标记认领
                    </el-button>
                    <el-button type="primary" size="small" @click="$router.push(`/found/detail/${item.id}`)">
                      查看
                    </el-button>
                    <el-button type="danger" size="small" @click="handleDeleteFound(item)">
                      删除
                    </el-button>
                  </div>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </el-tab-pane>
        
        <el-tab-pane label="消息中心" name="message">
          <div class="message-toolbar">
            <el-select v-model="messageFilter.isRead" placeholder="消息状态" clearable style="width: 120px" @change="loadMessageList">
              <el-option label="全部" :value="null" />
              <el-option label="未读" :value="0" />
              <el-option label="已读" :value="1" />
            </el-select>
            <el-button type="primary" size="small" @click="handleMarkAllRead" :disabled="unreadCount === 0">
              全部已读
            </el-button>
            <span class="unread-count" v-if="unreadCount > 0">
              {{ unreadCount }} 条未读消息
            </span>
          </div>
          <div class="message-list">
            <div class="message-item" v-for="item in messageList" :key="item.id" :class="{ unread: item.isRead === 0 }">
              <div class="message-header">
                <span class="message-title">{{ item.title }}</span>
                <div class="message-tags">
                  <el-tag v-if="item.isRead === 0" type="danger" size="small">未读</el-tag>
                  <el-tag v-else type="success" size="small">已读</el-tag>
                </div>
              </div>
              <div class="message-content">{{ item.content }}</div>
              <div class="message-footer">
                <span class="message-time">{{ formatDate(item.createTime) }}</span>
                <div class="message-actions">
                  <el-button v-if="item.isRead === 0" type="primary" size="small" text @click="handleMarkRead(item)">
                    标记已读
                  </el-button>
                  <el-button type="danger" size="small" text @click="handleDeleteMessage(item)">
                    删除
                  </el-button>
                </div>
              </div>
            </div>
            <el-empty v-if="messageList.length === 0" description="暂无消息" />
          </div>
          <div class="pagination" v-if="messagePagination.total > 0">
            <el-pagination
              v-model:current-page="messagePagination.pageNum"
              v-model:page-size="messagePagination.pageSize"
              :page-sizes="[10, 20, 50]"
              :total="messagePagination.total"
              layout="total, sizes, prev, pager, next"
              @size-change="loadMessageList"
              @current-change="loadMessageList"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserInfo, updateUserInfo } from '@/api/user'
import { getLostPage, deleteLost, markLostFound } from '@/api/lost'
import { getFoundPage, deleteFound, markFoundClaimed } from '@/api/found'
import { getMessagePage, getUnreadCount, markAsRead, markAllAsRead, deleteMessage } from '@/api/message'
import { useUserStore } from '@/stores/user'
import dayjs from 'dayjs'

const userStore = useUserStore()
const activeTab = ref('info')
const publishTab = ref('lost')
const submitLoading = ref(false)
const userInfo = ref({})
const lostList = ref([])
const foundList = ref([])
const messageList = ref([])
const unreadCount = ref(0)
const formRef = ref()

const messageFilter = reactive({
  isRead: null
})

const messagePagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const form = reactive({
  nickname: '',
  phone: '',
  email: ''
})

const rules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }],
  email: [{ type: 'email', message: '请输入正确的邮箱', trigger: 'blur' }]
}

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-'
}

const getAvatarUrl = (avatar) => {
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  if (avatar.startsWith('/api')) return avatar
  return '/api' + avatar
}

const defaultAvatar = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAxMDAgMTAwIj48Y2lyY2xlIGN4PSI1MCIgY3k9IjUwIiByPSI1MCIgZmlsbD0iIzAwZDRmZiIvPjx0ZXh0IHg9IjUwIiB5PSI2NSIgZm9udC1zaXplPSI0MCIgZmlsbD0iI2ZmZiIgdGV4dC1hbmNob3I9Im1pZGRsZSI+VTwvdGV4dD48L3N2Zz4='

const getAuditStatusType = (status) => {
  const types = { 0: 'warning', 1: 'success', 2: 'danger' }
  return types[status] || 'info'
}

const getAuditStatusText = (status) => {
  const texts = { 0: '待审核', 1: '通过', 2: '驳回' }
  return texts[status] || '未知'
}

const getStatusType = (status) => {
  const types = { 0: 'info', 1: 'primary', 2: 'success' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 0: '待审核', 1: '进行中', 2: '已完成' }
  return texts[status] || '未知'
}

const loadUserInfo = async () => {
  try {
    const res = await getUserInfo()
    userInfo.value = res.data
    Object.assign(form, {
      nickname: res.data.nickname,
      phone: res.data.phone,
      email: res.data.email
    })
  } catch (error) {
    console.error(error)
  }
}

const loadLostList = async () => {
  try {
    const res = await getLostPage({ pageNum: 1, pageSize: 20, userId: userStore.user.id })
    lostList.value = res.data.records
  } catch (error) {
    console.error(error)
  }
}

const loadFoundList = async () => {
  try {
    const res = await getFoundPage({ pageNum: 1, pageSize: 20, userId: userStore.user.id })
    foundList.value = res.data.records
  } catch (error) {
    console.error(error)
  }
}

const loadMessageList = async () => {
  try {
    const res = await getMessagePage({
      pageNum: messagePagination.pageNum,
      pageSize: messagePagination.pageSize,
      isRead: messageFilter.isRead
    })
    messageList.value = res.data.records
    messagePagination.total = res.data.total
  } catch (error) {
    console.error(error)
  }
}

const loadUnreadCount = async () => {
  try {
    const res = await getUnreadCount()
    unreadCount.value = res.data
  } catch (error) {
    console.error(error)
  }
}

const handleMarkRead = async (item) => {
  try {
    await markAsRead(item.id)
    item.isRead = 1
    unreadCount.value = Math.max(0, unreadCount.value - 1)
    ElMessage.success('已标记为已读')
  } catch (error) {
    console.error(error)
  }
}

const handleMarkAllRead = async () => {
  try {
    await markAllAsRead()
    messageList.value.forEach(item => item.isRead = 1)
    unreadCount.value = 0
    ElMessage.success('已全部标记为已读')
  } catch (error) {
    console.error(error)
  }
}

const handleDeleteMessage = (item) => {
  ElMessageBox.confirm('确定要删除该消息吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteMessage(item.id)
      ElMessage.success('删除成功')
      loadMessageList()
      loadUnreadCount()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

const handleAvatarSuccess = async (response) => {
  if (response.code === 200) {
    try {
      await updateUserInfo({ avatar: response.data.url })
      userInfo.value.avatar = response.data.url
      await userStore.getUserInfo()
      ElMessage.success('头像更新成功')
    } catch (error) {
      console.error(error)
      ElMessage.error('头像保存失败')
    }
  }
}

const handleUpdateInfo = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        await updateUserInfo(form)
        await userStore.getUserInfo()
        ElMessage.success('保存成功')
        loadUserInfo()
      } catch (error) {
        console.error(error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleMarkFound = (item) => {
  ElMessageBox.confirm('确定要标记为已找回吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await markLostFound(item.id)
      ElMessage.success('已标记为找回')
      loadLostList()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

const handleMarkClaimed = (item) => {
  ElMessageBox.confirm('确定要标记为已认领吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await markFoundClaimed(item.id)
      ElMessage.success('已标记为认领')
      loadFoundList()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

const handleDeleteLost = (item) => {
  ElMessageBox.confirm('确定要删除该信息吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteLost(item.id)
      ElMessage.success('删除成功')
      loadLostList()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

const handleDeleteFound = (item) => {
  ElMessageBox.confirm('确定要删除该信息吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteFound(item.id)
      ElMessage.success('删除成功')
      loadFoundList()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

onMounted(() => {
  loadUserInfo()
  loadLostList()
  loadFoundList()
  loadMessageList()
  loadUnreadCount()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.user-page {
  max-width: 1000px;
  margin: 0 auto;
  
  .user-card {
    background: linear-gradient(145deg, rgba(0, 40, 80, 0.4), rgba(0, 20, 40, 0.6));
    border: 1px solid rgba(0, 212, 255, 0.2);
    border-radius: 12px;
    padding: 24px;
    margin-bottom: 24px;
    
    .user-header {
      display: flex;
      align-items: center;
      gap: 24px;
      
      .avatar-section {
        position: relative;
        
        .avatar-upload {
          position: absolute;
          bottom: 0;
          left: 0;
          right: 0;
          text-align: center;
          background: rgba(0, 0, 0, 0.6);
          color: #fff;
          font-size: 12px;
          padding: 4px 0;
          border-radius: 0 0 50px 50px;
          opacity: 0;
          transition: opacity 0.3s;
        }
        
        &:hover .avatar-upload {
          opacity: 1;
        }
      }
      
      .user-info {
        .nickname {
          font-size: 24px;
          font-weight: 600;
          color: $text-primary;
          margin-bottom: 8px;
        }
        
        .username, .email {
          font-size: 14px;
          color: $text-muted;
          margin-bottom: 4px;
        }
      }
    }
  }
  
  .content-section {
    background: linear-gradient(145deg, rgba(0, 40, 80, 0.4), rgba(0, 20, 40, 0.6));
    border: 1px solid rgba(0, 212, 255, 0.2);
    border-radius: 12px;
    padding: 24px;
    
    .items-list {
      .item-row {
        display: flex;
        align-items: center;
        padding: 16px;
        border-bottom: 1px solid rgba(0, 212, 255, 0.1);
        
        &:last-child {
          border-bottom: none;
        }
        
        .item-info {
          flex: 1;
          
          .item-title {
            font-weight: 500;
            color: $text-primary;
            margin-right: 12px;
          }
          
          .item-time {
            font-size: 13px;
            color: $text-muted;
          }
        }
        
        .item-status {
          display: flex;
          gap: 8px;
          margin-right: 16px;
        }
        
        .item-actions {
          display: flex;
          gap: 8px;
        }
      }
    }
    
    .message-list {
      .message-toolbar {
        display: flex;
        align-items: center;
        gap: 12px;
        margin-bottom: 16px;
        
        .unread-count {
          color: $text-muted;
          font-size: 13px;
        }
      }
      
      .message-item {
        padding: 16px;
        border-bottom: 1px solid rgba(0, 212, 255, 0.1);
        
        &:last-child {
          border-bottom: none;
        }
        
        &.unread {
          background: rgba(0, 212, 255, 0.05);
        }
        
        .message-header {
          display: flex;
          align-items: center;
          justify-content: space-between;
          margin-bottom: 8px;
          
          .message-title {
            font-weight: 500;
            color: $text-primary;
          }
          
          .message-tags {
            display: flex;
            gap: 8px;
          }
        }
        
        .message-content {
          color: $text-secondary;
          font-size: 14px;
          margin-bottom: 8px;
        }
        
        .message-footer {
          display: flex;
          align-items: center;
          justify-content: space-between;
          
          .message-time {
            font-size: 12px;
            color: $text-muted;
          }
          
          .message-actions {
            display: flex;
            gap: 8px;
          }
        }
      }
    }
    
    .pagination {
      margin-top: 20px;
      display: flex;
      justify-content: flex-end;
    }
  }
}
</style>

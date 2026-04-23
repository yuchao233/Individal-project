<template>
  <div class="admin-profile">
    <div class="profile-header">
      <div class="avatar-section">
        <div class="avatar-wrapper">
          <el-avatar :size="100" :src="getAvatarUrl(userStore.user?.avatar)">
            {{ userStore.user?.nickname?.charAt(0) || userStore.user?.username?.charAt(0) }}
          </el-avatar>
          <div class="avatar-upload" @click="triggerUpload">
            <el-icon><Camera /></el-icon>
            <span>更换头像</span>
          </div>
          <input 
            type="file" 
            ref="fileInput" 
            style="display: none" 
            accept="image/*"
            @change="handleAvatarChange"
          />
        </div>
        <div class="user-info">
          <h2>{{ userStore.user?.nickname || userStore.user?.username }}</h2>
          <p class="role-tag">
            <el-tag type="primary" size="small">管理员</el-tag>
          </p>
        </div>
      </div>
    </div>
    
    <div class="profile-content">
      <el-card class="info-card">
        <template #header>
          <div class="card-header">
            <span>基本信息</span>
            <el-button type="primary" size="small" @click="editMode = true" v-if="!editMode">
              编辑资料
            </el-button>
          </div>
        </template>
        
        <el-form :model="form" label-width="100px" v-if="editMode">
          <el-form-item label="用户名">
            <el-input v-model="form.username" disabled />
          </el-form-item>
          <el-form-item label="昵称">
            <el-input v-model="form.nickname" placeholder="请输入昵称" />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="form.phone" placeholder="请输入手机号" />
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="form.email" placeholder="请输入邮箱" />
          </el-form-item>
          <el-form-item label="真实姓名">
            <el-input v-model="form.realName" placeholder="请输入真实姓名" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSave">保存</el-button>
            <el-button @click="editMode = false">取消</el-button>
          </el-form-item>
        </el-form>
        
        <el-descriptions :column="2" border v-else>
          <el-descriptions-item label="用户名">{{ userStore.user?.username }}</el-descriptions-item>
          <el-descriptions-item label="昵称">{{ userStore.user?.nickname || '-' }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ userStore.user?.phone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ userStore.user?.email || '-' }}</el-descriptions-item>
          <el-descriptions-item label="真实姓名">{{ userStore.user?.realName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="注册时间">{{ formatDate(userStore.user?.createTime) }}</el-descriptions-item>
        </el-descriptions>
      </el-card>
      
      <el-card class="password-card">
        <template #header>
          <span>修改密码</span>
        </template>
        <el-form :model="passwordForm" label-width="100px" :rules="passwordRules" ref="passwordFormRef">
          <el-form-item label="当前密码" prop="oldPassword">
            <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入当前密码" show-password />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" show-password />
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleChangePassword">修改密码</el-button>
          </el-form-item>
        </el-form>
      </el-card>
      
      <el-card class="message-card">
        <template #header>
          <div class="card-header">
            <span>消息中心</span>
            <div class="header-actions">
              <span class="unread-count" v-if="unreadCount > 0">{{ unreadCount }} 条未读</span>
              <el-button type="primary" size="small" @click="handleMarkAllRead" :disabled="unreadCount === 0">
                全部已读
              </el-button>
            </div>
          </div>
        </template>
        <div class="message-toolbar">
          <el-select v-model="messageFilter.isRead" placeholder="消息状态" clearable style="width: 120px" @change="loadMessageList">
            <el-option label="全部" :value="null" />
            <el-option label="未读" :value="0" />
            <el-option label="已读" :value="1" />
          </el-select>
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
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Camera } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { updateUserInfo, changePassword } from '@/api/user'
import { uploadFile } from '@/api/file'
import { getMessagePage, getUnreadCount, markAsRead, markAllAsRead, deleteMessage } from '@/api/message'
import dayjs from 'dayjs'

const userStore = useUserStore()
const editMode = ref(false)
const passwordFormRef = ref(null)
const fileInput = ref(null)
const messageList = ref([])
const unreadCount = ref(0)

const messageFilter = reactive({
  isRead: null
})

const messagePagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const form = reactive({
  username: '',
  nickname: '',
  phone: '',
  email: '',
  realName: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const getAvatarUrl = (avatar) => {
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  if (avatar.startsWith('/api')) return avatar
  return '/api' + avatar
}

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm:ss') : '-'
}

const initForm = () => {
  if (userStore.user) {
    form.username = userStore.user.username
    form.nickname = userStore.user.nickname || ''
    form.phone = userStore.user.phone || ''
    form.email = userStore.user.email || ''
    form.realName = userStore.user.realName || ''
  }
}

const triggerUpload = () => {
  fileInput.value?.click()
}

const handleAvatarChange = async (e) => {
  const file = e.target.files?.[0]
  if (!file) return
  
  const allowedTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp']
  if (!allowedTypes.includes(file.type)) {
    ElMessage.error('只支持jpg、png、gif、webp格式的图片')
    return
  }
  
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过5MB')
    return
  }
  
  try {
    const formData = new FormData()
    formData.append('file', file)
    const res = await uploadFile(formData)
    
    await updateUserInfo({ avatar: res.data.url })
    await userStore.getUserInfo()
    
    ElMessage.success('头像更新成功')
  } catch (error) {
    console.error(error)
    ElMessage.error('头像上传失败')
  }
  
  e.target.value = ''
}

const handleSave = async () => {
  try {
    await updateUserInfo(form)
    await userStore.getUserInfo()
    ElMessage.success('保存成功')
    editMode.value = false
  } catch (error) {
    console.error(error)
  }
}

const handleChangePassword = async () => {
  if (!passwordFormRef.value) return
  
  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await changePassword({
          oldPassword: passwordForm.oldPassword,
          newPassword: passwordForm.newPassword
        })
        ElMessage.success('密码修改成功，请重新登录')
        userStore.logout()
        window.location.href = '/login'
      } catch (error) {
        console.error(error)
      }
    }
  })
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

onMounted(() => {
  initForm()
  loadMessageList()
  loadUnreadCount()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.admin-profile {
  .profile-header {
    background: linear-gradient(145deg, rgba(0, 40, 80, 0.6), rgba(0, 20, 40, 0.8));
    border: 1px solid rgba(0, 212, 255, 0.2);
    border-radius: 12px;
    padding: 30px;
    margin-bottom: 24px;
    
    .avatar-section {
      display: flex;
      align-items: center;
      gap: 24px;
      
      .avatar-wrapper {
        position: relative;
        cursor: pointer;
        
        .avatar-upload {
          position: absolute;
          bottom: 0;
          left: 0;
          right: 0;
          background: rgba(0, 0, 0, 0.6);
          color: #fff;
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          padding: 4px;
          border-radius: 0 0 50px 50px;
          opacity: 0;
          transition: opacity 0.3s;
          
          .el-icon {
            font-size: 16px;
          }
          
          span {
            font-size: 12px;
          }
        }
        
        &:hover .avatar-upload {
          opacity: 1;
        }
      }
      
      .user-info {
        h2 {
          font-size: 24px;
          color: $text-primary;
          margin-bottom: 8px;
        }
        
        .role-tag {
          margin: 0;
        }
      }
    }
  }
  
  .profile-content {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 24px;
    
    @media (max-width: 1200px) {
      grid-template-columns: 1fr;
    }
    
    .info-card, .password-card {
      background: linear-gradient(145deg, rgba(0, 40, 80, 0.4), rgba(0, 20, 40, 0.6));
      border: 1px solid rgba(0, 212, 255, 0.2);
      border-radius: 12px;
      
      :deep(.el-card__header) {
        border-bottom: 1px solid rgba(0, 212, 255, 0.2);
        padding: 16px 20px;
      }
      
      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        
        span {
          font-size: 16px;
          font-weight: 600;
          color: $text-primary;
        }
      }
      
      :deep(.el-descriptions) {
        .el-descriptions__label {
          background: rgba(0, 212, 255, 0.1);
          color: $text-secondary;
        }
        
        .el-descriptions__content {
          color: $text-primary;
        }
      }
    }
    
    .message-card {
      background: linear-gradient(145deg, rgba(0, 40, 80, 0.4), rgba(0, 20, 40, 0.6));
      border: 1px solid rgba(0, 212, 255, 0.2);
      border-radius: 12px;
      grid-column: 1 / -1;
      
      :deep(.el-card__header) {
        border-bottom: 1px solid rgba(0, 212, 255, 0.2);
        padding: 16px 20px;
      }
      
      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        
        span {
          font-size: 16px;
          font-weight: 600;
          color: $text-primary;
        }
        
        .header-actions {
          display: flex;
          align-items: center;
          gap: 12px;
          
          .unread-count {
            color: $text-muted;
            font-size: 13px;
          }
        }
      }
      
      .message-toolbar {
        margin-bottom: 16px;
      }
      
      .message-list {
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
}
</style>

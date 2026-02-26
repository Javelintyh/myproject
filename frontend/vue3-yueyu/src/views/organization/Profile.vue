<template>
  <div class="profile-container">
    <h2>组织者信息</h2>
    
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <span>基本信息</span>
          <el-button type="primary" @click="handleEdit" v-if="!isEditing">编辑</el-button>
          <div v-else>
            <el-button type="success" @click="handleSave">保存</el-button>
            <el-button @click="handleCancel">取消</el-button>
          </div>
        </div>
      </template>
      
      <el-form 
        :model="form" 
        label-width="100px"
        :disabled="!isEditing"
      >
        <el-form-item label="用户名">
          <el-input v-model="form.username"  />
        </el-form-item>
        
        <el-form-item label="组织名称">
          <el-input v-model="form.organizationName" />
        </el-form-item>
        
        <el-form-item label="组织码">
          <el-input v-model="form.organizationCode" disabled>
            <template #append>
              <el-button @click="refreshCode">刷新</el-button>
            </template>
          </el-input>
          <div class="code-tip">组织码用于其他用户加入您的组织</div>
        </el-form-item>
        
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
        
        <el-form-item label="手机号">
          <el-input v-model="form.phone" />
        </el-form-item>
        
        <el-form-item label="简介">
          <el-input 
            v-model="form.bio" 
            type="textarea" 
            :rows="4"
            placeholder="介绍一下您的组织..."
          />
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 添加账号管理卡片 -->
    <el-card class="account-card" style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span>账号管理</span>
        </div>
      </template>
      <div class="account-actions">
        <el-button type="danger" @click="showDeleteConfirm">注销账号</el-button>
      </div>
    </el-card>

    <!-- 注销确认对话框 -->
    <el-dialog
      v-model="deleteDialogVisible"
      title="注销账号"
      width="30%"
    >
      <span>警告：注销账号将永久删除您的所有数据，包括组织信息、活动记录等。此操作不可恢复！</span>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="deleteDialogVisible = false">取消</el-button>
          <el-button type="danger" @click="handleDeleteAccount">确认注销</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'
import { useRouter } from 'vue-router'

const router = useRouter()
const isEditing = ref(false)

// 表单数据
const form = reactive({
  username: '',
  organizationName: '',
  organizationCode: '',
  email: '',
  phone: '',
  bio: ''
})

// 获取用户信息
const fetchUserInfo = async () => {
  try {
    const response = await axios.get('/api/user/info')
    const userInfo = response.data
    Object.assign(form, {
      username: userInfo.username,
      organizationName: userInfo.organizationName || '',
      organizationCode: userInfo.organizationCode || generateCode(),
      email: userInfo.email || '',
      phone: userInfo.phone || '',
      bio: userInfo.bio || ''
    })
    
    // 更新本地存储
    const userInfoStr = localStorage.getItem('userInfo')
    if (userInfoStr) {
      const storedInfo = JSON.parse(userInfoStr)
      storedInfo.username = userInfo.username
      storedInfo.organizationName = userInfo.organizationName || ''
      storedInfo.organizationCode = userInfo.organizationCode || generateCode()
      storedInfo.email = userInfo.email || ''
      storedInfo.phone = userInfo.phone || ''
      storedInfo.bio = userInfo.bio || ''
      localStorage.setItem('userInfo', JSON.stringify(storedInfo))
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
    ElMessage.error('获取用户信息失败')
  }
}

// 生成随机组织码
const generateCode = () => {
  const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789'
  let code = ''
  for (let i = 0; i < 6; i++) {
    code += chars.charAt(Math.floor(Math.random() * chars.length))
  }
  return code
}

// 刷新组织码
const refreshCode = async () => {
  try {
    const newCode = generateCode()
    await axios.post('/api/user/refresh-code', { code: newCode })
    form.organizationCode = newCode
    ElMessage.success('组织码已更新')
  } catch (error) {
    console.error('更新组织码失败:', error)
    ElMessage.error('更新组织码失败')
  }
}

// 编辑按钮
const handleEdit = () => {
  isEditing.value = true
}

// 保存按钮
const handleSave = async () => {
  try {
    const response = await axios.post('/api/user/update', {
      username: form.username,
      organizationName: form.organizationName,
      email: form.email,
      phone: form.phone,
      bio: form.bio
    })
    
    if (response.data.msg === '个人信息更新成功') {
      // 更新本地存储的用户信息
      const userInfoStr = localStorage.getItem('userInfo')
      if (userInfoStr) {
        const userInfo = JSON.parse(userInfoStr)
        userInfo.username = form.username
        userInfo.organizationName = form.organizationName
        userInfo.email = form.email
        userInfo.phone = form.phone
        userInfo.bio = form.bio
        localStorage.setItem('userInfo', JSON.stringify(userInfo))
      }
      
      ElMessage.success('保存成功')
      isEditing.value = false
      // 重新获取用户信息
      await fetchUserInfo()
    }
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error(error.response?.data?.error || '保存失败')
  }
}

// 取消按钮
const handleCancel = () => {
  // 从本地存储恢复数据
  const userInfoStr = localStorage.getItem('userInfo')
  if (userInfoStr) {
    const userInfo = JSON.parse(userInfoStr)
    Object.assign(form, {
      username: userInfo.username || '',
      organizationName: userInfo.organizationName || '',
      organizationCode: userInfo.organizationCode || generateCode(),
      email: userInfo.email || '',
      phone: userInfo.phone || '',
      bio: userInfo.bio || ''
    })
  }
  isEditing.value = false
}

// 添加注销账号相关变量和方法
const deleteDialogVisible = ref(false)

const showDeleteConfirm = () => {
  deleteDialogVisible.value = true
}

const handleDeleteAccount = async () => {
  try {
    const response = await axios.post('/api/user/delete-account', {}, {
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('access_token')}`
      }
    })
    if (response.status === 200) {
      ElMessage.success('账号已成功注销')
      // 清除本地存储的token和用户信息
      localStorage.removeItem('access_token')
      localStorage.removeItem('role')
      localStorage.removeItem('username')
      localStorage.removeItem('userInfo')
      // 跳转到登录页
      router.push('/login')
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.error || '注销失败')
  } finally {
    deleteDialogVisible.value = false
  }
}

onMounted(() => {
  fetchUserInfo()
})
</script>

<style scoped>
.profile-container {
  padding: 20px;
}

h2 {
  margin-bottom: 20px;
  color: #303133;
}

.profile-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.code-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}

.account-actions {
  display: flex;
  justify-content: flex-end;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>
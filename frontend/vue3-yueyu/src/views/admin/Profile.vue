<template>
  <div class="admin-profile">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <span>个人信息</span>
          <el-button type="primary" @click="handleEdit" v-if="!isEditing">编辑</el-button>
          <div v-else>
            <el-button type="success" @click="handleSave">保存</el-button>
            <el-button @click="handleCancel">取消</el-button>
          </div>
        </div>
      </template>
      
      <el-form 
        :model="profileForm" 
        label-width="100px" 
        :disabled="!isEditing"
      >
        <el-form-item label="用户名">
          <el-input v-model="profileForm.username" />
        </el-form-item>
        
        <el-form-item label="管理者编号">
          <el-input v-model="profileForm.adminId" disabled />
        </el-form-item>
        
        <el-form-item label="手机号码">
          <el-input v-model="profileForm.phone" />
        </el-form-item>
        
        <el-form-item label="邮箱">
          <el-input v-model="profileForm.email" />
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const isEditing = ref(false)
const profileForm = reactive({
  username: '',
  adminId: '001',
  phone: '',
  email: ''
})

// 获取用户信息
const fetchUserInfo = async () => {
  try {
    const response = await axios.get('/api/user/info')
    const userInfo = response.data
    Object.assign(profileForm, {
      username: userInfo.username,
      phone: userInfo.phone || '',
      email: userInfo.email || ''
    })
    
    // 更新本地存储
    const userInfoStr = localStorage.getItem('userInfo')
    if (userInfoStr) {
      const storedInfo = JSON.parse(userInfoStr)
      storedInfo.username = userInfo.username
      storedInfo.phone = userInfo.phone || ''
      storedInfo.email = userInfo.email || ''
      localStorage.setItem('userInfo', JSON.stringify(storedInfo))
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
    ElMessage.error('获取用户信息失败')
  }
}

const handleEdit = () => {
  isEditing.value = true
}

const handleSave = async () => {
  try {
    const response = await axios.post('/api/user/update', {
      username: profileForm.username,
      phone: profileForm.phone,
      email: profileForm.email
    })
    
    if (response.data.msg === '个人信息更新成功') {
      // 更新本地存储的用户信息
      const userInfoStr = localStorage.getItem('userInfo')
      if (userInfoStr) {
        const userInfo = JSON.parse(userInfoStr)
        userInfo.username = profileForm.username
        userInfo.phone = profileForm.phone
        userInfo.email = profileForm.email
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

const handleCancel = () => {
  // 从本地存储恢复数据
  const userInfoStr = localStorage.getItem('userInfo')
  if (userInfoStr) {
    const userInfo = JSON.parse(userInfoStr)
    Object.assign(profileForm, {
      username: userInfo.username || '',
      phone: userInfo.phone || '',
      email: userInfo.email || ''
    })
  }
  isEditing.value = false
}

onMounted(() => {
  fetchUserInfo()
})
</script>

<style scoped>
.admin-profile {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.profile-card {
  margin-top: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.el-form {
  margin-top: 20px;
}

.el-input {
  max-width: 400px;
}
</style> 
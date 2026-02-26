<template>
  <div class="users-container">
    <h2>用户管理</h2>
    
    <!-- 学习者列表 -->
    <el-card class="user-card">
      <template #header>
        <div class="card-header">
          <span>学习者列表</span>
          <el-button type="primary" @click="refreshUsers">刷新</el-button>
        </div>
      </template>
      
      <el-table :data="learners" style="width: 100%">
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="created_at" label="注册时间" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button 
              type="danger" 
              size="small" 
              @click="handleDeleteUser(row, 'learner')"
            >
              注销账号
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 组织者列表 -->
    <el-card class="user-card" style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span>组织者列表</span>
        </div>
      </template>
      
      <el-table :data="organizations" style="width: 100%">
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="organization_name" label="组织名称" />
        <el-table-column prop="created_at" label="注册时间" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button 
              type="danger" 
              size="small" 
              @click="handleDeleteUser(row, 'organization')"
            >
              注销账号
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 注销确认对话框 -->
    <el-dialog
      v-model="deleteDialogVisible"
      :title="`注销${deleteUserType === 'learner' ? '学习者' : '组织者'}账号`"
      width="30%"
    >
      <span>警告：注销账号将永久删除该用户的所有数据，此操作不可恢复！</span>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="deleteDialogVisible = false">取消</el-button>
          <el-button type="danger" @click="confirmDelete">确认注销</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const learners = ref([])
const organizations = ref([])
const deleteDialogVisible = ref(false)
const deleteUserType = ref('')
const userToDelete = ref(null)

// 获取用户列表
const fetchUsers = async () => {
  try {
    const response = await axios.get('/api/admin/users')
    learners.value = response.data.learners
    organizations.value = response.data.organizations
  } catch (error) {
    console.error('获取用户列表失败:', error)
    ElMessage.error(error.response?.data?.error || '获取用户列表失败')
  }
}

// 刷新用户列表
const refreshUsers = () => {
  fetchUsers()
}

// 处理注销用户
const handleDeleteUser = (user, type) => {
  userToDelete.value = user
  deleteUserType.value = type
  deleteDialogVisible.value = true
}

// 确认注销用户
const confirmDelete = async () => {
  if (!userToDelete.value) return
  
  try {
    await axios.delete(`/api/admin/users/${userToDelete.value.id}`)
    ElMessage.success('用户已成功注销')
    deleteDialogVisible.value = false
    // 刷新用户列表
    await fetchUsers()
  } catch (error) {
    console.error('注销用户失败:', error)
    ElMessage.error(error.response?.data?.error || '注销用户失败')
  }
}

onMounted(() => {
  fetchUsers()
})
</script>

<style scoped>
.users-container {
  padding: 20px;
}

h2 {
  margin-bottom: 20px;
  color: #303133;
}

.user-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style> 
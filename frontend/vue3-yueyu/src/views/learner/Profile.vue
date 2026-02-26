<template>
  <div class="profile-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="user-info">
          <template #header>
            <div class="card-header">
              <span>个人信息</span>
              <el-button type="primary" link @click="showEditDialog = true">
                编辑
              </el-button>
            </div>
          </template>
          
          <div class="info-content">
            <div class="avatar-section">
              <el-avatar :size="100" :src="userInfo.avatar">
                {{ userInfo.username?.charAt(0)?.toUpperCase() }}
              </el-avatar>
            </div>
            
            <div class="info-list">
              <div class="info-item">
                <span class="label">用户名</span>
                <span class="value">{{ userInfo.username }}</span>
              </div>
              <div class="info-item">
                <span class="label">注册时间</span>
                <span class="value">{{ userInfo.created_at }}</span>
              </div>
              <div class="info-item">
                <span class="label">学习时长</span>
                <span class="value">{{ userInfo.total_study_time }}分钟</span>
              </div>
              <div class="info-item">
                <span class="label">掌握词汇</span>
                <span class="value">{{ userInfo.vocabulary_count }}个</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="16">
        <el-card class="learning-stats">
          <template #header>
            <div class="card-header">
              <span>学习统计</span>
            </div>
          </template>
          
          <div class="stats-content">
            <div class="chart-container">
              <div ref="weeklyChart" style="width: 100%; height: 300px"></div>
            </div>
            
            <div class="stats-summary">
              <el-row :gutter="20">
                <el-col :span="8">
                  <div class="stat-card">
                    <h4>本周学习时长</h4>
                    <p class="stat-value">{{ weeklyStats.studyTime }}分钟</p>
                  </div>
                </el-col>
                <el-col :span="8">
                  <div class="stat-card">
                    <h4>本周掌握词汇</h4>
                    <p class="stat-value">{{ weeklyStats.vocabularyCount }}个</p>
                  </div>
                </el-col>
                <el-col :span="8">
                  <div class="stat-card">
                    <h4>正确率</h4>
                    <p class="stat-value">{{ weeklyStats.accuracy }}%</p>
                  </div>
                </el-col>
              </el-row>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="box-card">
          <template #header>
            <div class="card-header">
              <span>账号管理</span>
            </div>
          </template>
          <div class="account-actions">
            <el-button type="danger" @click="showDeleteConfirm">注销账号</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 编辑个人信息对话框 -->
    <el-dialog
      v-model="showEditDialog"
      title="编辑个人信息"
      width="30%"
    >
      <el-form :model="editForm" :rules="editRules" ref="editFormRef">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="editForm.username" />
        </el-form-item>
        <el-form-item label="头像">
          <el-upload
            class="avatar-uploader"
            action="http://localhost:5000/api/upload"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
            :headers="authHeaders"
          >
            <img v-if="editForm.avatar" :src="editForm.avatar" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showEditDialog = false">取消</el-button>
          <el-button type="primary" @click="updateProfile" :loading="updating">
            保存
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 注销确认对话框 -->
    <el-dialog
      v-model="deleteDialogVisible"
      title="注销账号"
      width="30%"
    >
      <span>警告：注销账号将永久删除您的所有数据，包括学习记录、统计信息等。此操作不可恢复！</span>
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
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import axios from 'axios'
import * as echarts from 'echarts'
import { useRouter } from 'vue-router'

const userInfo = ref({
  username: '',
  created_at: '',
  total_study_time: 0,
  vocabulary_count: 0,
  avatar: ''
})

const weeklyStats = ref({
  studyTime: 0,
  vocabularyCount: 0,
  accuracy: 0
})

const learningHistory = ref([])
const showEditDialog = ref(false)
const updating = ref(false)
const editFormRef = ref(null)
const weeklyChart = ref(null)

const editForm = ref({
  username: '',
  avatar: ''
})

const editRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ]
}

// 计算属性获取token
const authToken = computed(() => {
  return localStorage.getItem('access_token')
})

// 计算属性获取headers
const authHeaders = computed(() => {
  return {
    'Authorization': `Bearer ${authToken.value}`
  }
})

const router = useRouter()

const fetchUserInfo = async () => {
  try {
    const userInfoStr = localStorage.getItem('userInfo')
    if (userInfoStr) {
      const parsedInfo = JSON.parse(userInfoStr)
      // 从后端获取用户详细信息
      const response = await axios.get('/api/learner/profile', {
        headers: authHeaders.value
      })
      console.log('[监测] 获取用户详细信息:', response.data)
      
      userInfo.value = {
        username: parsedInfo.username,
        role: parsedInfo.role,
        created_at: parsedInfo.created_at || '未知',
        total_study_time: response.data.total_study_time || 0,
        vocabulary_count: response.data.vocabulary_count || 0,
        avatar: response.data.avatar || ''
      }
      console.log('[监测] 更新后的用户信息:', userInfo.value)
    }
  } catch (error) {
    console.error('[监测] 获取用户信息失败:', error.response?.data || error)
  }
}

const fetchWeeklyStats = async () => {
  try {
    console.log('开始获取周统计...')
    const response = await axios.get('/api/learner/weekly-stats', {
      headers: authHeaders.value
    })
    console.log('获取到的周统计数据:', response.data)
    weeklyStats.value = {
      studyTime: response.data.studyTime || 0,
      vocabularyCount: response.data.vocabularyCount || 0,
      accuracy: response.data.accuracy || 0
    }
    console.log('更新后的周统计数据:', weeklyStats.value)
    if (response.data.dailyStats) {
      console.log('开始初始化周统计图表...')
      initWeeklyChart(response.data.dailyStats)
    }
  } catch (error) {
    console.error('获取周统计数据失败:', error.response?.data || error)
    ElMessage.error('获取周统计数据失败')
  }
}

const fetchLearningHistory = async () => {
  try {
    const response = await axios.get('http://localhost:5000/api/learner/history', {
      headers: authHeaders.value
    })
    learningHistory.value = response.data
  } catch (error) {
    ElMessage.error('获取学习记录失败')
  }
}

const initWeeklyChart = (dailyStats) => {
  console.log('初始化周统计图表，数据:', dailyStats)
  if (!weeklyChart.value) {
    console.warn('图表容器不存在')
    return
  }
  
  const chart = echarts.init(weeklyChart.value)
  const option = {
    title: {
      text: '本周学习统计'
    },
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['学习时长', '掌握词汇']
    },
    xAxis: {
      type: 'category',
      data: dailyStats.map(item => item.date)
    },
    yAxis: [
      {
        type: 'value',
        name: '学习时长(分钟)'
      },
      {
        type: 'value',
        name: '掌握词汇(个)'
      }
    ],
    series: [
      {
        name: '学习时长',
        type: 'bar',
        data: dailyStats.map(item => item.studyTime)
      },
      {
        name: '掌握词汇',
        type: 'line',
        yAxisIndex: 1,
        data: dailyStats.map(item => item.vocabularyCount)
      }
    ]
  }
  console.log('图表配置:', option)
  chart.setOption(option)
}

const handleAvatarSuccess = (response) => {
  console.log('头像上传响应:', response)
  if (response.url) {
    // 确保URL包含完整的服务器地址
    const avatarUrl = response.url.startsWith('http') 
      ? response.url 
      : `http://localhost:5000${response.url}`
    editForm.value.avatar = avatarUrl
    ElMessage.success('头像上传成功')
  } else {
    ElMessage.error('头像上传失败')
  }
}

const updateProfile = async () => {
  if (!editFormRef.value) return
  
  try {
    await editFormRef.value.validate()
    updating.value = true
    
    const response = await axios.post('/api/user/update', {
      username: editForm.value.username,
      avatar: editForm.value.avatar
    }, {
      headers: authHeaders.value
    })
    
    if (response.data.msg === '个人信息更新成功') {
      ElMessage.success('更新成功')
      showEditDialog.value = false
      // 更新本地存储的用户信息
      const userInfoStr = localStorage.getItem('userInfo')
      if (userInfoStr) {
        const userInfo = JSON.parse(userInfoStr)
        userInfo.username = editForm.value.username
        userInfo.avatar = editForm.value.avatar
        localStorage.setItem('userInfo', JSON.stringify(userInfo))
      }
      // 重新获取用户信息
      await fetchUserInfo()
    }
  } catch (error) {
    console.error('更新个人信息失败:', error)
    ElMessage.error(error.response?.data?.error || '更新失败')
  } finally {
    updating.value = false
  }
}

// 注销账号相关
const deleteDialogVisible = ref(false)

const showDeleteConfirm = () => {
  deleteDialogVisible.value = true
}

const handleDeleteAccount = async () => {
  try {
    const response = await axios.post('/api/user/delete-account')
    if (response.status === 200) {
      ElMessage.success('账号已成功注销')
      // 清除本地存储的token
      localStorage.removeItem('token')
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
  fetchWeeklyStats()
  fetchLearningHistory()
})
</script>

<style scoped>
.profile-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.info-content {
  text-align: center;
}

.avatar-section {
  margin-bottom: 20px;
}

.info-list {
  text-align: left;
}

.info-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
  padding: 10px 0;
  border-bottom: 1px solid #eee;
}

.info-item:last-child {
  border-bottom: none;
}

.info-item .label {
  color: #666;
}

.info-item .value {
  font-weight: bold;
}

.stats-content {
  padding: 20px 0;
}

.stats-summary {
  margin-top: 20px;
}

.stat-card {
  text-align: center;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.stat-card h4 {
  margin: 0 0 10px;
  color: #666;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #409EFF;
  margin: 0;
}

.avatar-uploader {
  text-align: center;
}

.avatar-uploader .avatar {
  width: 100px;
  height: 100px;
  border-radius: 50%;
}

.avatar-uploader .avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 100px;
  line-height: 100px;
  text-align: center;
  border: 1px dashed #d9d9d9;
  border-radius: 50%;
}

.account-actions {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style> 
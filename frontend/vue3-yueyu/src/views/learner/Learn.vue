<template>
  <div class="learn-container">
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card class="learning-card">
          <template #header>
            <div class="card-header">
              <span>当前学习进度</span>
              <el-button type="primary" @click="goToPractice">
                <el-icon><VideoPlay /></el-icon>
                开始学习
              </el-button>
            </div>
          </template>
          
          <div class="progress-content">
            <div class="progress-stats">
              <div class="stat-item">
                <span class="label">今日学习时长</span>
                <span class="value">{{ stats.todayStudyTime }}分钟</span>
              </div>
              <div class="stat-item">
                <span class="label">掌握词汇</span>
                <span class="value">{{ stats.vocabularyCount }}个</span>
              </div>
              <div class="stat-item">
                <span class="label">正确率</span>
                <span class="value">{{ stats.accuracy }}%</span>
              </div>
            </div>
            <el-progress 
              :percentage="isNaN((stats.vocabularyCount / 20) * 100) ? 0 : (stats.vocabularyCount / 20) * 100"
              :format="format"
            />
            <p class="progress-text">今日目标：掌握20个词汇</p>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="stats-card">
          <template #header>
            <div class="card-header">
              <span>学习统计</span>
            </div>
          </template>
          
          <div class="stats-content">
            <div class="stat-item">
              <span class="label">总学习时长</span>
              <span class="value">{{ stats.totalStudyTime }}分钟</span>
            </div>
            <div class="stat-item">
              <span class="label">掌握词汇量</span>
              <span class="value">{{ stats.vocabularyCount }}个</span>
            </div>
            <div class="stat-item">
              <span class="label">今日学习时长</span>
              <span class="value">{{ stats.todayStudyTime }}分钟</span>
            </div>
          </div>
        </el-card>
        
        <el-card class="review-card" style="margin-top: 20px">
          <template #header>
            <div class="card-header">
              <span>复习计划</span>
            </div>
          </template>
          
          <div class="review-content">
            <el-timeline>
              <el-timeline-item
                v-for="(item, index) in reviewPlan"
                :key="index"
                :timestamp="item.time"
                :type="item.type"
              >
                {{ item.content }}
              </el-timeline-item>
            </el-timeline>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'
import { useRouter } from 'vue-router'
import { VideoPlay } from '@element-plus/icons-vue'

const currentScene = ref(null)
const userAnswer = ref('')
const stats = ref({
  totalStudyTime: 0,
  vocabularyCount: 0,
  todayStudyTime: 0,
  accuracy: 0
})
const reviewPlan = ref([])
const router = useRouter()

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

const format = (percentage) => {
  return `${Math.min(Math.round(percentage / 5), 20)}/20`
}

const fetchScenes = async () => {
  try {
    const response = await axios.get('/api/scenes')
    if (response.data.length > 0) {
      currentScene.value = response.data[0]
    }
  } catch (error) {
    ElMessage.error('获取学习场景失败')
  }
}

const fetchStats = async () => {
  try {
    const response = await axios.get('/api/learner/today-stats', {
      headers: authHeaders.value
    })
    console.log('[监测] 获取今日统计:', response.data)
    stats.value = {
      totalStudyTime: response.data.studyTime || 0,
      vocabularyCount: response.data.vocabularyCount || 0,
      todayStudyTime: response.data.studyTime || 0,
      accuracy: response.data.accuracy || 0
    }
    console.log('[监测] 更新后的统计:', stats.value)
  } catch (error) {
    console.error('[监测] 获取统计数据失败:', error.response?.data || error)
    ElMessage.error('获取统计数据失败')
  }
}

const checkAnswer = async () => {
  if (!currentScene.value) return
  
  try {
    await axios.post('/api/learning-record', {
      scene_id: currentScene.value.id,
      real_duration: 300, // 5分钟 = 300秒
      correct_count: userAnswer.value === currentScene.value.mandarin_meaning ? 1 : 0
    }, {
      headers: authHeaders.value
    })
    
    if (userAnswer.value === currentScene.value.mandarin_meaning) {
      ElMessage.success('回答正确！')
    } else {
      ElMessage.warning('回答错误，正确答案是：' + currentScene.value.mandarin_meaning)
    }
    
    userAnswer.value = ''
    await fetchStats()
    await fetchTodayStats()
  } catch (error) {
    ElMessage.error('提交答案失败')
  }
}

const nextScene = () => {
  userAnswer.value = ''
  currentScene.value = null
  fetchScenes()
}

const goToPractice = () => {
  // 在跳转前先获取最新数据
  fetchStats().then(() => {
    router.push('/learner/scenes')
  })
}

const fetchTodayStats = async () => {
  try {
    const response = await axios.get('/api/learner/today-stats')
    stats.value.todayStudyTime = response.data.studyTime || 0
    stats.value.masteredWords = response.data.masteredWords || 0
  } catch (error) {
    console.error('获取今日统计失败:', error)
  }
}

onMounted(() => {
  fetchScenes()
  fetchStats()
  fetchTodayStats()
  
  // 模拟复习计划数据
  reviewPlan.value = [
    {
      time: '今天 20:00',
      content: '复习今日学习的粤语词语',
      type: 'primary'
    },
    {
      time: '明天 10:00',
      content: '复习本周学习的重点词汇',
      type: 'success'
    },
    {
      time: '后天 15:00',
      content: '进行阶段性测试',
      type: 'warning'
    }
  ]
})
</script>

<style scoped>
.learn-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
}

.card-header .el-button {
  margin-left: 10px;
}

.progress-content {
  padding: 20px 0;
  text-align: center;
}

.progress-stats {
  display: flex;
  justify-content: space-around;
  margin-bottom: 20px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
}

.stat-item .label {
  color: #666;
  font-size: 14px;
}

.stat-item .value {
  font-size: 24px;
  font-weight: bold;
  color: #409EFF;
}

.progress-text {
  margin-top: 10px;
  color: #666;
}

.stats-content {
  padding: 10px 0;
}

.review-content {
  padding: 10px 0;
}
</style> 
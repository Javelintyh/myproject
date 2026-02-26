<template>
  <div class="scenes-container">
    <el-row :gutter="20">
      <el-col :span="24">
        <div class="page-header">
          <h2>粤语学习</h2>
          <p class="subtitle">学习粤语口语词汇，提升您的粤语水平</p>
        </div>
      </el-col>
    </el-row>
    
    <el-row :gutter="20">
      <el-col :span="16">
        <!-- 学习卡片 -->
        <el-card v-if="currentWord" class="learning-card">
          <div class="word-content">
            <h3 class="cantonese-word">{{ currentWord.cantonese_word }}</h3>
            <div class="input-section">
              <el-input
                v-model="userAnswer"
                placeholder="请输入普通话意思"
                :disabled="showAnswer"
                @keyup.enter="checkAnswer"
              />
              <el-button 
                type="primary" 
                @click="checkAnswer"
                :disabled="!userAnswer || showAnswer"
              >
                提交
              </el-button>
            </div>
            
            <div v-if="showAnswer" class="answer-section">
              <div class="correct-answer">
                <h4>正确答案：</h4>
                <p>{{ currentWord.mandarin_meaning }}</p>
              </div>
              <div class="feedback" :class="{ 'correct': isCorrect }">
                {{ isCorrect ? '回答正确！' : '回答错误，请继续努力！' }}
              </div>
            </div>
          </div>
          
          <div class="card-footer">
            <el-button @click="nextWord" type="primary">
              {{ showAnswer ? '下一个' : '跳过' }}
            </el-button>
          </div>
        </el-card>
        
        <!-- 学习完成提示 -->
        <el-card v-else class="completion-card">
          <div class="completion-content">
            <h3>今日学习完成！</h3>
            <div class="stats">
              <div class="stat-item">
                <h4>学习时长</h4>
                <p>{{ todayStats.studyTime }}分钟</p>
              </div>
              <div class="stat-item">
                <h4>掌握词汇</h4>
                <p>{{ todayStats.masteredWords }}个</p>
              </div>
              <div class="stat-item">
                <h4>正确率</h4>
                <p>{{ todayStats.accuracy }}%</p>
              </div>
            </div>
            
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <!-- 学习进度 -->
        <el-card class="progress-card">
          <template #header>
            <div class="card-header">
              <span>学习进度</span>
            </div>
          </template>
          <div class="progress-content">
            <div style="margin-bottom: 10px; color: #409EFF; font-size: 18px;">
              本次学习用时：{{ timer }} 秒
            </div>
            <el-progress 
              :percentage="isNaN((todayStats.masteredWords / 20) * 100) ? 0 : (todayStats.masteredWords / 20) * 100"
              :format="format"
            />
            <p class="progress-text">今日目标：掌握20个词汇</p>
          </div>
        </el-card>
        
        <!-- 复习计划 -->
        <el-card class="review-card">
          <template #header>
            <div class="card-header">
              <span>复习计划</span>
            </div>
          </template>
          <div class="review-list">
            <div v-for="(item, index) in reviewPlan" :key="index" class="review-item">
              <div class="review-time">{{ item.review_time }}</div>
              <div class="review-content">
                <div class="word">{{ item.cantonese_word }}</div>
                <div class="meaning">{{ item.mandarin_meaning }}</div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-button type="danger" @click="confirmEndLearning" style="margin-top: 20px;">提前结束学习</el-button>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'
import { useRouter } from 'vue-router'

const router = useRouter()
const currentWord = ref(null)
const userAnswer = ref('')
const isCorrect = ref(false)
const showAnswer = ref(false)
const timer = ref(0)
let intervalId = null
const startTime = ref(null)
const sessionWords = ref([])
const todayStats = ref({
  accuracy: 0,
  masteredWords: 0,
  studyTime: 0
})
const weeklyStats = ref({
  totalStudyTime: 0,
  totalMasteredWords: 0,
  averageAccuracy: 0
})
const reviewPlan = ref([])
const weeklyRecords = ref(null)

const authToken = computed(() => {
  return localStorage.getItem('access_token')
})

const authHeaders = computed(() => {
  return {
    'Authorization': `Bearer ${authToken.value}`
  }
})

const format = (percentage) => {
  return `${Math.min(Math.round(percentage / 5), 20)}/20`
}

const fetchLearningWords = async () => {
  try {
    const response = await axios.get('/api/learner/words', {
      headers: authHeaders.value
    })
    console.log('[监测] 获取学习词汇:', response.data)
    
    // 获取本周的日期范围
    const today = new Date()
    const weekStart = new Date(today)
    weekStart.setDate(today.getDate() - today.getDay()) // 本周日
    weekStart.setHours(0, 0, 0, 0)
    
    // 获取本周的学习记录
    const weeklyRecords = await axios.get('/api/learner/weekly-stats', {
      headers: authHeaders.value
    })
    
    // 获取所有词汇
    let allWords = [...response.data]
    
    // 获取今日已答对的词汇ID
    const todayCorrectWordIds = new Set()
    if (weeklyRecords.data && weeklyRecords.data.dailyStats) {
      const todayStats = weeklyRecords.data.dailyStats.find(day => 
        new Date(day.date).toDateString() === today.toDateString()
      )
      if (todayStats && todayStats.correctWords) {
        todayStats.correctWords.forEach(word => todayCorrectWordIds.add(word.id))
      }
    }
    
    // 获取本周答错的词汇ID
    const wrongWordIds = new Set()
    if (weeklyRecords.data && weeklyRecords.data.dailyStats) {
      weeklyRecords.data.dailyStats.forEach(day => {
        if (day.wrongWords) {
          day.wrongWords.forEach(word => wrongWordIds.add(word.id))
        }
      })
    }
    
    // 将词汇分为三类
    const wrongWords = allWords.filter(word => wrongWordIds.has(word.id))
    const unansweredWords = allWords.filter(word => !todayCorrectWordIds.has(word.id))
    const masteredWords = allWords.filter(word => 
      !wrongWordIds.has(word.id) && todayCorrectWordIds.has(word.id)
    )
    
    // 随机打乱每一类词汇
    const shuffle = (array) => {
      const newArray = [...array]
      for (let i = newArray.length - 1; i > 0; i--) {
        const j = Math.floor(Math.random() * (i + 1));
        [newArray[i], newArray[j]] = [newArray[j], newArray[i]]
      }
      return newArray
    }
    
    // 合并三类词汇，保持优先级顺序：本周答错的 > 今日未答的 > 已掌握的
    sessionWords.value = [
      ...shuffle(wrongWords),
      ...shuffle(unansweredWords),
      ...shuffle(masteredWords)
    ]
    
    console.log('[监测] 处理后的学习词汇:', {
      wrongWords: wrongWords.length,
      unansweredWords: unansweredWords.length,
      masteredWords: masteredWords.length,
      total: sessionWords.value.length,
      firstWord: sessionWords.value[0]?.cantonese_word
    })
    
    if (sessionWords.value.length > 0) {
      currentWord.value = sessionWords.value[0]
      userAnswer.value = ''
      isCorrect.value = false
      showAnswer.value = false
      startTimer()
    }
  } catch (error) {
    console.error('[监测] 获取学习词汇失败:', error.response?.data || error)
    ElMessage.error('获取学习词汇失败')
  }
}

const fetchStats = async () => {
  try {
    const response = await axios.get('/api/learner/today-stats', {
      headers: authHeaders.value
    })
    console.log('[监测] 获取今日统计:', response.data)
    todayStats.value = {
      studyTime: response.data.studyTime || 0,
      masteredWords: response.data.vocabularyCount || 0,
      totalWords: 20, // 设置每日目标词汇数
      accuracy: response.data.accuracy || 0
    }
    console.log('[监测] 更新后的统计:', todayStats.value)
  } catch (error) {
    console.error('[监测] 获取统计数据失败:', error.response?.data || error)
    ElMessage.error('获取统计数据失败')
  }
}

const fetchWeeklyStats = async () => {
  try {
    const res = await axios.get('/api/learner/weekly-stats', { headers: authHeaders.value });
    console.log('[监测] 获取本周统计:', res.data);
    weeklyStats.value = res.data;
    weeklyRecords.value = res.data;
  } catch (e) {
    console.error('[监测] 获取本周统计失败:', e.response?.data || e);
  }
};

const fetchReviewPlan = async () => {
  try {
    const response = await axios.get('/api/learner/review-plan', {
      headers: authHeaders.value
    })
    reviewPlan.value = response.data
  } catch (error) {
    console.error('获取复习计划失败:', error)
  }
}

// 开始计时器
const startTimer = () => {
  startTime.value = Date.now()
  timer.value = 0
  if (intervalId) clearInterval(intervalId)
  intervalId = setInterval(() => {
    timer.value = Math.floor((Date.now() - startTime.value) / 1000)
  }, 1000)
}

// 停止计时器
const stopTimer = () => {
  if (intervalId) clearInterval(intervalId)
  return Math.floor((Date.now() - startTime.value) / 1000)
}

const checkAnswer = async () => {
  if (!currentWord.value || !userAnswer.value) return
  try {
    // 先获取今日已答对词语id列表
    const todayStatsRes = await axios.get('/api/learner/today-stats', { headers: authHeaders.value })
    const correctWordIds = todayStatsRes.data.correctWordIds || []
    const isAlreadyCorrect = correctWordIds.includes(currentWord.value.id)

    const response = await axios.post('/api/learner/check-answer', {
      word_id: currentWord.value.id,
      is_correct: userAnswer.value === currentWord.value.mandarin_meaning
    }, {
      headers: authHeaders.value
    })

    isCorrect.value = userAnswer.value === currentWord.value.mandarin_meaning
    showAnswer.value = true

    if (isCorrect.value) {
      if (!isAlreadyCorrect) {
        todayStats.value.masteredWords++
        ElMessage.success('回答正确！')
      } else {
        ElMessage.info('今日已答对过该词语')
      }
    } else {
      if (isAlreadyCorrect) {
        // 已经答对过，这次又答错
        if (todayStats.value.masteredWords > 0) {
          todayStats.value.masteredWords--
        }
        ElMessage.warning('之前答对过了，再好好想想吧')
      } else {
        // 没答对过，进度不变
        ElMessage.warning('回答错误，请继续努力！')
      }
    }
    todayStats.value.accuracy = Math.round((todayStats.value.masteredWords / 20) * 100)
    setTimeout(() => {
      nextWord()
    }, 2000)
  } catch (error) {
    console.error('检查答案失败:', error.response?.data || error)
    ElMessage.error('检查答案失败')
  }
}

const nextWord = async () => {
  if (sessionWords.value.length > 0) {
    // 从列表中移除当前词汇
    sessionWords.value = sessionWords.value.filter(word => word.id !== currentWord.value.id)
    // 如果还有词汇，选择下一个
    if (sessionWords.value.length > 0) {
      currentWord.value = sessionWords.value[0]
      userAnswer.value = ''
      showAnswer.value = false
      isCorrect.value = false
    } else {
      // 如果没有更多词汇，结束学习
      await endLearning()
    }
  } else {
    await endLearning()
  }
}

const startNewSession = async () => {
  try {
    await fetchLearningWords()
    await fetchStats()
    await fetchReviewPlan()
    if (currentWord.value) startTimer()
  } catch (error) {
    console.error('[监测] 开始学习失败:', error)
    ElMessage.error('开始学习失败')
  }
}

const endLearning = async () => {
  try {
    const endTime = new Date()
    const duration = Math.floor((endTime - startTime.value) / 1000)
    console.log('[监测] 结束学习:', { duration, startTime: startTime.value, endTime })
    console.log('[监测] currentWord:', currentWord.value)
    
    // 确保学习时长至少为1秒
    const realDuration = Math.max(1, duration)
    
    // 使用词汇关联的学习内容ID
    const contentId = currentWord.value?.learning_content_id
    if (!contentId) {
      ElMessage.error('无法获取学习内容ID，无法结束学习')
      return
    }
    
    const payload = { content_id: contentId, real_duration: realDuration }
    console.log('[监测] POST /api/learning-record 请求体:', payload)
    
    const res = await axios.post('/api/learning-record', payload, { headers: authHeaders.value })
    console.log('[监测] 结束学习成功:', res.data)
    
    // 结束学习后更新所有统计数据
    await fetchTodayStats()
    await fetchWeeklyStats()
    
    ElMessage.success('学习已结束')
    router.push('/learner/learn')
  } catch (e) {
    console.error('[监测] 结束学习失败:', e.response?.data || e)
    ElMessage.error('结束学习失败: ' + (e.response?.data?.error || '未知错误'))
  }
}

const fetchTodayStats = async () => {
  try {
    const res = await axios.get('/api/learner/today-stats', { headers: authHeaders.value })
    console.log('[监测] 获取今日统计:', res.data)
    todayStats.value = {
      studyTime: res.data.studyTime || 0,
      masteredWords: res.data.vocabularyCount || 0,
      accuracy: res.data.accuracy || 0
    }
    console.log('[监测] 更新后的今日统计:', todayStats.value)
  } catch (e) {
    console.error('[监测] 获取今日统计失败:', e.response?.data || e)
    ElMessage.error('获取今日统计失败')
  }
}

const confirmEndLearning = async () => {
  ElMessageBox.confirm('确定要提前结束学习吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await endLearning()
  }).catch(() => {})
}

onMounted(() => {
  console.log('Scenes组件已加载，开始新的学习会话...')
  fetchStats()
  startNewSession()
})

onUnmounted(() => {
  // 停止计时器
  stopTimer()
})
</script>

<style scoped>
.scenes-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  text-align: center;
  margin-bottom: 40px;
}

.page-header h2 {
  font-size: 28px;
  color: #303133;
  margin-bottom: 10px;
}

.subtitle {
  color: #606266;
  font-size: 16px;
}

.learning-card {
  margin-bottom: 20px;
}

.word-content {
  text-align: center;
  padding: 40px 20px;
}

.cantonese-word {
  font-size: 36px;
  color: #303133;
  margin-bottom: 30px;
}

.input-section {
  display: flex;
  gap: 10px;
  max-width: 400px;
  margin: 0 auto;
}

.answer-section {
  margin-top: 20px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.correct-answer {
  margin-bottom: 10px;
}

.correct-answer h4 {
  color: #606266;
  margin-bottom: 5px;
}

.feedback {
  font-size: 18px;
  color: #f56c6c;
}

.feedback.correct {
  color: #67c23a;
}

.card-footer {
  text-align: center;
  margin-top: 20px;
}

.completion-card {
  text-align: center;
  padding: 40px;
}

.completion-content h3 {
  font-size: 24px;
  color: #303133;
  margin-bottom: 30px;
}

.stats {
  display: flex;
  justify-content: space-around;
  margin-bottom: 30px;
}

.stat-item h4 {
  color: #606266;
  margin-bottom: 5px;
}

.stat-item p {
  font-size: 24px;
  color: #409eff;
  margin: 0;
}

.progress-card,
.review-card {
  margin-bottom: 20px;
}

.progress-content {
  text-align: center;
}

.progress-text {
  margin-top: 10px;
  color: #606266;
}

.review-list {
  max-height: 400px;
  overflow-y: auto;
}

.review-item {
  padding: 10px;
  border-bottom: 1px solid #ebeef5;
}

.review-item:last-child {
  border-bottom: none;
}

.review-time {
  font-size: 12px;
  color: #909399;
  margin-bottom: 5px;
}

.review-content {
  display: flex;
  justify-content: space-between;
}

.review-content .word {
  color: #303133;
  font-weight: bold;
}

.review-content .meaning {
  color: #606266;
}
</style> 

 
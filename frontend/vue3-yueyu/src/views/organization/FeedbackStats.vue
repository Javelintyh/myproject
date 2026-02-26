<template>
  <div class="feedback-stats">
    <h2>学习反馈统计</h2>
    
    <!-- 内容类型分布 -->
    <div class="stats-card">
      <h3>内容类型分布</h3>
      <div class="chart-container">
        <div ref="typeChart" style="width: 100%; height: 300px;"></div>
      </div>
    </div>
    
    <!-- 难度分布 -->
    <div class="stats-card">
      <h3>难度分布</h3>
      <div class="chart-container">
        <div ref="difficultyChart" style="width: 100%; height: 300px;"></div>
      </div>
    </div>
    
    <!-- 平均评分 -->
    <div class="stats-card">
      <h3>平均评分</h3>
      <div class="rating-display">
        <el-rate
          v-model="avgRating"
          disabled
          show-score
          text-color="#ff9900"
          score-template="{value}"
        />
      </div>
    </div>
    
    <!-- 最近反馈 -->
    <div class="stats-card">
      <h3>最近反馈</h3>
      <el-table :data="recentFeedbacks" style="width: 100%">
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="content_type" label="内容类型" width="120" />
        <el-table-column prop="rating" label="评分" width="120">
          <template #default="scope">
            <el-rate
              v-model="scope.row.rating"
              disabled
              show-score
              text-color="#ff9900"
              score-template="{value}"
            />
          </template>
        </el-table-column>
        <el-table-column prop="difficulty" label="难度" width="120" />
        <el-table-column prop="comment" label="反馈内容" />
        <el-table-column prop="created_at" label="提交时间" width="180" />
      </el-table>
    </div>
    
    <!-- 用户反馈统计 -->
    <div class="stats-card">
      <h3>用户反馈统计</h3>
      <el-table :data="userFeedbackStats" style="width: 100%">
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="feedback_count" label="反馈次数" />
        <el-table-column prop="avg_rating" label="平均评分">
          <template #default="scope">
            <el-rate
              v-model="scope.row.avg_rating"
              disabled
              show-score
              text-color="#ff9900"
              score-template="{value}"
            />
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import request from '@/utils/request'

export default {
  name: 'FeedbackStats',
  setup() {
    const typeChart = ref(null)
    const difficultyChart = ref(null)
    const avgRating = ref(0)
    const recentFeedbacks = ref([])
    const userFeedbackStats = ref([])
    let typeChartInstance = null
    let difficultyChartInstance = null
    
    // 初始化图表
    const initCharts = () => {
      // 销毁已存在的图表实例
      if (typeChartInstance) {
        typeChartInstance.dispose()
      }
      if (difficultyChartInstance) {
        difficultyChartInstance.dispose()
      }
      
      // 初始化内容类型分布图表
      typeChartInstance = echarts.init(typeChart.value)
      typeChartInstance.setOption({
        title: {
          text: '内容类型分布'
        },
        tooltip: {
          trigger: 'item'
        },
        series: [{
          type: 'pie',
          radius: '50%',
          data: []
        }]
      })
      
      // 初始化难度分布图表
      difficultyChartInstance = echarts.init(difficultyChart.value)
      difficultyChartInstance.setOption({
        title: {
          text: '难度分布'
        },
        tooltip: {
          trigger: 'item'
        },
        series: [{
          type: 'pie',
          radius: '50%',
          data: []
        }]
      })
    }
    
    // 获取统计数据
    const fetchStats = async () => {
      try {
        const response = await request.get('/api/organization/learning-feedback')
        const data = response.data
        
        // 更新内容类型分布
        typeChartInstance.setOption({
          series: [{
            data: data.type_stats.map(item => ({
              name: item.type,
              value: item.count
            }))
          }]
        })
        
        // 更新难度分布
        difficultyChartInstance.setOption({
          series: [{
            data: data.difficulty_stats.map(item => ({
              name: item.difficulty || '未指定',
              value: item.count
            }))
          }]
        })
        
        // 更新平均评分
        avgRating.value = data.avg_rating
        
        // 更新最近反馈
        recentFeedbacks.value = data.recent_feedbacks
        
        // 更新用户反馈统计
        userFeedbackStats.value = data.user_feedback_stats
        
      } catch (error) {
        ElMessage.error('获取统计数据失败：' + error.message)
      }
    }
    
    // 处理窗口大小变化
    const handleResize = () => {
      typeChartInstance?.resize()
      difficultyChartInstance?.resize()
    }
    
    onMounted(() => {
      initCharts()
      fetchStats()
      window.addEventListener('resize', handleResize)
    })
    
    onBeforeUnmount(() => {
      window.removeEventListener('resize', handleResize)
      typeChartInstance?.dispose()
      difficultyChartInstance?.dispose()
    })
    
    return {
      typeChart,
      difficultyChart,
      avgRating,
      recentFeedbacks,
      userFeedbackStats
    }
  }
}
</script>

<style scoped>
.feedback-stats {
  padding: 20px;
}

.stats-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
}

.chart-container {
  margin-top: 20px;
}

.rating-display {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100px;
}

h2 {
  margin-bottom: 20px;
  color: #303133;
}

h3 {
  color: #606266;
  margin-bottom: 15px;
}
</style> 
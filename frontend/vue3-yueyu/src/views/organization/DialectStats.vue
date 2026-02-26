<template>
  <div class="dialect-stats">
    <h2>方言使用统计</h2>
    
    <!-- 每日使用统计 -->
    <div class="stats-card">
      <h3>每日使用统计</h3>
      <div class="chart-container">
        <div ref="dailyChart" style="width: 100%; height: 300px;"></div>
      </div>
    </div>
    
    <!-- 最常用词 -->
    <div class="stats-card">
      <h3>最常用方言词</h3>
      <el-table :data="topWords" style="width: 100%">
        <el-table-column prop="word" label="方言词" />
        <el-table-column prop="meaning" label="普通话释义" />
        <el-table-column prop="count" label="使用次数" />
      </el-table>
    </div>
    
    <!-- 使用场景分布 -->
    <div class="stats-card">
      <h3>使用场景分布</h3>
      <div class="chart-container">
        <div ref="contextChart" style="width: 100%; height: 300px;"></div>
      </div>
    </div>
    
    <!-- 用户使用排名 -->
    <div class="stats-card">
      <h3>用户使用排名</h3>
      <el-table :data="userStats" style="width: 100%">
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="count" label="使用次数" />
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
  name: 'DialectStats',
  setup() {
    const dailyChart = ref(null)
    const contextChart = ref(null)
    const topWords = ref([])
    const userStats = ref([])
    let dailyChartInstance = null
    let contextChartInstance = null
    
    // 初始化图表
    const initCharts = () => {
      // 销毁已存在的图表实例
      if (dailyChartInstance) {
        dailyChartInstance.dispose()
      }
      if (contextChartInstance) {
        contextChartInstance.dispose()
      }
      
      // 初始化每日使用统计图表
      dailyChartInstance = echarts.init(dailyChart.value)
      dailyChartInstance.setOption({
        title: {
          text: '每日使用次数'
        },
        tooltip: {
          trigger: 'axis'
        },
        xAxis: {
          type: 'category',
          data: []
        },
        yAxis: {
          type: 'value'
        },
        series: [{
          data: [],
          type: 'line',
          smooth: true
        }]
      })
      
      // 初始化使用场景分布图表
      contextChartInstance = echarts.init(contextChart.value)
      contextChartInstance.setOption({
        title: {
          text: '使用场景分布'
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
        const response = await request.get('/api/organization/dialect-usage')
        const data = response.data
        
        // 更新每日使用统计
        dailyChartInstance.setOption({
          xAxis: {
            data: data.daily_usage.map(item => item.date)
          },
          series: [{
            data: data.daily_usage.map(item => item.count)
          }]
        })
        
        // 更新使用场景分布
        contextChartInstance.setOption({
          series: [{
            data: data.context_distribution.map(item => ({
              name: item.context || '未指定',
              value: item.count
            }))
          }]
        })
        
        // 更新最常用词
        topWords.value = data.top_words
        
        // 更新用户统计（如有）
        if (data.user_stats) userStats.value = data.user_stats
        
      } catch (error) {
        ElMessage.error('获取统计数据失败：' + error.message)
      }
    }
    
    // 处理窗口大小变化
    const handleResize = () => {
      dailyChartInstance?.resize()
      contextChartInstance?.resize()
    }
    
    onMounted(() => {
      initCharts()
      fetchStats()
      window.addEventListener('resize', handleResize)
    })
    
    onBeforeUnmount(() => {
      window.removeEventListener('resize', handleResize)
      dailyChartInstance?.dispose()
      contextChartInstance?.dispose()
    })
    
    return {
      dailyChart,
      contextChart,
      topWords,
      userStats
    }
  }
}
</script>

<style scoped>
.dialect-stats {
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

h2 {
  margin-bottom: 20px;
  color: #303133;
}

h3 {
  color: #606266;
  margin-bottom: 15px;
}
</style> 
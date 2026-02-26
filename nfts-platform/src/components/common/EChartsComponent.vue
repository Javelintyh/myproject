<template>
  <div ref="chartRef" :style="{ width: '100%', height: height }"></div>
</template>

<script>
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import * as echarts from 'echarts'

export default {
  name: 'EChartsComponent',
  props: {
    option: {
      type: Object,
      required: true
    },
    height: {
      type: String,
      default: '300px'
    },
    theme: {
      type: String,
      default: 'default'
    }
  },
  setup(props) {
    const chartRef = ref()
    let chartInstance = null
    
    const initChart = () => {
      if (chartRef.value) {
        chartInstance = echarts.init(chartRef.value, props.theme)
        chartInstance.setOption(props.option)
      }
    }
    
    const resizeChart = () => {
      if (chartInstance) {
        chartInstance.resize()
      }
    }
    
    const updateChart = () => {
      if (chartInstance) {
        chartInstance.setOption(props.option, true)
      }
    }
    
    onMounted(() => {
      nextTick(() => {
        initChart()
        window.addEventListener('resize', resizeChart)
      })
    })
    
    onUnmounted(() => {
      if (chartInstance) {
        chartInstance.dispose()
        chartInstance = null
      }
      window.removeEventListener('resize', resizeChart)
    })
    
    watch(
      () => props.option,
      () => {
        updateChart()
      },
      { deep: true }
    )
    
    return {
      chartRef
    }
  }
}
</script>

<style scoped>
/* ECharts组件样式 */
</style>

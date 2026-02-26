<template>
  <MobileContainer>
    <PageHeader title="产品溯源详情" />
    
    <div class="traceability-container" v-loading="loading">
      <div v-if="traceabilityData" class="traceability-content">
        <!-- 产品信息 -->
        <div class="info-section">
          <h3>产品信息</h3>
          <div class="info-item">
            <span class="label">溯源码：</span>
            <span class="value source-code">{{ traceabilityData.sourceId || traceabilityData.retaBatch?.sourceId }}</span>
            <el-button size="small" type="primary" @click="copySourceId">复制</el-button>
          </div>
          <div class="info-item">
            <span class="label">产品类型：</span>
            <span class="value">{{ traceabilityData.type }}</span>
          </div>
        </div>

        <!-- 溯源链条 -->
        <div class="trace-chain">
          <h3>溯源链条</h3>
          
          <!-- 养殖环节 -->
          <div class="trace-item" v-if="traceabilityData.farm || traceabilityData.farmBatch">
            <div class="trace-header">
              <div class="trace-icon farm-icon">🐷</div>
              <div class="trace-title">养殖环节</div>
            </div>
            <div class="trace-content">
              <div class="trace-info">
                <div class="info-row">
                  <span class="label">企业名称：</span>
                  <span class="value">{{ traceabilityData.farm?.name }}</span>
                </div>
                <div class="info-row">
                  <span class="label">批号：</span>
                  <span class="value">{{ traceabilityData.farmBatch?.batchId || traceabilityData.farmBatch?.batch_id }}</span>
                </div>
                <div class="info-row">
                  <span class="label">产品类型：</span>
                  <span class="value">{{ traceabilityData.farmBatch?.type }}</span>
                </div>
                <div class="info-row">
                  <span class="label">批号日期：</span>
                  <span class="value">{{ traceabilityData.farmBatch?.batchDate || traceabilityData.farmBatch?.batch_date }}</span>
                </div>
              </div>
            </div>
          </div>

          <!-- 屠宰环节 -->
          <div class="trace-item" v-if="traceabilityData.slau || traceabilityData.slauBatch">
            <div class="trace-header">
              <div class="trace-icon slau-icon">🔪</div>
              <div class="trace-title">屠宰环节</div>
            </div>
            <div class="trace-content">
              <div class="trace-info">
                <div class="info-row">
                  <span class="label">企业名称：</span>
                  <span class="value">{{ traceabilityData.slau?.name }}</span>
                </div>
                <div class="info-row">
                  <span class="label">批号：</span>
                  <span class="value">{{ traceabilityData.slauBatch?.batchId || traceabilityData.slauBatch?.batch_id }}</span>
                </div>
                <div class="info-row">
                  <span class="label">产品类型：</span>
                  <span class="value">{{ traceabilityData.slauBatch?.type }}</span>
                </div>
                <div class="info-row">
                  <span class="label">批号日期：</span>
                  <span class="value">{{ traceabilityData.slauBatch?.batchDate || traceabilityData.slauBatch?.batch_date }}</span>
                </div>
              </div>
            </div>
          </div>

          <!-- 批发环节 -->
          <div class="trace-item" v-if="traceabilityData.whol || traceabilityData.wholBatch">
            <div class="trace-header">
              <div class="trace-icon whol-icon">🚚</div>
              <div class="trace-title">批发环节</div>
            </div>
            <div class="trace-content">
              <div class="trace-info">
                <div class="info-row">
                  <span class="label">企业名称：</span>
                  <span class="value">{{ traceabilityData.whol?.name }}</span>
                </div>
                <div class="info-row">
                  <span class="label">批号：</span>
                  <span class="value">{{ traceabilityData.wholBatch?.batchId || traceabilityData.wholBatch?.batch_id }}</span>
                </div>
                <div class="info-row">
                  <span class="label">产品类型：</span>
                  <span class="value">{{ traceabilityData.wholBatch?.type }}</span>
                </div>
                <div class="info-row">
                  <span class="label">批号日期：</span>
                  <span class="value">{{ traceabilityData.wholBatch?.batchDate || traceabilityData.wholBatch?.batch_date }}</span>
                </div>
              </div>
            </div>
          </div>

          <!-- 零售环节 -->
          <div class="trace-item" v-if="traceabilityData.reta || traceabilityData.retaBatch">
            <div class="trace-header">
              <div class="trace-icon reta-icon">🏪</div>
              <div class="trace-title">零售环节</div>
            </div>
            <div class="trace-content">
              <div class="trace-info">
                <div class="info-row">
                  <span class="label">企业名称：</span>
                  <span class="value">{{ traceabilityData.reta?.name }}</span>
                </div>
                <div class="info-row">
                  <span class="label">批号：</span>
                  <span class="value">{{ traceabilityData.retaBatch?.batchId || traceabilityData.retaBatch?.batch_id }}</span>
                </div>
                <div class="info-row">
                  <span class="label">产品类型：</span>
                  <span class="value">{{ traceabilityData.retaBatch?.type }}</span>
                </div>
                <div class="info-row">
                  <span class="label">批号日期：</span>
                  <span class="value">{{ traceabilityData.retaBatch?.batchDate || traceabilityData.retaBatch?.batch_date }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 操作按钮 -->
        <div class="action-section">
          <el-button @click="goBack">返回</el-button>
        </div>
      </div>

      <div v-else-if="!loading" class="no-data">
        <el-empty description="未找到溯源信息" />
      </div>
    </div>

    <BottomNavigation :items="consumerNav" />
  </MobileContainer>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import MobileContainer from '@/components/common/MobileContainer.vue'
import PageHeader from '@/components/common/PageHeader.vue'
import BottomNavigation from '@/components/common/BottomNavigation.vue'
import { consumerAPI } from '@/api/consumer'

export default {
  name: 'TraceabilityDetail',
  components: {
    MobileContainer,
    PageHeader,
    BottomNavigation
  },
  setup() {
    const route = useRoute()
    const router = useRouter()
    const loading = ref(false)
    const traceabilityData = ref(null)
    const consumerNav = [
      { name: 'consumer-home', path: '/consumer/home', label: '首页', icon: 'el-icon-house' },
      { name: 'consumer-home-query', path: '/consumer/home', label: '查询', icon: 'el-icon-search' }
    ]

    const loadTraceabilityData = async () => {
      try {
        loading.value = true
        const sourceId = route.params.code
        const response = await consumerAPI.getTraceabilityInfo(sourceId)
        
        if (response.code === 200 || response.code === 0) {
          // 兼容两种后端返回结构：分段结构(farm/slau/whol/reta 以及对应 *Batch) 与扁平结构
          const data = response.data
          if (data) {
            const farmBatch   = data.farmBatch || data.farm_batch || data.farm?.batch || null
            const slauBatch   = data.slauBatch || data.slau_batch || data.slau?.batch || null
            const wholBatch   = data.wholBatch || data.whol_batch || data.whol?.batch || null
            const retaBatch   = data.retaBatch || data.reta_batch || data.reta?.batch || null

            traceabilityData.value = {
              // 溯源码优先从零售批次取，其次扁平字段
              sourceId: (retaBatch && (retaBatch.sourceId || retaBatch.source_id)) || data.sourceId || data.source_id || null,
              // 类型优先从最新环节批次取，向上回退
              type: (retaBatch && retaBatch.type) || (wholBatch && wholBatch.type) || (slauBatch && slauBatch.type) || (farmBatch && farmBatch.type) || data.type || null,
              farm: data.farm || null,
              slau: data.slau || null,
              whol: data.whol || null,
              reta: data.reta || null,
              farmBatch,
              slauBatch,
              wholBatch,
              retaBatch
            }
          } else {
            traceabilityData.value = null
          }
        } else {
          ElMessage.error(response.message || '查询失败')
        }
      } catch (error) {
        console.error('查询溯源信息失败:', error)
        ElMessage.error('查询失败，请检查溯源码是否正确')
      } finally {
        loading.value = false
      }
    }


    const copySourceId = async () => {
      try {
        const sourceId = traceabilityData.value?.sourceId || traceabilityData.value?.retaBatch?.sourceId
        if (!sourceId) {
          ElMessage.error('暂无溯源码可复制')
          return
        }
        await navigator.clipboard.writeText(sourceId)
        ElMessage.success('溯源码已复制')
      } catch (e) {
        ElMessage.error('复制失败')
      }
    }

    const goBack = () => {
      router.push('/consumer/home')
    }

    onMounted(() => {
      loadTraceabilityData()
    })

    return {
      loading,
      traceabilityData,
      copySourceId,
      goBack,
      consumerNav
    }
  }
}
</script>

<style scoped>
.traceability-container {
  padding: 20px;
  background: white;
  margin-bottom: 10px;
}

.traceability-content {
  max-width: 800px;
  margin: 0 auto;
}

.info-section {
  margin-bottom: 30px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
}

.info-section h3 {
  margin: 0 0 15px 0;
  color: #333;
  font-size: 18px;
}

.info-item {
  display: flex;
  margin-bottom: 10px;
}

.label {
  font-weight: 600;
  color: #666;
  min-width: 80px;
}

.value {
  color: #333;
}

.source-code {
  font-family: monospace;
  color: #409eff;
  font-weight: 600;
}

.trace-chain {
  margin-bottom: 30px;
}

.trace-chain h3 {
  margin: 0 0 20px 0;
  color: #333;
  font-size: 18px;
}

.trace-item {
  margin-bottom: 20px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
}

.trace-header {
  display: flex;
  align-items: center;
  padding: 15px 20px;
  background: #f5f7fa;
  border-bottom: 1px solid #e4e7ed;
}

.trace-icon {
  font-size: 24px;
  margin-right: 15px;
}

.trace-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.trace-content {
  padding: 20px;
}

.trace-info {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.info-row {
  display: flex;
  margin-bottom: 8px;
}

.info-row .label {
  min-width: 80px;
  font-weight: 500;
  color: #666;
}

.info-row .value {
  color: #333;
}

.action-section {
  text-align: center;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
}

.action-section .el-button {
  margin: 0 10px;
}

.no-data {
  text-align: center;
  padding: 40px 20px;
}

@media (max-width: 768px) {
  .trace-info {
    grid-template-columns: 1fr;
  }
  
  .info-row {
    flex-direction: column;
  }
  
  .info-row .label {
    min-width: auto;
    margin-bottom: 5px;
  }
}
</style>
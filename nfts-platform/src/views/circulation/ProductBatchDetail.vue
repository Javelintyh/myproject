<template>
  <MobileContainer>
    <PageHeader 
      title="批号详情" 
      :show-back="true" 
    />
    
    <div v-if="loading" class="loading-container">
      <el-icon class="is-loading"><Loading /></el-icon>
      <p>加载中...</p>
    </div>
    
    <div v-else class="detail-container">
      <!-- 基本信息 -->
      <el-card class="detail-card">
        <template #header>
          <div class="card-header">
            <span>基本信息</span>
            <el-tag :type="getStateTagType(batchDetail.state)">{{ getStateText(batchDetail.state) }}</el-tag>
          </div>
        </template>
        
        <div class="detail-item">
          <span class="label">批号:</span>
          <span class="value">{{ batchDetail.batchId || batchDetail.batch_id }}</span>
        </div>
        
        <div class="detail-item">
          <span class="label">产品类型:</span>
          <span class="value">{{ batchDetail.type }}</span>
        </div>
        
        <div class="detail-item">
          <span class="label">批号日期:</span>
          <span class="value">{{ batchDetail.batchDate || batchDetail.batch_date }}</span>
        </div>
        
        <!-- 养殖批号特有字段 -->
        <div v-if="batchDetail.acqId" class="detail-item">
          <span class="label">检疫证号:</span>
          <span class="value">{{ batchDetail.acqId }}</span>
        </div>
        
        <!-- 屠宰批号特有字段 -->
        <div v-if="batchDetail.quaId" class="detail-item">
          <span class="label">检疫证号:</span>
          <span class="value">{{ batchDetail.quaId }}</span>
        </div>
        
        <div v-if="batchDetail.testName || batchDetail.test_name" class="detail-item">
          <span class="label">检疫员:</span>
          <span class="value">{{ batchDetail.testName || batchDetail.test_name }}</span>
        </div>
        
        <!-- 零售批号特有字段 - 溯源码 -->
        <div v-if="batchDetail.sourceId || batchDetail.source_id" class="detail-item">
          <span class="label">溯源码:</span>
          <div class="value-with-copy">
            <span class="value code-text">{{ batchDetail.sourceId || batchDetail.source_id }}</span>
            <el-button 
              size="small" 
              type="primary" 
              :icon="DocumentCopy"
              @click="copyToClipboard(batchDetail.sourceId || batchDetail.source_id, '溯源码')"
            >
              复制
            </el-button>
          </div>
        </div>
        
        
        <!-- 通用字段 -->
        <div v-if="batchDetail.fbId || batchDetail.fb_id" class="detail-item">
          <span class="label">关联养殖批号ID:</span>
          <span class="value">{{ batchDetail.fbId || batchDetail.fb_id }}</span>
        </div>
        
        <div v-if="batchDetail.sbId || batchDetail.sb_id" class="detail-item">
          <span class="label">关联屠宰批号ID:</span>
          <span class="value">{{ batchDetail.sbId || batchDetail.sb_id }}</span>
        </div>
        
        <div v-if="batchDetail.wbId || batchDetail.wb_id" class="detail-item">
          <span class="label">关联批发批号ID:</span>
          <span class="value">{{ batchDetail.wbId || batchDetail.wb_id }}</span>
        </div>
      </el-card>
      
      <!-- 操作按钮 -->
      <div class="action-buttons">
        <el-button type="primary" size="large" @click="goBack">返回列表</el-button>
      </div>
    </div>
    
    <BottomNavigation />
  </MobileContainer>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Loading, DocumentCopy } from '@element-plus/icons-vue'
import MobileContainer from '@/components/common/MobileContainer.vue'
import PageHeader from '@/components/common/PageHeader.vue'
import BottomNavigation from '@/components/common/BottomNavigation.vue'
import { farmBatchAPI, slauBatchAPI, wholBatchAPI, retaBatchAPI } from '@/api/circulation'

export default {
  name: 'ProductBatchDetail',
  components: {
    MobileContainer,
    PageHeader,
    BottomNavigation,
    Loading
  },
  setup() {
    const route = useRoute()
    const router = useRouter()
    const loading = ref(false)
    const batchDetail = ref({})
    
    // 从路由参数获取批号类型和ID
    const batchType = route.params.type // farm/slau/whol/reta
    const batchId = route.params.id
    
    const loadDetail = async () => {
      try {
        loading.value = true
        let response
        
        console.log('🔍 加载批号详情, type:', batchType, 'id:', batchId)
        
        switch (batchType) {
          case 'farm':
            response = await farmBatchAPI.getDetail(batchId)
            break
          case 'slau':
            response = await slauBatchAPI.getDetail(batchId)
            break
          case 'whol':
            response = await wholBatchAPI.getDetail(batchId)
            break
          case 'reta':
            response = await retaBatchAPI.getDetail(batchId)
            break
          default:
            throw new Error('未知的批号类型')
        }
        
        console.log('📦 API响应:', response)
        
        if (response.code === 0) {
          batchDetail.value = response.data
          console.log('✅ 批号详情:', batchDetail.value)
        } else {
          console.error('❌ API返回错误:', response.message)
          ElMessage.error(response.message || '加载详情失败')
        }
      } catch (error) {
        console.error('❌ 加载详情失败:', error)
        ElMessage.error('加载详情失败')
      } finally {
        loading.value = false
      }
    }
    
    const getStateTagType = (state) => {
      switch (state) {
        case 0: return 'info'      // 草稿
        case 1: return 'warning'   // 待确认
        case 2: return 'success'   // 已确认
        default: return 'default'
      }
    }
    
    const getStateText = (state) => {
      switch (state) {
        case 0: return '草稿'
        case 1: return '待确认'
        case 2: return '已确认'
        default: return '未知'
      }
    }
    
    const goBack = () => {
      router.back()
    }
    
    const copyToClipboard = async (text, label) => {
      try {
        if (!text) {
          ElMessage.error('暂无可复制内容')
          return
        }
        if (navigator && navigator.clipboard && navigator.clipboard.writeText) {
          await navigator.clipboard.writeText(String(text))
        } else {
          const textarea = document.createElement('textarea')
          textarea.value = String(text)
          textarea.style.position = 'fixed'
          textarea.style.opacity = '0'
          document.body.appendChild(textarea)
          textarea.focus()
          textarea.select()
          document.execCommand('copy')
          document.body.removeChild(textarea)
        }
        ElMessage.success((label || '内容') + '已复制')
      } catch (e) {
        ElMessage.error('复制失败')
      }
    }

    onMounted(() => {
      loadDetail()
    })
    
    return {
      loading,
      batchDetail,
      getStateTagType,
      getStateText,
      goBack,
      copyToClipboard,
      DocumentCopy
    }
  }
}
</script>

<style scoped>
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
  color: #666;
}

.loading-container .el-icon {
  font-size: 48px;
  margin-bottom: 16px;
  color: #409eff;
}

.detail-container {
  padding: 16px 16px 100px 16px;
}

.detail-card {
  margin-bottom: 16px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
}

.detail-item {
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  align-items: flex-start;
}

.detail-item:last-child {
  border-bottom: none;
}

.label {
  font-weight: 600;
  color: #333;
  min-width: 140px;
  margin-right: 16px;
}

.value {
  color: #666;
  flex: 1;
  word-break: break-all;
}

.code-text {
  font-family: 'Courier New', monospace;
  background: #f5f7fa;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 13px;
  color: #409eff;
}

.action-buttons {
  padding: 16px;
  text-align: center;
}

.status-tag {
  padding: 4px 12px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 500;
}

.status-new {
  background: #e3f2fd;
  color: #1976d2;
}

.status-pending {
  background: #fff3e0;
  color: #f57c00;
}

.status-confirmed {
  background: #e8f5e8;
  color: #388e3c;
}

/* 响应式设计 */
@media (max-width: 480px) {
  .product-detail {
    margin: 8px;
  }
  
  .detail-item {
    padding: 12px;
    flex-direction: column;
    align-items: flex-start;
  }
  
  .label {
    min-width: auto;
    margin-right: 0;
    margin-bottom: 4px;
    font-size: 14px;
  }
  
  .value {
    font-size: 14px;
  }
}
</style>

<template>
  <MobileContainer>
    <PageHeader 
      title="养殖批号详情" 
      :show-back="true"
    >
      <template #right>
        <el-button 
          type="primary" 
          size="small" 
          @click="handleEdit"
        >
          编辑
        </el-button>
      </template>
    </PageHeader>
    
    <div class="detail-container" v-if="batchDetail">
      <div class="detail-section">
        <div class="section-title">基本信息</div>
        <div class="info-grid">
          <div class="info-item">
            <label>批号：</label>
            <span>{{ batchDetail.batchId }}</span>
          </div>
          <div class="info-item">
            <label>产品类型：</label>
            <span>{{ batchDetail.type }}</span>
          </div>
          <div class="info-item">
            <label>检疫证号：</label>
            <span>{{ batchDetail.acqId }}</span>
          </div>
          <div class="info-item">
            <label>检疫员：</label>
            <span>{{ batchDetail.testName }}</span>
          </div>
          <div class="info-item">
            <label>批号日期：</label>
            <span>{{ batchDetail.batchDate }}</span>
          </div>
          <div class="info-item">
            <label>状态：</label>
            <el-tag :type="getStateTagType(batchDetail.state)">
              {{ getStateText(batchDetail.state) }}
            </el-tag>
          </div>
        </div>
      </div>
      
      <div class="detail-section">
        <div class="section-title">操作记录</div>
        <div class="operation-list">
          <div class="operation-item">
            <div class="operation-time">{{ batchDetail.createTime }}</div>
            <div class="operation-desc">批号创建</div>
          </div>
          <div class="operation-item" v-if="batchDetail.publishTime">
            <div class="operation-time">{{ batchDetail.publishTime }}</div>
            <div class="operation-desc">批号发布</div>
          </div>
        </div>
      </div>
    </div>
    
    <div class="loading-section" v-else-if="loading">
      <el-icon class="loading-icon"><Loading /></el-icon>
      <div class="loading-text">加载中...</div>
    </div>
    
    <div class="error-section" v-else>
      <el-icon class="error-icon"><Warning /></el-icon>
      <div class="error-text">加载失败</div>
    </div>
  </MobileContainer>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Loading, Warning } from '@element-plus/icons-vue'
import MobileContainer from '@/components/common/MobileContainer.vue'
import PageHeader from '@/components/common/PageHeader.vue'
import { farmBatchAPI } from '@/api/circulation'

export default {
  name: 'FarmBatchDetail',
  components: {
    MobileContainer,
    PageHeader,
    Loading,
    Warning
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    const loading = ref(false)
    const batchDetail = ref(null)
    
    // 获取状态标签类型
    const getStateTagType = (state) => {
      const typeMap = {
        0: 'info',     // 草稿
        1: 'warning',  // 待确认
        2: 'success'   // 已确认
      }
      return typeMap[state] || 'default'
    }
    
    // 获取状态文本
    const getStateText = (state) => {
      const textMap = {
        0: '草稿',
        1: '待确认',
        2: '已确认'
      }
      return textMap[state] || '未知'
    }
    
    // 加载批号详情
    const loadBatchDetail = async () => {
      try {
        loading.value = true
        const id = route.params.id
        const response = await farmBatchAPI.getDetail(id)
        if (response.code === 200) {
          batchDetail.value = response.data
        } else {
          ElMessage.error(response.message || '加载失败')
        }
      } catch (error) {
        console.error('加载批号详情失败:', error)
        ElMessage.error('加载批号详情失败')
      } finally {
        loading.value = false
      }
    }
    
    // 编辑
    const handleEdit = () => {
      router.push(`/circulation/farm/batch/edit/${route.params.id}`)
    }
    
    onMounted(() => {
      loadBatchDetail()
    })
    
    return {
      loading,
      batchDetail,
      getStateTagType,
      getStateText,
      handleEdit
    }
  }
}
</script>

<style scoped>
.detail-container {
  padding: 16px;
}

.detail-section {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  margin-bottom: 16px;
  overflow: hidden;
}

.section-title {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 16px 20px;
  font-size: 16px;
  font-weight: 600;
}

.info-grid {
  padding: 20px;
  display: grid;
  gap: 16px;
}

.info-item {
  display: flex;
  align-items: center;
}

.info-item label {
  font-weight: 600;
  color: #333;
  min-width: 80px;
  margin-right: 8px;
}

.info-item span {
  color: #666;
  flex: 1;
}

.operation-list {
  padding: 20px;
}

.operation-item {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.operation-item:last-child {
  border-bottom: none;
}

.operation-time {
  font-size: 12px;
  color: #999;
  min-width: 120px;
  margin-right: 16px;
}

.operation-desc {
  color: #333;
  flex: 1;
}

.loading-section,
.error-section {
  text-align: center;
  padding: 60px 20px;
  background: white;
  margin: 16px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.loading-icon,
.error-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.loading-icon {
  color: #667eea;
  animation: spin 1s linear infinite;
}

.error-icon {
  color: #f56565;
}

.loading-text,
.error-text {
  font-size: 16px;
  color: #666;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

@media (max-width: 768px) {
  .detail-container {
    padding: 8px;
  }
  
  .info-grid {
    padding: 16px;
  }
  
  .operation-list {
    padding: 16px;
  }
}
</style>





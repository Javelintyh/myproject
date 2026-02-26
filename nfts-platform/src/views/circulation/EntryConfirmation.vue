<template>
  <MobileContainer>
    <PageHeader 
      title="下游企业进场确认" 
      :show-back="true" 
      back-to="/circulation/home" 
    />
    
    <div v-if="loading" class="loading-container">
      <el-icon class="is-loading"><Loading /></el-icon>
      <p>加载中...</p>
    </div>
    
    <div v-else class="confirmation-container">
      <!-- 状态标签页 -->
      <div class="tabs-container">
        <el-tabs v-model="activeTab" @tab-change="handleTabChange">
          <el-tab-pane label="待确认" name="pending"></el-tab-pane>
          <el-tab-pane label="已确认" name="confirmed"></el-tab-pane>
          <el-tab-pane label="全部" name="all"></el-tab-pane>
        </el-tabs>
      </div>
      
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="searchName"
          placeholder="搜索下游企业名称"
          clearable
          @clear="loadList"
        >
          <template #append>
            <el-button icon="Search" @click="handleSearch">搜索</el-button>
          </template>
        </el-input>
      </div>
      
      <!-- 批号列表 -->
      <div class="list-container">
        <el-empty v-if="displayList.length === 0" :description="getEmptyText()" />
        
        <el-card v-for="item in displayList" :key="item.id" class="batch-card">
          <div class="card-header">
            <h3>{{ item.downstreamName || item.name || '未知企业' }}</h3>
            <el-tag :type="getStatusTagType(item.state)">{{ getStatusText(item.state) }}</el-tag>
          </div>
          
          <div class="batch-info">
            <div class="info-row">
              <span class="label">下游批号:</span>
              <span class="value">{{ item.batch_id || item.batchId }}</span>
            </div>
            <div class="info-row">
              <span class="label">产品类型:</span>
              <span class="value">{{ item.type }}</span>
            </div>
            <div class="info-row">
              <span class="label">批号日期:</span>
              <span class="value">{{ item.batch_date || item.batchDate }}</span>
            </div>
            <div class="info-row">
              <span class="label">关联上游批号:</span>
              <span class="value">{{ item.upstreamBatchId || item.upstream_batch_id || '-' }}</span>
            </div>
          </div>
          
          <div class="actions">
            <el-button 
              v-if="item.state === 1" 
              type="primary" 
              @click="handleConfirm(item)"
            >
              确认
            </el-button>
            <el-button 
              v-if="item.state === 3" 
              type="danger" 
              @click="handleCancelConfirm(item)"
            >
              取消确认
            </el-button>
            <el-button @click="handleViewDetail(item)">
              查看详情
            </el-button>
          </div>
        </el-card>
      </div>
    </div>
    
    <BottomNavigation />
  </MobileContainer>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import MobileContainer from '@/components/common/MobileContainer.vue'
import PageHeader from '@/components/common/PageHeader.vue'
import BottomNavigation from '@/components/common/BottomNavigation.vue'
import { upstreamConfirmAPI, menuAPI } from '@/api/circulation'

export default {
  name: 'EntryConfirmation',
  components: {
    MobileContainer,
    PageHeader,
    BottomNavigation,
    Loading
  },
  setup() {
    const router = useRouter()
    const loading = ref(false)
    const searchName = ref('')
    const activeTab = ref('pending')
    const allList = ref([])
    const userType = ref(null)
    
    // 获取当前登录用户的企业类型
    const loadUserType = async () => {
      try {
        const response = await menuAPI.getMenu()
        if (response.code === 0) {
          userType.value = response.data.profile.type
        }
      } catch (error) {
        console.error('获取用户类型失败:', error)
      }
    }
    
    // 根据类型确定API接口
    const getApiMethod = () => {
      switch (userType.value) {
        case 1: return upstreamConfirmAPI.getSlauList // 养殖企业查看屠宰待确认
        case 2: return upstreamConfirmAPI.getWholList // 屠宰企业查看批发待确认
        case 3: return upstreamConfirmAPI.getRetaList // 批发企业查看零售待确认
        default: return null
      }
    }
    
    const getConfirmMethod = () => {
      switch (userType.value) {
        case 1: return upstreamConfirmAPI.confirmSlau
        case 2: return upstreamConfirmAPI.confirmWhol
        case 3: return upstreamConfirmAPI.confirmReta
        default: return null
      }
    }
    
    const getCancelMethod = () => {
      switch (userType.value) {
        case 1: return upstreamConfirmAPI.cancelSlau
        case 2: return upstreamConfirmAPI.cancelWhol
        case 3: return upstreamConfirmAPI.cancelReta
        default: return null
      }
    }
    
    // 根据标签页过滤列表
    const displayList = computed(() => {
      console.log('🎯 计算displayList, activeTab:', activeTab.value, 'allList长度:', allList.value.length)
      
      let filtered = allList.value
      
      // 按标签页筛选
      if (activeTab.value === 'pending') {
        filtered = filtered.filter(item => item.state === 1)
        console.log('📌 筛选待确认(state=1), 结果数量:', filtered.length)
      } else if (activeTab.value === 'confirmed') {
        filtered = filtered.filter(item => item.state === 2)
        console.log('📌 筛选已确认(state=3), 结果数量:', filtered.length)
      }
      
      // 按搜索名称筛选
      if (searchName.value) {
        filtered = filtered.filter(item => {
          const name = item.downstreamName || item.name || ''
          return name.includes(searchName.value)
        })
        console.log('🔎 按名称筛选, 结果数量:', filtered.length)
      }
      
      console.log('✨ 最终displayList数量:', filtered.length)
      return filtered
    })
    
    const loadList = async () => {
      try {
        loading.value = true
        const apiMethod = getApiMethod()
        if (!apiMethod) {
          console.error('❌ 当前用户类型无法查看待确认列表, userType:', userType.value)
          ElMessage.error('当前用户类型无法查看待确认列表')
          return
        }
        
        console.log('🔍 开始加载列表, userType:', userType.value)
        
        // 按标签页决定向后端传递的状态筛选
        const params = { name: '', page: 0, size: 100 }
        if (activeTab.value === 'pending') {
          params.state = 1
        } else if (activeTab.value === 'confirmed') {
          params.state = 2
        }
        const response = await apiMethod(params)
        
        console.log('📦 API响应:', response)
        
        if (response.code === 0) {
          allList.value = response.data.items || []
          console.log('✅ 数据加载成功, 总数:', response.data.total, '条目数:', allList.value.length)
          console.log('📋 第一条数据:', allList.value[0])
        } else {
          console.error('❌ API返回错误:', response.message)
          ElMessage.error(response.message || '加载失败')
        }
      } catch (error) {
        console.error('❌ 加载列表失败:', error)
        ElMessage.error('加载失败')
        allList.value = []
      } finally {
        loading.value = false
      }
    }
    
    const handleTabChange = async (tabName) => {
      console.log('切换标签页:', tabName)
      await loadList()
    }
    
    const handleSearch = () => {
      // 搜索逻辑已通过computed实现
    }
    
    const handleConfirm = async (item) => {
      try {
        const enterpriseName = item.downstreamName || item.name || '该企业'
        const batchId = item.batch_id || item.batchId
        
        await ElMessageBox.confirm(
          `确认接收来自 ${enterpriseName} 的批号 ${batchId} 吗？确认后将${userType.value === 3 ? '自动生成溯源码' : '完成进场确认'}。`, 
          '确认操作', 
          {
            confirmButtonText: '确认',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )
        
        const confirmMethod = getConfirmMethod()
        if (!confirmMethod) {
          ElMessage.error('当前用户类型无法确认')
          return
        }
        
        const response = await confirmMethod(item.id)
        if (response.code === 0) {
          ElMessage.success(userType.value === 3 ? '确认成功，溯源码已生成' : '确认成功')
          await loadList() // 重新加载列表
        } else {
          ElMessage.error(response.message || '确认失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('确认失败:', error)
          ElMessage.error('确认失败')
        }
      }
    }
    
    // eslint-disable-next-line no-unused-vars
    const handleCancelConfirm = async (item) => {
      try {
        const enterpriseName = item.downstreamName || item.name || '该企业'
        const batchId = item.batch_id || item.batchId
        
        await ElMessageBox.confirm(
          `确定要取消确认来自 ${enterpriseName} 的批号 ${batchId} 吗？取消后该批号将重新变为待确认状态。`, 
          '取消确认操作', 
          {
            confirmButtonText: '确定取消',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )
        
        const cancelMethod = getCancelMethod()
        if (!cancelMethod) {
          ElMessage.error('当前用户类型无法取消确认')
          return
        }
        
        const response = await cancelMethod(item.id)
        if (response.code === 0) {
          ElMessage.success('取消确认成功')
          await loadList() // 重新加载列表
        } else {
          ElMessage.error(response.message || '取消确认失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('取消确认失败:', error)
          ElMessage.error('取消确认失败')
        }
      }
    }
    
    const handleViewDetail = (item) => {
      // 根据企业类型判断批号类型
      let batchType
      switch (userType.value) {
        case 1: batchType = 'slau'; break
        case 2: batchType = 'whol'; break
        case 3: batchType = 'reta'; break
        default: batchType = 'slau'
      }
      router.push(`/circulation/batch-detail/${batchType}/${item.id}`)
    }
    
    const getStatusTagType = (state) => {
      // 0=草稿,1=待确认,2=已确认
      if (state === 1) return 'warning'
      if (state === 2) return 'success'
      return 'default'
    }
    
    const getStatusText = (state) => {
      // 统一状态文本（0=草稿,1=待确认,2=已确认）
      if (state === 0) return '草稿'
      if (state === 1) return '待确认'
      if (state === 2) return '已确认'
      return '未知'
    }
    
    const getEmptyText = () => {
      if (activeTab.value === 'pending') return '暂无待确认批号'
      if (activeTab.value === 'confirmed') return '暂无已确认批号'
      return '暂无数据'
    }
    
    onMounted(async () => {
      await loadUserType()
      await loadList()
    })
    
    return {
      loading,
      searchName,
      activeTab,
      displayList,
      loadList,
      handleTabChange,
      handleSearch,
      handleConfirm,
      handleCancelConfirm,
      handleViewDetail,
      getStatusTagType,
      getStatusText,
      getEmptyText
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

.confirmation-container {
  padding: 0 16px 100px 16px;
}

.tabs-container {
  background: white;
  padding: 0 16px;
  margin: 0 -16px 16px -16px;
}

.search-bar {
  margin-bottom: 16px;
}

.list-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.batch-card {
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s;
}

.batch-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.card-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.batch-info {
  margin-bottom: 16px;
}

.info-row {
  display: flex;
  margin-bottom: 8px;
  font-size: 14px;
  line-height: 1.6;
}

.info-row:last-child {
  margin-bottom: 0;
}

.info-row .label {
  color: #666;
  min-width: 140px;
  margin-right: 8px;
}

.info-row .value {
  color: #333;
  font-weight: 500;
  flex: 1;
  word-break: break-all;
}

.info-row .value.code {
  font-family: 'Courier New', monospace;
  background: #f5f7fa;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .confirmation-container {
    padding: 12px 12px 100px 12px;
  }
  
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .card-header h3 {
    font-size: 16px;
  }
  
  .info-row {
    flex-direction: column;
    font-size: 13px;
  }
  
  .info-row .label {
    min-width: auto;
    margin-bottom: 4px;
    font-weight: 600;
  }
  
  .actions {
    flex-direction: column;
  }
  
  .actions .el-button {
    width: 100%;
  }
}
</style>

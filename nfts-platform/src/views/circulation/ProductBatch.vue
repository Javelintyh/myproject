<template>
  <MobileContainer :show-bottom-nav="true">
    <PageHeader 
      title="产品批号管理" 
      :show-back="true" 
      back-to="/circulation/home" 
    />
    
    <!-- 顶部占位图 -->
    <PlaceholderImage height="200px" />
    
    <!-- 状态筛选 -->
    <div class="status-filter">
      <el-radio-group v-model="currentStatus" @change="handleStatusChange">
        <el-radio-button label="new">新建</el-radio-button>
        <el-radio-button label="pending">待确认</el-radio-button>
        <el-radio-button label="confirmed">已确认</el-radio-button>
      </el-radio-group>
    </div>
    
    <!-- 产品批号列表 -->
    <div class="product-list">
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <el-icon class="loading-icon"><Loading /></el-icon>
        <div class="loading-text">加载中...</div>
      </div>
      
      <!-- 产品列表 -->
      <div 
        v-else-if="filteredProductList.length > 0"
        v-for="item in filteredProductList" 
        :key="item.id" 
        class="product-item"
        @click="goToDetail(item.id)"
      >
        <div class="item-date">
          <div class="date-number">{{ item.dateNumber }}</div>
          <div class="date-month">{{ item.month }}</div>
        </div>
        
        <div class="item-content">
          <div class="item-info">
            <div class="info-row">
              <span class="label">产品批号:</span>
              <span class="value">{{ item.batchNumber }}</span>
            </div>
            <div class="info-row">
              <span class="label">品种:</span>
              <span class="value">{{ item.variety }}</span>
            </div>
            <div class="info-row">
              <span class="label">批号日期:</span>
              <span class="value">{{ item.batchDate }}</span>
            </div>
          </div>
          
          <div class="item-actions">
            <el-button 
              v-if="currentStatus === 'confirmed'"
              type="danger" 
              size="small" 
              round
              @click.stop="handleUnpublish(item.id)"
            >
              下架
            </el-button>
            <div v-else class="action-icons">
              <el-icon class="action-icon"><Edit /></el-icon>
              <el-icon class="action-icon"><View /></el-icon>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 空状态 -->
      <div v-else class="empty-state">
        <el-icon class="empty-icon"><Document /></el-icon>
        <div class="empty-text">{{ getEmptyText() }}</div>
        <div class="empty-tip">点击右上角"+"按钮创建新的产品批号</div>
      </div>
    </div>
    
    <!-- 分页控件 -->
    <div v-if="totalPages > 1" class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="productList.filter(item => {
          switch (currentStatus) {
            case 'new': return item.status === 'new'
            case 'pending': return item.status === 'pending'
            case 'confirmed': return item.status === 'confirmed'
            default: return true
          }
        }).length"
        layout="prev, pager, next"
        :pager-count="3"
        small
        background
      />
    </div>
    
    <BottomNavigation />
  </MobileContainer>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading, Document, Edit, View } from '@element-plus/icons-vue'
import MobileContainer from '@/components/common/MobileContainer.vue'
import PageHeader from '@/components/common/PageHeader.vue'
import PlaceholderImage from '@/components/common/PlaceholderImage.vue'
import BottomNavigation from '@/components/common/BottomNavigation.vue'
// import { productBatchAPI } from '@/api/circulation'

export default {
  name: 'ProductBatch',
  components: {
    MobileContainer,
    PageHeader,
    PlaceholderImage,
    BottomNavigation
  },
  setup() {
    const router = useRouter()
    const currentStatus = ref('new')
    const productList = ref([])
    const loading = ref(false)
    const currentPage = ref(1)
    const pageSize = ref(5) // 每页显示5条数据
    
    // 模拟数据 - 限制显示个数
    const mockData = [
      {
        id: 1,
        dateNumber: '02',
        month: '8月',
        batchNumber: '3216546',
        variety: '生猪',
        batchDate: '2023-09-01',
        status: 'new'
      },
      {
        id: 2,
        dateNumber: '03',
        month: '8月',
        batchNumber: '3216547',
        variety: '猪胴体',
        batchDate: '2023-09-01',
        status: 'new'
      },
      {
        id: 3,
        dateNumber: '04',
        month: '8月',
        batchNumber: '3216548',
        variety: '猪胴体',
        batchDate: '2023-09-01',
        status: 'pending'
      },
      {
        id: 4,
        dateNumber: '05',
        month: '8月',
        batchNumber: '3216549',
        variety: '牛肉',
        batchDate: '2023-09-01',
        status: 'confirmed'
      }
    ]
    
    const filteredProductList = computed(() => {
      const filtered = productList.value.filter(item => {
        switch (currentStatus.value) {
          case 'new':
            return item.status === 'new'
          case 'pending':
            return item.status === 'pending'
          case 'confirmed':
            return item.status === 'confirmed'
          default:
            return true
        }
      })
      
      // 分页处理：只显示当前页的数据
      const start = (currentPage.value - 1) * pageSize.value
      const end = start + pageSize.value
      return filtered.slice(start, end)
    })
    
    const totalPages = computed(() => {
      const filtered = productList.value.filter(item => {
        switch (currentStatus.value) {
          case 'new':
            return item.status === 'new'
          case 'pending':
            return item.status === 'pending'
          case 'confirmed':
            return item.status === 'confirmed'
          default:
            return true
        }
      })
      return Math.ceil(filtered.length / pageSize.value)
    })
    
    const loadProductList = async () => {
      try {
        loading.value = true
        // 这里应该调用真实的API
        // const response = await productBatchAPI.getList({ status: currentStatus.value })
        // productList.value = response.data
        
        // 使用模拟数据
        productList.value = mockData
      } catch (error) {
        console.error('加载产品批号列表失败:', error)
        ElMessage.error('加载数据失败')
      } finally {
        loading.value = false
      }
    }
    
    const handleStatusChange = () => {
      currentPage.value = 1 // 切换状态时重置到第一页
      loadProductList()
    }
    
    const goToDetail = (id) => {
      router.push(`/circulation/product-batch/detail/${id}`)
    }
    
    const handleUnpublish = async (id) => {
      try {
        await ElMessageBox.confirm('确定要下架这个产品批号吗？', '确认下架', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        // 调用下架API
        // await productBatchAPI.unpublish(id)
        
        ElMessage.success('下架成功')
        loadProductList()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('下架失败:', error)
          ElMessage.error('下架失败')
        }
      }
    }
    
    const getEmptyText = () => {
      switch (currentStatus.value) {
        case 'new':
          return '暂无新建的产品批号'
        case 'pending':
          return '暂无待确认的产品批号'
        case 'confirmed':
          return '暂无已确认的产品批号'
        default:
          return '暂无产品批号'
      }
    }
    
    onMounted(() => {
      loadProductList()
    })
    
    return {
      currentStatus,
      productList,
      filteredProductList,
      loading,
      currentPage,
      pageSize,
      totalPages,
      handleStatusChange,
      goToDetail,
      handleUnpublish,
      getEmptyText
    }
  }
}
</script>

<style scoped>
/* 全局滚动优化 */
* {
  scroll-behavior: smooth;
}

/* 确保页面有足够的底部空间 */
.mobile-container {
  min-height: 100vh;
  padding-bottom: 80px; /* 简单添加底部间距 */
}

.status-filter {
  padding: 16px;
  background: white;
  margin: 16px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.status-filter .el-radio-group {
  width: 100%;
  display: flex;
  justify-content: space-between;
}

.status-filter .el-radio-button {
  flex: 1;
}

.status-filter .el-radio-button__inner {
  width: 100%;
  border-radius: 8px;
  border: 1px solid #ddd;
  background: white;
  color: #666;
  font-weight: 500;
}

.status-filter .el-radio-button__original-radio:checked + .el-radio-button__inner {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: #667eea;
  color: white;
}

.product-list {
  padding: 0 16px 100px 16px; /* 简单添加底部内边距 */
}

.product-item {
  background: white;
  margin-bottom: 12px;
  padding: 16px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid transparent;
}

.product-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
  border-color: #667eea;
}

.product-item:active {
  transform: translateY(0);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 最后一个产品项添加底部间距 */
.product-item:last-child {
  margin-bottom: 20px;
}

.item-date {
  margin-right: 16px;
  text-align: center;
  min-width: 60px;
}

.date-number {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  line-height: 1;
}

.date-month {
  font-size: 12px;
  color: #666;
  margin-top: 4px;
}

.item-content {
  flex: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.item-info {
  flex: 1;
}

.info-row {
  display: flex;
  margin-bottom: 4px;
  font-size: 14px;
}

.info-row:last-child {
  margin-bottom: 0;
}

.label {
  color: #666;
  margin-right: 8px;
  min-width: 60px;
}

.value {
  color: #333;
  font-weight: 500;
}

.item-actions {
  margin-left: 16px;
}

.action-icons {
  display: flex;
  gap: 8px;
}

.action-icon {
  width: 32px;
  height: 32px;
  background: #f5f5f5;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #666;
  cursor: pointer;
  transition: all 0.3s;
}

.action-icon:hover {
  background: #e0e0e0;
  color: #333;
}

/* 加载状态样式 */
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #666;
}

.loading-icon {
  font-size: 32px;
  animation: spin 1s linear infinite;
  margin-bottom: 16px;
}

.loading-text {
  font-size: 14px;
  color: #999;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* 空状态样式 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  text-align: center;
}

.empty-icon {
  font-size: 64px;
  color: #ddd;
  margin-bottom: 16px;
}

.empty-text {
  font-size: 16px;
  color: #666;
  margin-bottom: 8px;
}

.empty-tip {
  font-size: 14px;
  color: #999;
  line-height: 1.4;
}

/* 分页控件样式 */
.pagination-container {
  padding: 20px 16px;
  background: white;
  margin: 0 16px 16px 16px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  justify-content: center;
}

/* 响应式设计 */
@media (max-width: 480px) {
  .status-filter {
    margin: 8px;
    padding: 12px;
  }
  
  .product-list {
    padding: 0 8px 100px 8px; /* 移动端简单添加底部内边距 */
  }
  
  .product-item {
    padding: 12px;
  }
  
  .item-date {
    min-width: 50px;
  }
  
  .date-number {
    font-size: 20px;
  }
  
  .info-row {
    font-size: 13px;
  }
  
  .label {
    min-width: 50px;
  }
  
  .pagination-container {
    margin: 0 8px 8px 8px;
    padding: 16px 12px;
  }
}
</style>

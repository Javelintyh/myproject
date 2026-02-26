<template>
  <MobileContainer>
    <PageHeader title="养殖批号管理" />
    
    <!-- 搜索区域 -->
    <div class="search-section">
      <el-form :model="searchForm" inline @keyup.enter="handleSearch">
        <el-form-item label="批号">
          <el-input v-model="searchForm.batchId" placeholder="请输入批号" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.state" placeholder="请选择状态" clearable>
            <el-option label="全部" :value="0" />
            <el-option label="草稿" :value="1" />
            <el-option label="已发布" :value="2" />
            <el-option label="已下架" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 操作区域 -->
    <div class="action-section">
      <el-button type="primary" @click="goToCreate">
        新建批号
      </el-button>
    </div>

    <!-- 表格区域 -->
    <div class="table-section">
      <el-table :data="paginatedData" v-loading="loading" stripe>
        <el-table-column prop="batchId" label="批号" width="150" />
        <el-table-column prop="type" label="产品类型" width="120" />
        <el-table-column prop="acqId" label="检疫证号" width="150" />
        <el-table-column prop="testName" label="检疫员" width="100" />
        <el-table-column prop="batchDate" label="批号日期" width="120" />
        <el-table-column prop="state" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStateTagType(row.state)">
              {{ getStateText(row.state) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="60" fixed="right">
          <template #default="{ row }">
            <el-dropdown @command="(command) => handleAction(command, row)" trigger="click">
              <el-button size="small" type="text" class="action-button">
                <el-icon><more-filled /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="detail">详情</el-dropdown-item>
                  <el-dropdown-item command="edit">编辑</el-dropdown-item>
                  <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页控件 -->
      <div v-if="totalPages > 1" class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="tableData.length"
          layout="prev, pager, next"
          :pager-count="3"
          small
          background
        />
      </div>
    </div>

    <BottomNavigation />
  </MobileContainer>
</template>

<script>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { MoreFilled } from '@element-plus/icons-vue'
import MobileContainer from '@/components/common/MobileContainer.vue'
import PageHeader from '@/components/common/PageHeader.vue'
import BottomNavigation from '@/components/common/BottomNavigation.vue'
import { farmBatchAPI } from '@/api/circulation'
import { setupVisibilityRefresh } from '@/utils'
import { getStateText, getStateTagType } from '@/utils/stateConfig'

export default {
  name: 'FarmBatch',
  components: {
    MobileContainer,
    PageHeader,
    BottomNavigation,
    MoreFilled
  },
  setup() {
    const router = useRouter()
    const loading = ref(false)
    const tableData = ref([])
    const currentPage = ref(1)
    const pageSize = ref(5) // 每页显示5条数据
    
    const searchForm = reactive({
      batchId: '',
      state: -1  // -1表示显示所有状态
    })

    // 分页数据
    const paginatedData = computed(() => {
      const start = (currentPage.value - 1) * pageSize.value
      const end = start + pageSize.value
      return tableData.value.slice(start, end)
    })

    // 总页数
    const totalPages = computed(() => {
      return Math.ceil(tableData.value.length / pageSize.value)
    })

    const loadData = async () => {
      try {
        loading.value = true
        // 根据状态查询批号列表（如果没有选择状态，则查询所有）
        const params = {}
        if (searchForm.state && searchForm.state > 0) {
          params.state = searchForm.state
        }
        if (searchForm.batchId && searchForm.batchId.trim()) {
          params.batchId = searchForm.batchId.trim()
        }
        
        // 直接查询，后端会根据是否有state参数来决定过滤
        const response = await farmBatchAPI.getList(params)
        if (response && response.code === 0) {
          // 后端返回格式：{total: number, items: array}
          let items = Array.isArray(response.data?.items) ? response.data.items : []
          if (searchForm.batchId && searchForm.batchId.trim()) {
            const kw = searchForm.batchId.trim().toLowerCase()
            items = items.filter(it => String(it.batchId || it.batch_id || '').toLowerCase().includes(kw))
          }
          tableData.value = items
        } else {
          tableData.value = []
        }
      } catch (error) {
        console.error('加载数据失败:', error)
        ElMessage.error('加载数据失败')
        tableData.value = []
      } finally {
        loading.value = false
      }
    }

    const handleSearch = () => {
      currentPage.value = 1 // 搜索时重置到第一页
      loadData()
    }

    const handleReset = () => {
      searchForm.batchId = ''
      searchForm.state = 0
      currentPage.value = 1 // 重置时重置到第一页
      loadData()
    }

    const goToCreate = () => {
      router.push('/circulation/farm/batch/create')
    }

    const goToEdit = (id) => {
      router.push(`/circulation/farm/batch/edit/${id}`)
    }

    const goToDetail = (id) => {
      router.push(`/circulation/batch-detail/farm/${id}`)
    }

    const handleAction = (command, row) => {
      switch (command) {
        case 'detail':
          goToDetail(row.fbId)
          break
        case 'edit':
          goToEdit(row.fbId)
          break
        case 'delete':
          handleDelete(row)
          break
      }
    }

    const handleDelete = async (row) => {
      try {
        await ElMessageBox.confirm(`确定要删除批号"${row.batchId}"吗？`, '确认删除', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })

        await farmBatchAPI.delete(row.fbId)
        ElMessage.success('删除成功')
        
        // 删除后重新加载数据
        await loadData()
        
        // 检查当前页是否还有数据，如果没有则跳转到前一页
        if (tableData.value.length === 0) {
          currentPage.value = 1
        } else {
          const maxPage = Math.ceil(tableData.value.length / pageSize.value)
          if (currentPage.value > maxPage) {
            currentPage.value = maxPage
          }
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除失败:', error)
          ElMessage.error('删除失败')
        }
      }
    }

    // 状态相关函数 - 使用统一配置
    const stateTagType = getStateTagType
    const stateText = getStateText

    // 设置页面可见性刷新
    let cleanupVisibilityRefresh = null
    
    onMounted(() => {
      loadData()
      
      // 设置页面可见性变化时的数据刷新
      cleanupVisibilityRefresh = setupVisibilityRefresh(loadData)
    })
    
    onUnmounted(() => {
      // 清理事件监听器
      if (cleanupVisibilityRefresh) {
        cleanupVisibilityRefresh()
      }
    })

    return {
      loading,
      tableData,
      paginatedData,
      currentPage,
      pageSize,
      totalPages,
      searchForm,
      handleSearch,
      handleReset,
      goToCreate,
      goToEdit,
      goToDetail,
      handleAction,
      handleDelete,
      getStateTagType: stateTagType,
      getStateText: stateText
    }
  }
}
</script>

<style scoped>
.search-section {
  padding: 20px;
  background: white;
  margin-bottom: 10px;
}

.action-section {
  padding: 0 20px 20px;
  background: white;
}

.table-section {
  background: white;
  padding: 0 20px 20px;
}

/* 分页控件样式 */
.pagination-container {
  padding: 20px 0;
  display: flex;
  justify-content: center;
  border-top: 1px solid #f0f0f0;
}

/* 操作按钮样式 */
.action-button {
  padding: 4px 8px !important;
  min-height: auto !important;
  color: #666 !important;
  font-size: 16px !important;
}

.action-button:hover {
  color: #409eff !important;
  background-color: #f5f7fa !important;
}

.el-table {
  width: 100%;
}
</style>
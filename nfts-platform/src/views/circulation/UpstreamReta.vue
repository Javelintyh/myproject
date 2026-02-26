<template>
  <MobileContainer>
    <PageHeader title="零售批号确认" />
    
    <!-- 搜索区域 -->
    <div class="search-section">
      <el-form :model="searchForm" inline>
        <el-form-item label="企业名称">
          <el-input v-model="searchForm.name" placeholder="请输入企业名称" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格区域 -->
    <div class="table-section">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="batchId" label="零售批号" width="150" />
        <el-table-column prop="type" label="产品类型" width="120" />
        <el-table-column prop="batchDate" label="批号日期" width="120" />
        <el-table-column prop="retaName" label="零售企业" width="150" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button 
              size="small" 
              type="success" 
              @click="handleConfirm(row.rbId)"
              :loading="confirmingIds.includes(row.rbId)"
            >
              确认
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-section">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>

    <BottomNavigation />
  </MobileContainer>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import MobileContainer from '@/components/common/MobileContainer.vue'
import PageHeader from '@/components/common/PageHeader.vue'
import BottomNavigation from '@/components/common/BottomNavigation.vue'
import { upstreamConfirmAPI } from '@/api/circulation'

export default {
  name: 'UpstreamReta',
  components: {
    MobileContainer,
    PageHeader,
    BottomNavigation
  },
  setup() {
    const loading = ref(false)
    const tableData = ref([])
    const total = ref(0)
    const currentPage = ref(1)
    const pageSize = ref(10)
    const confirmingIds = ref([])

    const searchForm = reactive({
      name: ''
    })

    const loadData = async () => {
      try {
        loading.value = true
        const response = await upstreamConfirmAPI.getRetaList({
          name: searchForm.name,
          page: currentPage.value - 1,
          size: pageSize.value
        })
        
        if (response.code === 200) {
          tableData.value = response.data.items || []
          total.value = response.data.total || 0
        }
      } catch (error) {
        console.error('加载数据失败:', error)
        ElMessage.error('加载数据失败')
      } finally {
        loading.value = false
      }
    }

    const handleSearch = () => {
      currentPage.value = 1
      loadData()
    }

    const handleReset = () => {
      searchForm.name = ''
      currentPage.value = 1
      loadData()
    }

    const handleSizeChange = (val) => {
      pageSize.value = val
      currentPage.value = 1
      loadData()
    }

    const handleCurrentChange = (val) => {
      currentPage.value = val
      loadData()
    }

    const handleConfirm = async (rbId) => {
      try {
        await ElMessageBox.confirm('确定要确认这个零售批号吗？确认后将自动生成溯源码。', '确认操作', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })

        confirmingIds.value.push(rbId)

        await upstreamConfirmAPI.confirmReta(rbId)

        ElMessage.success('确认成功，溯源码已生成')
        loadData()

      } catch (error) {
        if (error !== 'cancel') {
          console.error('确认失败:', error)
          ElMessage.error('确认失败')
        }
      } finally {
        const index = confirmingIds.value.indexOf(rbId)
        if (index > -1) {
          confirmingIds.value.splice(index, 1)
        }
      }
    }

    onMounted(() => {
      loadData()
    })

    return {
      loading,
      tableData,
      total,
      currentPage,
      pageSize,
      confirmingIds,
      searchForm,
      handleSearch,
      handleReset,
      handleSizeChange,
      handleCurrentChange,
      handleConfirm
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

.table-section {
  background: white;
  padding: 0 20px 20px;
}

.pagination-section {
  margin-top: 20px;
  text-align: center;
}

.source-code {
  color: #409eff;
  font-family: monospace;
  font-size: 12px;
}

.no-source {
  color: #999;
  font-style: italic;
}

.el-table {
  width: 100%;
}
</style>
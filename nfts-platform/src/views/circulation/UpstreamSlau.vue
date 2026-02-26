<template>
  <MobileContainer>
    <PageHeader title="屠宰批号确认" />
    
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
        <el-table-column prop="batchId" label="屠宰批号" width="150" />
        <el-table-column prop="type" label="产品类型" width="120" />
        <el-table-column prop="quaId" label="检疫证号" width="150" />
        <el-table-column prop="testName" label="检疫员" width="100" />
        <el-table-column prop="batchDate" label="批号日期" width="120" />
        <el-table-column prop="slauName" label="屠宰企业" width="150" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button 
              size="small" 
              type="success" 
              @click="handleConfirm(row.sbId)"
              :loading="confirmingIds.includes(row.sbId)"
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
  name: 'UpstreamSlau',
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
        const response = await upstreamConfirmAPI.getSlauList({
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

    const handleConfirm = async (sbId) => {
      try {
        await ElMessageBox.confirm('确定要确认这个屠宰批号吗？', '确认操作', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })

        confirmingIds.value.push(sbId)

        await upstreamConfirmAPI.confirmSlau(sbId)

        ElMessage.success('确认成功')
        loadData()

      } catch (error) {
        if (error !== 'cancel') {
          console.error('确认失败:', error)
          ElMessage.error('确认失败')
        }
      } finally {
        const index = confirmingIds.value.indexOf(sbId)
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

.el-table {
  width: 100%;
}
</style>
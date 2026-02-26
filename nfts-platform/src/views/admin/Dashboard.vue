<template>
  <div class="admin-dashboard">
    <!-- 顶部标题 -->
    <div class="dashboard-header">
      <h1>食品溯源平台节点管理</h1>
      <div class="header-actions">
        <el-button 
          type="danger" 
          size="small" 
          @click="handleLogout"
          class="logout-btn"
        >
          <el-icon><SwitchButton /></el-icon>
          退出登录
        </el-button>
      </div>
    </div>
    
    <div class="dashboard-content">
      <!-- 左侧数据管理区域 -->
      <div class="data-management">
        <div class="section-title">节点企业管理</div>
        
        <!-- 搜索表单 -->
        <div class="search-form">
          <el-form :model="searchForm" inline class="search-form-content">
            <el-form-item label="名称">
              <el-input
                v-model="searchForm.name"
                placeholder="节点企业名称"
                clearable
              />
            </el-form-item>
            
            <el-form-item label="类型">
              <el-select
                v-model="searchForm.type"
                placeholder="请选择企业类型"
                clearable
                style="width: 140px"
              >
                <el-option label="养殖企业" :value="1" />
                <el-option label="屠宰企业" :value="2" />
                <el-option label="批发商" :value="3" />
                <el-option label="零售商" :value="4" />
              </el-select>
            </el-form-item>
            
            <el-form-item label="所属省">
              <el-select
                v-model="searchForm.province"
                placeholder="请选择省份"
                clearable
                style="width: 140px"
                @change="handleProvinceChange"
              >
                <el-option label="辽宁省" value="liaoning" />
                <el-option label="山东省" value="shandong" />
                <el-option label="浙江省" value="zhejiang" />
                <el-option label="湖南省" value="hunan" />
                <el-option label="湖北省" value="hubei" />
                <el-option label="河南省" value="henan" />
                <el-option label="广东省" value="guangdong" />
                <el-option label="江苏省" value="jiangsu" />
              </el-select>
            </el-form-item>
            
            <el-form-item label="所属市">
              <el-select
                v-model="searchForm.city"
                placeholder="请选择城市"
                clearable
                style="width: 140px"
                :disabled="!searchForm.province"
              >
                <el-option 
                  v-for="city in cities" 
                  :key="city.value" 
                  :label="city.label" 
                  :value="city.value" 
                />
              </el-select>
            </el-form-item>
            
            <el-form-item>
              <el-button type="danger" @click="handleClear">清空</el-button>
              <el-button type="primary" @click="handleSearch">查询</el-button>
              <el-button type="success" @click="handleCreate">新建</el-button>
            </el-form-item>
          </el-form>
        </div>
        
        <!-- 数据表格 -->
        <div class="data-table">
          <el-table 
            :data="tableData" 
            style="width: 100%" 
            v-loading="tableLoading"
            stripe
            border
            @selection-change="handleSelectionChange"
          >
            <el-table-column type="selection" width="55" />
            <el-table-column prop="nodeId" label="编号" width="80" />
            <el-table-column prop="name" label="企业名称" min-width="200" />
            <el-table-column prop="type" label="企业类型" width="120">
              <template #default="scope">
                <el-tag :type="getTypeTagType(scope.row.type)">
                  {{ getTypeText(scope.row.type) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="code" label="企业编码" width="120" />
            <el-table-column prop="address" label="详细地址" min-width="200" show-overflow-tooltip />
            <el-table-column prop="corporation" label="法人代表" width="120" />
            <el-table-column prop="telephone" label="联系电话" width="150" />
            <el-table-column label="操作" width="220" fixed="right">
              <template #default="scope">
                <div class="action-buttons">
                  <el-button type="primary" size="small" @click="handleView(scope.row)">
                    详情
                  </el-button>
                  <el-button type="warning" size="small" @click="handleEdit(scope.row)">
                    编辑
                  </el-button>
                  <el-button type="danger" size="small" @click="handleDelete(scope.row)">
                    删除
                  </el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </div>
        
        <!-- 分页 -->
        <div class="pagination">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
            background
          />
        </div>
      </div>
      
      <!-- 右侧统计图表区域 -->
      <div class="statistics-charts">
        <!-- 企业注册数量趋势 -->
        <div class="chart-container">
          <div class="chart-title">企业注册数量趋势</div>
          <div class="chart-subtitle">折线图</div>
          <div class="chart-placeholder">
            <EChartsComponent 
              :option="trendChartOption" 
              height="200px"
            />
          </div>
        </div>
        
        <!-- 省分组注册数量分布 -->
        <div class="chart-container">
          <div class="chart-title">省分组注册数量分布</div>
          <div class="chart-subtitle">饼图</div>
          <div class="chart-placeholder">
            <EChartsComponent 
              :option="provincePieOption" 
              height="200px"
            />
          </div>
        </div>
        
        <!-- 类型分组注册数量分布 -->
        <div class="chart-container">
          <div class="chart-title">类型分组注册数量分布</div>
          <div class="chart-subtitle">饼图</div>
          <div class="chart-placeholder">
            <EChartsComponent 
              :option="typePieOption" 
              height="200px"
            />
          </div>
        </div>
        
        <!-- 省分组注册数量统计 -->
        <div class="chart-container">
          <div class="chart-title">省分组注册数量统计</div>
          <div class="chart-subtitle">柱状图</div>
          <div class="chart-placeholder">
            <EChartsComponent 
              :option="provinceBarOption" 
              height="200px"
            />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import EChartsComponent from '@/components/common/EChartsComponent.vue'
import { nodeManagementAPI, statisticsAPI } from '@/api/admin'

export default {
  name: 'AdminDashboard',
  components: {
    EChartsComponent
  },
  setup() {
    const router = useRouter()
    const tableLoading = ref(false)
    const currentPage = ref(1)
    const pageSize = ref(10)
    const total = ref(42)
    
    const searchForm = reactive({
      name: '',
      type: '',
      province: '',
      city: ''
    })
    
    // 城市数据
    const cities = ref([])
    
    const cityData = {
      liaoning: [
        { label: '沈阳市', value: 'shenyang' },
        { label: '大连市', value: 'dalian' },
        { label: '鞍山市', value: 'anshan' }
      ],
      shandong: [
        { label: '济南市', value: 'jinan' },
        { label: '青岛市', value: 'qingdao' },
        { label: '烟台市', value: 'yantai' }
      ],
      zhejiang: [
        { label: '杭州市', value: 'hangzhou' },
        { label: '宁波市', value: 'ningbo' },
        { label: '温州市', value: 'wenzhou' }
      ],
      hunan: [
        { label: '长沙市', value: 'changsha' },
        { label: '株洲市', value: 'zhuzhou' },
        { label: '湘潭市', value: 'xiangtan' }
      ],
      hubei: [
        { label: '武汉市', value: 'wuhan' },
        { label: '宜昌市', value: 'yichang' },
        { label: '襄阳市', value: 'xiangyang' }
      ],
      henan: [
        { label: '郑州市', value: 'zhengzhou' },
        { label: '洛阳市', value: 'luoyang' },
        { label: '开封市', value: 'kaifeng' }
      ],
      guangdong: [
        { label: '广州市', value: 'guangzhou' },
        { label: '深圳市', value: 'shenzhen' },
        { label: '珠海市', value: 'zhuhai' }
      ],
      jiangsu: [
        { label: '南京市', value: 'nanjing' },
        { label: '苏州市', value: 'suzhou' },
        { label: '无锡市', value: 'wuxi' }
      ]
    }
    
    const handleProvinceChange = (province) => {
      searchForm.city = ''
      cities.value = cityData[province] || []
    }
    
    // 企业列表数据
    const tableData = ref([])
    
    // 趋势图配置
    const trendChartOption = computed(() => ({
      title: {
        text: '',
        left: 'center'
      },
      tooltip: {
        trigger: 'axis'
      },
      xAxis: {
        type: 'category',
        data: ['08', '09', '10', '11', '12', '01', '02', '03', '04', '05', '06', '07']
      },
      yAxis: {
        type: 'value'
      },
      series: [{
        data: [2, 3, 1, 4, 2, 3, 5, 8, 12, 15, 18, 20],
        type: 'line',
        smooth: true,
        itemStyle: {
          color: '#667eea'
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [{
              offset: 0, color: 'rgba(102, 126, 234, 0.3)'
            }, {
              offset: 1, color: 'rgba(102, 126, 234, 0.1)'
            }]
          }
        }
      }]
    }))
    
    // 省份饼图配置
    const provincePieOption = computed(() => ({
      tooltip: {
        trigger: 'item'
      },
      legend: {
        orient: 'vertical',
        left: 'left'
      },
      series: [{
        name: '注册数量',
        type: 'pie',
        radius: '50%',
        data: [
          { value: 8, name: '辽宁' },
          { value: 6, name: '山东' },
          { value: 5, name: '浙江' },
          { value: 4, name: '湖南' },
          { value: 3, name: '湖北' },
          { value: 2, name: '河南' }
        ],
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }]
    }))
    
    // 类型饼图配置
    const typePieOption = computed(() => ({
      tooltip: {
        trigger: 'item'
      },
      legend: {
        orient: 'vertical',
        left: 'left'
      },
      series: [{
        name: '注册数量',
        type: 'pie',
        radius: '50%',
        data: [
          { value: 15, name: '零售商' },
          { value: 12, name: '批发商' },
          { value: 8, name: '养殖企业' },
          { value: 7, name: '屠宰企业' }
        ],
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }]
    }))
    
    // 省份柱状图配置
    const provinceBarOption = computed(() => ({
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        }
      },
      xAxis: {
        type: 'category',
        data: ['北京', '河北', '内蒙古', '吉林', '上海', '浙江', '福建', '山东', '湖北']
      },
      yAxis: {
        type: 'value'
      },
      series: [{
        data: [3, 5, 12, 2, 4, 6, 3, 8, 7],
        type: 'bar',
        itemStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [{
              offset: 0, color: '#667eea'
            }, {
              offset: 1, color: '#764ba2'
            }]
          }
        }
      }]
    }))
    
    const loadTableData = async () => {
      try {
        tableLoading.value = true
        
        // 调用获取节点企业列表API
        const response = await nodeManagementAPI.getList({
          page: currentPage.value - 1,
          size: pageSize.value,
          name: searchForm.name,
          type: searchForm.type
        })
        
        if (response.code === 0) {
          tableData.value = response.data.items || []
          total.value = response.data.total || 0
        }
        
      } catch (error) {
        console.error('加载企业列表失败:', error)
        ElMessage.error('加载数据失败')
      } finally {
        tableLoading.value = false
      }
    }
    
    const handleClear = () => {
      Object.assign(searchForm, {
        name: '',
        type: '',
        province: '',
        city: ''
      })
      cities.value = []
      loadTableData()
    }
    
    // 企业类型标签样式
    const getTypeTagType = (type) => {
      const typeMap = {
        1: 'success',  // 养殖企业
        2: 'warning',  // 屠宰企业
        3: 'info',     // 批发商
        4: 'primary'   // 零售商
      }
      return typeMap[type] || 'default'
    }
    
    const getTypeText = (type) => {
      const typeMap = {
        1: '养殖企业',
        2: '屠宰企业',
        3: '批发商',
        4: '零售商'
      }
      return typeMap[type] || '未知类型'
    }
    
    const handleSelectionChange = (selection) => {
      console.log('选中的行:', selection)
    }
    
    const handleSearch = () => {
      currentPage.value = 1
      loadTableData()
    }
    
    const handleCreate = () => {
      router.push('/admin/enterprise/create')
    }
    
    const handleView = (row) => {
      ElMessage.info(`查看企业: ${row.name}`)
    }
    
    const handleEdit = (row) => {
      router.push(`/admin/enterprise/edit/${row.nodeId}`)
    }
    
    const handleDelete = async (row) => {
      try {
        await ElMessageBox.confirm(`确定要删除企业"${row.name}"吗？`, '确认删除', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        // 调用删除API
        await nodeManagementAPI.delete(row.nodeId)
        
        ElMessage.success('删除成功')
        loadTableData()
        
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除失败:', error)
          ElMessage.error('删除失败')
        }
      }
    }
    
    const handleSizeChange = (val) => {
      pageSize.value = val
      loadTableData()
    }
    
    const handleCurrentChange = (val) => {
      currentPage.value = val
      loadTableData()
    }
    
    
    const handleLogout = async () => {
      try {
        await ElMessageBox.confirm('确定要退出登录吗？', '确认退出', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        // 清除本地存储的token和用户信息
        localStorage.removeItem('adminToken')
        localStorage.removeItem('adminInfo')
        
        ElMessage.success('已退出登录')
        
        // 跳转到登录页面
        router.push('/admin/login')
        
      } catch (error) {
        if (error !== 'cancel') {
          console.error('退出登录失败:', error)
          ElMessage.error('退出登录失败')
        }
      }
    }
    
    // 加载统计数据
    const loadStatistics = async () => {
      try {
        const response = await statisticsAPI.getOverview(12)
        if (response.code === 0) {
          const data = response.data
          
          // 更新图表数据
          updateChartsWithRealData(data)
        }
      } catch (error) {
        console.error('加载统计数据失败:', error)
        // 使用默认数据，不显示错误消息
      }
    }
    
    // 使用真实数据更新图表
    const updateChartsWithRealData = (data) => {
      // 这里可以根据实际返回的数据结构来更新图表
      console.log('统计数据:', data)
    }
    
    onMounted(() => {
      loadTableData()
      loadStatistics()
    })
    
    return {
      searchForm,
      tableData,
      tableLoading,
      currentPage,
      pageSize,
      total,
      cities,
      trendChartOption,
      provincePieOption,
      typePieOption,
      provinceBarOption,
      handleProvinceChange,
      handleClear,
      handleSearch,
      handleCreate,
      handleView,
      handleEdit,
      handleDelete,
      handleSizeChange,
      handleCurrentChange,
      handleSelectionChange,
      getTypeTagType,
      getTypeText,
      handleLogout
    }
  }
}
</script>

<style scoped>
.admin-dashboard {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 20px;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding: 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.header-actions {
  display: flex;
  align-items: center;
}

.dashboard-header h1 {
  font-size: 28px;
  font-weight: 600;
  color: #333;
  margin: 0;
  flex: 1;
  text-align: center;
}

.action-buttons {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.action-buttons .el-button {
  margin: 0;
}

.dashboard-content {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.data-management {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  margin: 0;
}

.search-form {
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.search-form-content {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  align-items: flex-end;
}

.search-form-content .el-form-item {
  margin-bottom: 0;
}

.data-table {
  padding: 0 20px;
}

.pagination {
  padding: 20px;
  text-align: right;
}

.statistics-charts {
  display: grid;
  gap: 20px;
}

.chart-container {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 20px;
}

.chart-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}

.chart-subtitle {
  font-size: 12px;
  color: #666;
  margin-bottom: 16px;
}

.chart-placeholder {
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .dashboard-content {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .admin-dashboard {
    padding: 10px;
  }
  
  .dashboard-header h1 {
    font-size: 20px;
    padding: 16px;
  }
  
  .search-form-content {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-form-content .el-form-item {
    width: 100%;
  }
}
</style>

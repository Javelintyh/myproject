<template>
  <MobileContainer>
    <PageHeader title="新建屠宰批号" />
    
    <div class="form-container">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        @submit.prevent="handleSubmit"
      >
        <el-form-item label="批号" required>
          <el-input
            v-model="form.batchId"
            placeholder="可手动修改批号"
            style="background-color: #f5f7fa;"
          />
        </el-form-item>

        <el-form-item label="养殖批号" prop="fbId">
          <el-select
            v-model="form.fbId"
            placeholder="请选择养殖批号"
            filterable
            style="width: 100%"
            @change="handleFarmBatchChange"
          >
            <el-option
              v-for="item in farmBatchOptions"
              :key="item.fbId"
              :label="`${item.batchId || item.batch_id} - ${item.type} (${item.enterpriseName || '未知企业'}) - ${item.batchDate || item.batch_date}`"
              :value="item.fbId"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="产品类型" prop="type">
          <el-input v-model="form.type" placeholder="请输入产品类型" />
        </el-form-item>

        <el-form-item label="检疫证号" prop="quaId">
          <el-input v-model="form.quaId" placeholder="请输入检疫证号" />
        </el-form-item>

        <el-form-item label="检疫员" prop="testName">
          <el-input v-model="form.testName" placeholder="请输入检疫员姓名" />
        </el-form-item>

        <el-form-item label="批号日期" prop="batchDate">
          <el-date-picker
            v-model="dateObj"
            :default-value="todayDefault"
            type="date"
            placeholder="请选择批号日期"
            format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="success" @click="fillSampleData" style="margin-right: 10px;">
            一键填入示例数据
          </el-button>
          <el-button type="primary" @click="handleSubmit" :loading="loading">
            创建批号
          </el-button>
          <el-button @click="goBack">取消</el-button>
        </el-form-item>
      </el-form>
      
    </div>

    <BottomNavigation />
  </MobileContainer>
</template>

<script>
import { ref, reactive, onMounted, onActivated, watch, nextTick } from 'vue'
import { useRouter } from 'vue-router'
// import { useStore } from 'vuex'
import { ElMessage } from 'element-plus'
import MobileContainer from '@/components/common/MobileContainer.vue'
import PageHeader from '@/components/common/PageHeader.vue'
import BottomNavigation from '@/components/common/BottomNavigation.vue'
import { slauBatchAPI, metaAPI } from '@/api/circulation'

export default {
  name: 'SlauBatchCreate',
  components: {
    MobileContainer,
    PageHeader,
    BottomNavigation
  },
  setup() {
    const router = useRouter()
    // const store = useStore()
    const formRef = ref()
    const loading = ref(false)
    const batchIdExists = ref(false)
    const farmBatchOptions = ref([])
    const nextBatchId = ref('')
    const dateObj = ref(new Date())

    const form = reactive({
      batchId: '',
      fbId: null,
      type: '',
      quaId: '',
      testName: '',
      batchDate: (() => {
        const d = new Date()
        const y = d.getFullYear()
        const m = String(d.getMonth() + 1).padStart(2, '0')
        const day = String(d.getDate()).padStart(2, '0')
        return `${y}-${m}-${day}`
      })()
    })

    const todayDefault = new Date()

    // 将日期对象同步为表单的 YYYY-MM-DD 字符串
    watch(dateObj, (val) => {
      if (val instanceof Date && !isNaN(val)) {
        const y = val.getFullYear()
        const m = String(val.getMonth() + 1).padStart(2, '0')
        const d = String(val.getDate()).padStart(2, '0')
        form.batchDate = `${y}-${m}-${d}`
        console.log('[SlauBatchCreate] watch(dateObj) ->', val, 'form.batchDate=', form.batchDate)
      }
    }, { immediate: true })

    const rules = {
      fbId: [
        { required: true, message: '请选择养殖批号', trigger: 'change' }
      ],
      type: [
        { required: true, message: '请输入产品类型', trigger: 'blur' }
      ],
      quaId: [
        { required: true, message: '请输入检疫证号', trigger: 'blur' }
      ],
      testName: [
        { required: true, message: '请输入检疫员姓名', trigger: 'blur' }
      ],
      batchDate: [
        { required: true, message: '请选择批号日期', trigger: 'change' }
      ]
    }

    const loadFarmBatches = async () => {
      try {
        console.log('🔄 [SlauBatchCreate] 开始加载养殖批号列表')
        
        // 方法1：先获取所有养殖企业，然后获取每个企业的批号
        const nodesResponse = await metaAPI.getNodes({ type: 1 }) // 获取所有养殖企业
        console.log('📥 [SlauBatchCreate] 养殖企业列表响应:', JSON.stringify(nodesResponse, null, 2))
        
        let allFarmBatches = []
        
        if (nodesResponse && nodesResponse.code === 0 && nodesResponse.data) {
          const farmNodes = nodesResponse.data
          console.log('🏢 [SlauBatchCreate] 找到养殖企业:', farmNodes.length, '个')
          
          // 获取每个养殖企业的批号
          for (const farmNode of farmNodes) {
            try {
              const farmBatchesResponse = await metaAPI.getFarmBatches(farmNode.nodeId)
              console.log(`📥 [SlauBatchCreate] 企业 ${farmNode.nodeId} 的批号:`, JSON.stringify(farmBatchesResponse, null, 2))
              
              if (farmBatchesResponse && farmBatchesResponse.code === 0 && farmBatchesResponse.data) {
                const batches = Array.isArray(farmBatchesResponse.data) ? farmBatchesResponse.data : []
                // 添加企业信息到批号数据中
                batches.forEach(batch => {
                  batch.enterpriseName = farmNode.name
                  batch.enterpriseId = farmNode.nodeId
                })
                allFarmBatches = allFarmBatches.concat(batches)
              }
            } catch (err) {
              console.warn(`⚠️ [SlauBatchCreate] 获取企业 ${farmNode.nodeId} 的批号失败:`, err)
            }
          }
        }
        
        console.log('✅ [SlauBatchCreate] 总共获取到养殖批号:', allFarmBatches.length, '个')
        
        // 排序逻辑：优先选择当天的批号，然后按编号排序
        const today = new Date().toISOString().split('T')[0] // 今天的日期 YYYY-MM-DD
        console.log('📅 [SlauBatchCreate] 今天日期:', today)
        
        // 按优先级排序：当天日期优先，然后按日期最新排序
        allFarmBatches.sort((a, b) => {
          const aIsToday = a.batchDate === today || a.batch_date === today
          const bIsToday = b.batchDate === today || b.batch_date === today
          
          // 优先选择当天的批号
          if (aIsToday && !bIsToday) return -1
          if (!aIsToday && bIsToday) return 1
          
          // 如果都是当天或都不是当天，按日期最新排序（最新的在前面）
          const aDate = a.batchDate || a.batch_date || '1900-01-01'
          const bDate = b.batchDate || b.batch_date || '1900-01-01'
          const dateCompare = bDate.localeCompare(aDate) // 降序排列，最新的在前
          
          if (dateCompare !== 0) return dateCompare
          
          // 如果日期相同，按批号编号排序（最新的编号在前）
          const aBatchId = a.batchId || a.batch_id || ''
          const bBatchId = b.batchId || b.batch_id || ''
          return bBatchId.localeCompare(aBatchId) // 降序排列，最新的编号在前
        })
        
        farmBatchOptions.value = allFarmBatches
        console.log('📊 [SlauBatchCreate] 排序后的养殖批号列表:', farmBatchOptions.value.map(item => ({
          batchId: item.batchId || item.batch_id,
          batchDate: item.batchDate || item.batch_date,
          enterpriseName: item.enterpriseName,
          isToday: (item.batchDate === today || item.batch_date === today)
        })))
        
        // 如果有数据，自动选择第一个作为默认值
        if (farmBatchOptions.value.length > 0) {
          form.fbId = farmBatchOptions.value[0].fbId
          form.type = farmBatchOptions.value[0].type
          console.log('🎯 [SlauBatchCreate] 自动选择第一个养殖批号:', form.fbId, '批号:', farmBatchOptions.value[0].batchId || farmBatchOptions.value[0].batch_id)
        } else {
          console.warn('⚠️ [SlauBatchCreate] 没有找到任何养殖批号')
        }
      } catch (error) {
        console.error('❌ [SlauBatchCreate] 加载养殖批号失败:', error)
        ElMessage.error('加载养殖批号失败: ' + (error.message || '未知错误'))
        farmBatchOptions.value = []
      }
    }

    // 获取下一个批号
    const getNextBatchId = async () => {
      try {
        const resp = await slauBatchAPI.nextId()
        if (resp && resp.code === 0 && resp.data?.nextBatchId) {
          nextBatchId.value = resp.data.nextBatchId
          form.batchId = resp.data.nextBatchId
        } else {
          // 后端不可用时的前端兜底
          const d = new Date()
          const y = d.getFullYear()
          const m = String(d.getMonth() + 1).padStart(2, '0')
          const day = String(d.getDate()).padStart(2, '0')
          const fallbackId = `SB${y}${m}${day}001`
          nextBatchId.value = fallbackId
          form.batchId = fallbackId
        }
        await ensureUniqueNextId()
      } catch (err) {
        console.error('获取下一个批号失败:', err)
        const d = new Date()
        const y = d.getFullYear()
        const m = String(d.getMonth() + 1).padStart(2, '0')
        const day = String(d.getDate()).padStart(2, '0')
        const fallbackId = `SB${y}${m}${day}001`
        nextBatchId.value = fallbackId
        form.batchId = fallbackId
        await ensureUniqueNextId()
      }
    }

    const incrementSuffix = (id, width = 3) => {
      const prefix = id.slice(0, -width)
      const num = parseInt(id.slice(-width) || '0', 10) || 0
      return prefix + String(num + 1).padStart(width, '0')
    }

    const ensureUniqueNextId = async () => {
      try {
        let candidate = nextBatchId.value
        for (let i = 0; i < 20; i++) { // 最多探测20次
          const res = await slauBatchAPI.exists(candidate)
          if (res && res.code === 0 && res.data && res.data.exists === true) {
            candidate = incrementSuffix(candidate)
          } else {
            nextBatchId.value = candidate
            form.batchId = candidate
            return
          }
        }
        nextBatchId.value = candidate
        form.batchId = candidate
      } catch (e) {
        // 忽略探测失败，保留当前值
      }
    }

    const handleFarmBatchChange = (fbId) => {
      const selectedBatch = farmBatchOptions.value.find(item => item.fbId === fbId)
      if (selectedBatch) {
        form.type = selectedBatch.type
      }
    }

    const handleSubmit = async () => {
      if (!formRef.value) return

      try {
        const valid = await formRef.value.validate()
        if (!valid) return

        if (batchIdExists.value) {
          ElMessage.error('批号已存在，请重新输入')
          return
        }

        loading.value = true

        await slauBatchAPI.create(form)

        ElMessage.success('创建成功')
        router.push('/circulation/slau/batch')

      } catch (error) {
        console.error('创建失败:', error)
        ElMessage.error('创建失败')
      } finally {
        loading.value = false
      }
    }

    const fillSampleData = () => {
      // 随机选择屠宰类型
      const slaughterTypes = ['猪肉屠宰', '牛肉屠宰', '鸡肉屠宰', '羊肉屠宰', '鸭肉屠宰']
      const inspectors = ['赵检疫员', '钱检疫员', '孙检疫员', '李检疫员', '周检疫员']
      
      const randomType = slaughterTypes[Math.floor(Math.random() * slaughterTypes.length)]
      const randomInspector = inspectors[Math.floor(Math.random() * inspectors.length)]
      
      // 填充示例数据（不包含批号，批号由后端自动生成）
      form.type = randomType
      form.quaId = `QUA${Date.now()}${Math.floor(Math.random() * 100)}`
      form.testName = randomInspector
      form.batchDate = new Date().toISOString().split('T')[0] // 今天的日期
      
      // 如果有可用的农场批号，选择第一个（已排序，优先当天的）
      if (farmBatchOptions.value.length > 0) {
        form.fbId = farmBatchOptions.value[0].fbId
        form.type = farmBatchOptions.value[0].type
        console.log('🎯 [SlauBatchCreate] 示例数据自动选择养殖批号:', form.fbId, '批号:', farmBatchOptions.value[0].batchId || farmBatchOptions.value[0].batch_id)
      } else {
        console.warn('⚠️ [SlauBatchCreate] 没有可用的养殖批号供选择')
      }
      
      ElMessage.success(`示例数据已填入表单 - ${randomType}`)
    }

    const goBack = () => {
      router.push('/circulation/slau/batch')
    }

    onMounted(async () => {
      loadFarmBatches()
      getNextBatchId()
      // 强制控件高亮今天：先清空再设为今天
      dateObj.value = null
      await nextTick()
      dateObj.value = new Date()
      
    })

    // 处理 keep-alive 场景：激活时再次设置并输出日志
    onActivated(async () => {
      console.log('[SlauBatchCreate] onActivated')
      dateObj.value = null
      await nextTick()
      dateObj.value = new Date()
      console.log('[SlauBatchCreate] onActivated set dateObj to today:', dateObj.value)
      console.log('[SlauBatchCreate] onActivated form.batchDate:', form.batchDate)
    })

    return {
      formRef,
      form,
      rules,
      loading,
      batchIdExists,
      farmBatchOptions,
      nextBatchId,
      dateObj,
      todayDefault,
      handleFarmBatchChange,
      handleSubmit,
      fillSampleData,
      goBack
    }
  }
}
</script>

<style scoped>
.form-container {
  padding: 20px 20px 80px 20px; /* 增加底部内边距，避免被底部导航栏遮挡 */
  background: white;
  margin-bottom: 10px;
}

.error-text {
  color: #f56c6c;
  font-size: 12px;
  margin-top: 5px;
}

.batch-id-tip {
  color: #909399;
  font-size: 12px;
  margin-top: 5px;
}
</style>
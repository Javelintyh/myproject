<template>
  <MobileContainer>
    <PageHeader 
      title="新建零售批号" 
      :show-back="true"
    />
    
    <div class="form-container">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="批号" required>
          <el-input
            v-model="form.batchId"
            placeholder="可手动修改批号"
            style="background-color: #f5f7fa;"
          />
        </el-form-item>
        
        <el-form-item label="批发批号" prop="wbId" required>
          <el-select v-model="form.wbId" placeholder="请选择批发批号" @change="handleWholBatchChange" style="width: 100%">
            <el-option
              v-for="item in wholBatchOptions"
              :key="item.wbId || item.wb_id"
              :label="`${item.batchId || item.batch_id} - ${item.type} - ${item.enterpriseName} (${item.batchDate || item.batch_date})`"
              :value="item.wbId || item.wb_id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="产品类型" prop="type" required>
          <el-input v-model="form.type" placeholder="请输入产品类型" />
        </el-form-item>

        <el-form-item label="批号日期" prop="batchDate" required>
          <el-date-picker
            v-model="form.batchDate"
            type="date"
            placeholder="请选择批号日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="溯源码" prop="sourceId">
          <el-input v-model="form.sourceId" placeholder="请输入溯源码" />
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
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import MobileContainer from '@/components/common/MobileContainer.vue'
import PageHeader from '@/components/common/PageHeader.vue'
import BottomNavigation from '@/components/common/BottomNavigation.vue'
import { retaBatchAPI, metaAPI } from '@/api/circulation'

export default {
  name: 'RetaBatchCreate',
  components: {
    MobileContainer,
    PageHeader,
    BottomNavigation
  },
  setup() {
    const router = useRouter()
    const formRef = ref()
    const loading = ref(false)
    const wholBatchOptions = ref([])
    const nextBatchId = ref('')
    
    const form = reactive({
      batchId: '',
      wbId: '',
      type: '',
      batchDate: '',
      sourceId: ''
    })

    const rules = {
      wbId: [{ required: true, message: '请选择批发批号', trigger: 'change' }],
      type: [{ required: true, message: '请输入产品类型', trigger: 'blur' }],
      batchDate: [{ required: true, message: '请选择批号日期', trigger: 'change' }],
      sourceId: [{ required: false, message: '请输入溯源码', trigger: 'blur' }]
    }

    const loadWholBatches = async () => {
      try {
        console.log('🔄 [RetaBatchCreate] 开始加载批发批号列表')
        
        // 方法1：先获取所有批发企业，然后获取每个企业的批号
        const nodesResponse = await metaAPI.getNodes({ type: 3 }) // 获取所有批发企业
        console.log('📥 [RetaBatchCreate] 批发企业列表响应:', JSON.stringify(nodesResponse, null, 2))
        
        let allWholBatches = []
        
        if (nodesResponse && nodesResponse.code === 0 && nodesResponse.data) {
          const wholNodes = nodesResponse.data
          console.log('🏢 [RetaBatchCreate] 找到批发企业:', wholNodes.length, '个')
          
          // 获取每个批发企业的批号
          for (const wholNode of wholNodes) {
            try {
              const wholBatchesResponse = await metaAPI.getWholBatches(wholNode.nodeId)
              console.log(`📥 [RetaBatchCreate] 企业 ${wholNode.nodeId} 的批号:`, JSON.stringify(wholBatchesResponse, null, 2))
              
              if (wholBatchesResponse && wholBatchesResponse.code === 0 && wholBatchesResponse.data) {
                const batches = Array.isArray(wholBatchesResponse.data) ? wholBatchesResponse.data : []
                // 添加企业信息到批号数据中
                batches.forEach(batch => {
                  batch.enterpriseName = wholNode.name
                  batch.enterpriseId = wholNode.nodeId
                })
                allWholBatches = allWholBatches.concat(batches)
              }
            } catch (err) {
              console.warn(`⚠️ [RetaBatchCreate] 获取企业 ${wholNode.nodeId} 的批号失败:`, err)
            }
          }
        }
        
        console.log('✅ [RetaBatchCreate] 总共获取到批发批号:', allWholBatches.length, '个')
        
        // 排序逻辑：优先选择当天的批号，然后按编号排序
        const today = new Date().toISOString().split('T')[0] // 今天的日期 YYYY-MM-DD
        console.log('📅 [RetaBatchCreate] 今天日期:', today)
        
        // 按优先级排序：当天日期优先，然后按日期最新排序
        allWholBatches.sort((a, b) => {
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
        
        wholBatchOptions.value = allWholBatches
        console.log('📊 [RetaBatchCreate] 排序后的批发批号列表:', wholBatchOptions.value.map(item => ({
          batchId: item.batchId || item.batch_id,
          batchDate: item.batchDate || item.batch_date,
          enterpriseName: item.enterpriseName,
          isToday: (item.batchDate === today || item.batch_date === today)
        })))
        
        // 如果有数据，自动选择第一个作为默认值
        if (wholBatchOptions.value.length > 0) {
          form.wbId = wholBatchOptions.value[0].wbId || wholBatchOptions.value[0].wb_id
          form.type = wholBatchOptions.value[0].type
          console.log('🎯 [RetaBatchCreate] 自动选择第一个批发批号:', form.wbId, '批号:', wholBatchOptions.value[0].batchId || wholBatchOptions.value[0].batch_id)
        } else {
          console.warn('⚠️ [RetaBatchCreate] 没有找到任何批发批号')
        }
      } catch (error) {
        console.error('❌ [RetaBatchCreate] 加载批发批号失败:', error)
        ElMessage.error('加载批发批号失败: ' + (error.message || '未知错误'))
        wholBatchOptions.value = []
      }
    }

    // 获取下一个批号
    const getNextBatchId = async () => {
      try {
        const resp = await retaBatchAPI.nextId()
        if (resp && resp.code === 0 && resp.data?.nextBatchId) {
          nextBatchId.value = resp.data.nextBatchId
          form.batchId = resp.data.nextBatchId
        } else {
          const d = new Date()
          const y = d.getFullYear()
          const m = String(d.getMonth() + 1).padStart(2, '0')
          const day = String(d.getDate()).padStart(2, '0')
          const fallbackId = `RB${y}${m}${day}001`
          nextBatchId.value = fallbackId
          form.batchId = fallbackId
        }
        await ensureUniqueNextId()
      } catch (e) { 
        console.warn('reta nextId failed:', e)
        const d = new Date()
        const y = d.getFullYear()
        const m = String(d.getMonth() + 1).padStart(2, '0')
        const day = String(d.getDate()).padStart(2, '0')
        const fallbackId = `RB${y}${m}${day}001`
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
        for (let i = 0; i < 20; i++) {
          const res = await retaBatchAPI.exists(candidate)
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
      } catch (e) { console.warn('ensureUniqueNextId (reta) failed:', e) }
    }

    const handleWholBatchChange = (value) => {
      console.log('选择的批发批号ID:', value)
    }

    // 按规律生成溯源码
    const generateSourceCode = (prefix = 'RT') => {
      const today = new Date()
      const dateStr = today.getFullYear().toString() + 
                     String(today.getMonth() + 1).padStart(2, '0') + 
                     String(today.getDate()).padStart(2, '0')
      const sequenceNum = String(Math.floor(Math.random() * 999) + 1).padStart(3, '0')
      return `${prefix}${dateStr}${sequenceNum}`
    }

    const fillSampleData = () => {
      // 随机选择零售类型
      const retailTypes = ['猪肉零售', '牛肉零售', '鸡肉零售', '羊肉零售', '鸭肉零售']
      
      const randomType = retailTypes[Math.floor(Math.random() * retailTypes.length)]
      
      // 填充示例数据（不包含批号，批号由后端自动生成）
      form.type = randomType
      form.batchDate = new Date().toISOString().split('T')[0] // 今天的日期
      
      // 按规律生成溯源码和二维码
      form.sourceId = generateSourceCode('RT')
      form.sourceQr = generateSourceCode('QR')
      
      // 如果有可用的批发批号，选择第一个（已排序，优先当天的）
      if (wholBatchOptions.value.length > 0) {
        form.wbId = wholBatchOptions.value[0].wbId || wholBatchOptions.value[0].wb_id
        form.type = wholBatchOptions.value[0].type
        console.log('🎯 [RetaBatchCreate] 示例数据自动选择批发批号:', form.wbId, '批号:', wholBatchOptions.value[0].batchId || wholBatchOptions.value[0].batch_id)
      } else {
        console.warn('⚠️ [RetaBatchCreate] 没有可用的批发批号供选择')
      }
      
      ElMessage.success(`示例数据已填入表单 - ${randomType}`)
    }

    const handleSubmit = async () => {
      try {
        await formRef.value.validate()
        loading.value = true
        
        // 如果溯源码为空，按规律自动生成
        if (!form.sourceId) {
          form.sourceId = generateSourceCode('RT')
        }
        
        // 如果二维码为空，按规律自动生成
        if (!form.sourceQr) {
          form.sourceQr = generateSourceCode('QR')
        }
        
        console.log('=== 创建零售批号 ===')
        console.log('提交数据:', form)
        await retaBatchAPI.create(form)
        ElMessage.success('零售批号创建成功')
        router.push('/circulation/reta/batch')
      } catch (error) {
        console.error('创建失败:', error)
        ElMessage.error('创建失败')
      } finally {
        loading.value = false
      }
    }

    const goBack = () => {
      router.push('/circulation/reta/batch')
    }

    onMounted(() => {
      // 默认今天
      form.batchDate = new Date().toISOString().split('T')[0]
      loadWholBatches()
      getNextBatchId()
    })

    return {
      formRef,
      form,
      rules,
      loading,
      wholBatchOptions,
      nextBatchId,
      handleWholBatchChange,
      fillSampleData,
      handleSubmit,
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

.batch-id-tip {
  color: #909399;
  font-size: 12px;
  margin-top: 5px;
}
</style>
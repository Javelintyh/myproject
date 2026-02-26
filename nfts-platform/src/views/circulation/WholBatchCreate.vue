<template>
  <MobileContainer>
    <PageHeader 
      title="新建批发批号" 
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
        
        <el-form-item label="屠宰批号" prop="sbId" required>
          <el-select v-model="form.sbId" placeholder="请选择屠宰批号" @change="handleSlauBatchChange" style="width: 100%">
            <el-option
              v-for="item in slauBatchOptions"
              :key="item.sbId || item.sb_id"
              :label="`${item.batchId || item.batch_id} - ${item.type} - ${item.enterpriseName} (${item.batchDate || item.batch_date})`"
              :value="item.sbId || item.sb_id"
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
import { wholBatchAPI, metaAPI } from '@/api/circulation'

export default {
  name: 'WholBatchCreate',
  components: {
    MobileContainer,
    PageHeader,
    BottomNavigation
  },
  setup() {
    const router = useRouter()
    const formRef = ref()
    const loading = ref(false)
    const slauBatchOptions = ref([])
    const nextBatchId = ref('')
    
    const form = reactive({
      batchId: '',
      sbId: '',
      type: '',
      batchDate: ''
    })

    const rules = {
      sbId: [{ required: true, message: '请选择屠宰批号', trigger: 'change' }],
      type: [{ required: true, message: '请输入产品类型', trigger: 'blur' }],
      batchDate: [{ required: true, message: '请选择批号日期', trigger: 'change' }]
    }

    const loadSlauBatches = async () => {
      try {
        console.log('🔄 [WholBatchCreate] 开始加载屠宰批号列表')
        
        // 方法1：先获取所有屠宰企业，然后获取每个企业的批号
        const nodesResponse = await metaAPI.getNodes({ type: 2 }) // 获取所有屠宰企业
        console.log('📥 [WholBatchCreate] 屠宰企业列表响应:', JSON.stringify(nodesResponse, null, 2))
        
        let allSlauBatches = []
        
        if (nodesResponse && nodesResponse.code === 0 && nodesResponse.data) {
          const slauNodes = nodesResponse.data
          console.log('🏢 [WholBatchCreate] 找到屠宰企业:', slauNodes.length, '个')
          
          // 获取每个屠宰企业的批号
          for (const slauNode of slauNodes) {
            try {
              const slauBatchesResponse = await metaAPI.getSlauBatches(slauNode.nodeId)
              console.log(`📥 [WholBatchCreate] 企业 ${slauNode.nodeId} 的批号:`, JSON.stringify(slauBatchesResponse, null, 2))
              
              if (slauBatchesResponse && slauBatchesResponse.code === 0 && slauBatchesResponse.data) {
                const batches = Array.isArray(slauBatchesResponse.data) ? slauBatchesResponse.data : []
                // 添加企业信息到批号数据中
                batches.forEach(batch => {
                  batch.enterpriseName = slauNode.name
                  batch.enterpriseId = slauNode.nodeId
                })
                allSlauBatches = allSlauBatches.concat(batches)
              }
            } catch (err) {
              console.warn(`⚠️ [WholBatchCreate] 获取企业 ${slauNode.nodeId} 的批号失败:`, err)
            }
          }
        }
        
        console.log('✅ [WholBatchCreate] 总共获取到屠宰批号:', allSlauBatches.length, '个')
        
        // 排序逻辑：优先选择当天的批号，然后按编号排序
        const today = new Date().toISOString().split('T')[0] // 今天的日期 YYYY-MM-DD
        console.log('📅 [WholBatchCreate] 今天日期:', today)
        
        // 按优先级排序：当天日期优先，然后按日期最新排序
        allSlauBatches.sort((a, b) => {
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
        
        slauBatchOptions.value = allSlauBatches
        console.log('📊 [WholBatchCreate] 排序后的屠宰批号列表:', slauBatchOptions.value.map(item => ({
          batchId: item.batchId || item.batch_id,
          batchDate: item.batchDate || item.batch_date,
          enterpriseName: item.enterpriseName,
          isToday: (item.batchDate === today || item.batch_date === today)
        })))
        
        // 如果有数据，自动选择第一个作为默认值
        if (slauBatchOptions.value.length > 0) {
          form.sbId = slauBatchOptions.value[0].sbId || slauBatchOptions.value[0].sb_id
          form.type = slauBatchOptions.value[0].type
          console.log('🎯 [WholBatchCreate] 自动选择第一个屠宰批号:', form.sbId, '批号:', slauBatchOptions.value[0].batchId || slauBatchOptions.value[0].batch_id)
        } else {
          console.warn('⚠️ [WholBatchCreate] 没有找到任何屠宰批号')
        }
      } catch (error) {
        console.error('❌ [WholBatchCreate] 加载屠宰批号失败:', error)
        ElMessage.error('加载屠宰批号失败: ' + (error.message || '未知错误'))
        slauBatchOptions.value = []
      }
    }

    // 获取下一个批号
    const getNextBatchId = async () => {
      try {
        const resp = await wholBatchAPI.nextId()
        if (resp && resp.code === 0 && resp.data?.nextBatchId) {
          nextBatchId.value = resp.data.nextBatchId
          form.batchId = resp.data.nextBatchId
        } else {
          const d = new Date()
          const y = d.getFullYear()
          const m = String(d.getMonth() + 1).padStart(2, '0')
          const day = String(d.getDate()).padStart(2, '0')
          const fallbackId = `WB${y}${m}${day}001`
          nextBatchId.value = fallbackId
          form.batchId = fallbackId
        }
        await ensureUniqueNextId()
      } catch (e) { 
        console.warn('whol nextId failed:', e)
        const d = new Date()
        const y = d.getFullYear()
        const m = String(d.getMonth() + 1).padStart(2, '0')
        const day = String(d.getDate()).padStart(2, '0')
        const fallbackId = `WB${y}${m}${day}001`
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
          const res = await wholBatchAPI.exists(candidate)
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
      } catch (e) { console.warn('ensureUniqueNextId (whol) failed:', e) }
    }

    const handleSlauBatchChange = (value) => {
      console.log('选择的屠宰批号ID:', value)
    }

    const fillSampleData = () => {
      // 随机选择批发类型
      const wholesaleTypes = ['猪肉批发', '牛肉批发', '鸡肉批发', '羊肉批发', '鸭肉批发']
      
      const randomType = wholesaleTypes[Math.floor(Math.random() * wholesaleTypes.length)]
      
      // 填充示例数据（不包含批号，批号由后端自动生成）
      form.type = randomType
      form.batchDate = new Date().toISOString().split('T')[0] // 今天的日期
      
      // 如果有可用的屠宰批号，选择第一个（已排序，优先当天的）
      if (slauBatchOptions.value.length > 0) {
        form.sbId = slauBatchOptions.value[0].sbId || slauBatchOptions.value[0].sb_id
        form.type = slauBatchOptions.value[0].type
        console.log('🎯 [WholBatchCreate] 示例数据自动选择屠宰批号:', form.sbId, '批号:', slauBatchOptions.value[0].batchId || slauBatchOptions.value[0].batch_id)
      } else {
        console.warn('⚠️ [WholBatchCreate] 没有可用的屠宰批号供选择')
      }
      
      ElMessage.success(`示例数据已填入表单 - ${randomType}`)
    }

    const handleSubmit = async () => {
      try {
        await formRef.value.validate()
        loading.value = true
        
        console.log('=== 创建批发批号 ===')
        console.log('提交数据:', form)
        await wholBatchAPI.create(form)
        ElMessage.success('批发批号创建成功')
        router.push('/circulation/whol/batch')
      } catch (error) {
        console.error('创建失败:', error)
        ElMessage.error('创建失败')
      } finally {
        loading.value = false
      }
    }

    const goBack = () => {
      router.push('/circulation/whol/batch')
    }

    onMounted(() => {
      // 默认今天
      form.batchDate = new Date().toISOString().split('T')[0]
      loadSlauBatches()
      getNextBatchId()
    })

    return {
      formRef,
      form,
      rules,
      loading,
      slauBatchOptions,
      nextBatchId,
      handleSlauBatchChange,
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
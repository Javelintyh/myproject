<template>
  <MobileContainer>
    <PageHeader title="新建养殖批号" />
    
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

        <el-form-item label="产品类型" prop="type">
          <el-input v-model="form.type" placeholder="请输入产品类型" />
        </el-form-item>

        <el-form-item label="检疫证号" prop="acqId">
          <el-input v-model="form.acqId" placeholder="请输入检疫证号" />
        </el-form-item>

        <el-form-item label="检疫员" prop="testName">
          <el-input v-model="form.testName" placeholder="请输入检疫员姓名" />
        </el-form-item>

        <el-form-item label="批号日期" prop="batchDate">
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
import { farmBatchAPI } from '@/api/circulation'

export default {
  name: 'FarmBatchCreate',
  components: {
    MobileContainer,
    PageHeader,
    BottomNavigation
  },
  setup() {
    const router = useRouter()
    const formRef = ref()
    const loading = ref(false)
    const batchIdExists = ref(false)
    const nextBatchId = ref('')

    const form = reactive({
      batchId: '',
      type: '',
      acqId: '',
      testName: '',
      batchDate: ''
    })

    const rules = {
      type: [
        { required: true, message: '请输入产品类型', trigger: 'blur' }
      ],
      acqId: [
        { required: true, message: '请输入检疫证号', trigger: 'blur' }
      ],
      testName: [
        { required: true, message: '请输入检疫员姓名', trigger: 'blur' }
      ],
      batchDate: [
        { required: true, message: '请选择批号日期', trigger: 'change' }
      ]
    }

    // 获取下一个批号
    const getNextBatchId = async () => {
      try {
        const resp = await farmBatchAPI.nextId()
        if (resp && resp.code === 0 && resp.data?.nextBatchId) {
          nextBatchId.value = resp.data.nextBatchId
          form.batchId = resp.data.nextBatchId
        } else {
          const d = new Date()
          const y = d.getFullYear()
          const m = String(d.getMonth() + 1).padStart(2, '0')
          const day = String(d.getDate()).padStart(2, '0')
          const fallbackId = `FB${y}${m}${day}001`
          nextBatchId.value = fallbackId
          form.batchId = fallbackId
        }
        await ensureUniqueNextId()
      } catch (e) { 
        console.warn('farm nextId failed:', e)
        const d = new Date()
        const y = d.getFullYear()
        const m = String(d.getMonth() + 1).padStart(2, '0')
        const day = String(d.getDate()).padStart(2, '0')
        const fallbackId = `FB${y}${m}${day}001`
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
          const res = await farmBatchAPI.exists(candidate)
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
      } catch (e) { console.warn('ensureUniqueNextId (farm) failed:', e) }
    }

    const handleSubmit = async () => {
      if (!formRef.value) return

      try {
        const valid = await formRef.value.validate()
        if (!valid) return

        loading.value = true
        await farmBatchAPI.create(form)

        ElMessage.success('创建成功')
        router.push('/circulation/farm/batch')

      } catch (error) {
        console.error('创建失败:', error)
        ElMessage.error('创建失败')
      } finally {
        loading.value = false
      }
    }

    const fillSampleData = () => {
      // 随机选择产品类型
      const productTypes = ['优质猪肉', '生态牛肉', '散养鸡肉', '有机羊肉', '绿色鸭肉']
      const inspectors = ['张检疫员', '李检疫员', '王检疫员', '赵检疫员', '钱检疫员']
      
      const randomType = productTypes[Math.floor(Math.random() * productTypes.length)]
      const randomInspector = inspectors[Math.floor(Math.random() * inspectors.length)]
      
      // 填充示例数据（不包含批号，批号由后端自动生成）
      form.type = randomType
      form.acqId = `ACQ${Date.now()}${Math.floor(Math.random() * 100)}`
      form.testName = randomInspector
      form.batchDate = new Date().toISOString().split('T')[0] // 今天的日期
      
      ElMessage.success(`示例数据已填入表单 - ${randomType}`)
    }

    const goBack = () => {
      router.push('/circulation/farm/batch')
    }

    // 页面加载时获取下一个批号
    onMounted(() => {
      // 默认今天
      form.batchDate = new Date().toISOString().split('T')[0]
      getNextBatchId()
    })

    return {
      formRef,
      form,
      rules,
      loading,
      batchIdExists,
      nextBatchId,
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
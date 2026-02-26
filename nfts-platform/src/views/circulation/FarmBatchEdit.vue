<template>
  <MobileContainer>
    <PageHeader 
      title="编辑养殖批号" 
      :show-back="true"
    />
    
    <div class="form-container">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        class="batch-form"
      >
        <el-form-item label="批号" prop="batchId">
          <el-input
            v-model="form.batchId"
            placeholder="请输入批号"
            disabled
            style="background-color: #f5f7fa;"
          />
        </el-form-item>
        
        <el-form-item label="产品类型" prop="type">
          <el-input
            v-model="form.type"
            placeholder="请输入产品类型"
          />
        </el-form-item>
        
        <el-form-item label="检疫证号" prop="acqId">
          <el-input
            v-model="form.acqId"
            placeholder="请输入检疫证号"
          />
        </el-form-item>
        
        <el-form-item label="检疫员" prop="testName">
          <el-input
            v-model="form.testName"
            placeholder="请输入检疫员姓名"
          />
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

        <!-- 状态管理区域 -->
        <el-form-item label="当前状态">
          <div class="status-section">
            <el-tag :type="getStateTagType(form.state)" size="large">
              {{ getStateTextDetailed(form.state) }}
            </el-tag>
            <div class="status-actions">
              <!-- 养殖企业是源头企业，可以自己确认自己的批号 -->
              <el-button 
                v-if="form.state === 0" 
                type="warning" 
                size="small"
                @click="changeState(1)"
                :loading="stateChanging"
              >
                提交审核
              </el-button>
              <!-- 养殖企业可以自己确认通过（源头企业） -->
              <el-button 
                v-if="form.state === 1" 
                type="success" 
                size="small"
                @click="changeState(2)"
                :loading="stateChanging"
              >
                确认通过
              </el-button>
              <!-- 设为草稿按钮 -->
              <el-button 
                v-if="form.state === 2" 
                type="info" 
                size="small"
                @click="changeState(0)"
                :loading="stateChanging"
              >
                设为草稿
              </el-button>
            </div>
          </div>
        </el-form-item>
        
        <!-- 操作按钮区域 -->
        <div class="action-buttons">
          <el-button 
            type="primary" 
            @click="handleSubmit"
            :loading="submitting"
            size="large"
          >
            保存修改
          </el-button>
          <el-button 
            @click="goBack"
            size="large"
          >
            取消
          </el-button>
        </div>
      </el-form>
    </div>
  </MobileContainer>
</template>

<script>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import MobileContainer from '@/components/common/MobileContainer.vue'
import PageHeader from '@/components/common/PageHeader.vue'
import { farmBatchAPI } from '@/api/circulation'
import { getStateTextDetailed, getStateTagType } from '@/utils/stateConfig'

export default {
  name: 'FarmBatchEdit',
  components: {
    MobileContainer,
    PageHeader
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    const formRef = ref()
    const submitting = ref(false)
    const stateChanging = ref(false)
    
    const form = reactive({
      fbId: null,
      batchId: '',
      type: '',
      acqId: '',
      testName: '',
      batchDate: '',
      state: 0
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
    
    // 加载批号详情
    const loadBatchDetail = async () => {
      console.log('🔄 [FarmBatchEdit] 开始加载批号详情')
      console.log('📋 [FarmBatchEdit] 批号ID:', route.params.id)
      
      try {
        const id = route.params.id
        console.log('📤 [FarmBatchEdit] 发送详情查询请求，ID:', id)
        
        const response = await farmBatchAPI.getDetail(id)
        console.log('📥 [FarmBatchEdit] 详情查询响应:', JSON.stringify(response, null, 2))
        
        if (response && response.code === 0) {
          console.log('📋 [FarmBatchEdit] 详情数据:', JSON.stringify(response.data, null, 2))
          console.log('🔄 [FarmBatchEdit] 更新表单数据前，当前状态:', form.state)
          
          Object.assign(form, response.data)
          
          console.log('✅ [FarmBatchEdit] 表单数据已更新，新状态:', form.state)
          console.log('📋 [FarmBatchEdit] 更新后的表单数据:', JSON.stringify(form, null, 2))
        } else {
          console.error('❌ [FarmBatchEdit] 详情查询失败:', response?.message)
        }
      } catch (error) {
        console.error('💥 [FarmBatchEdit] 加载批号详情异常:', error)
        ElMessage.error('加载批号详情失败')
      }
    }

    // 状态相关函数 - 使用统一配置
    const stateTagType = getStateTagType
    const stateText = getStateTextDetailed

    // 改变状态
    const changeState = async (newState) => {
      console.log('🔄 [FarmBatchEdit] 开始状态更新流程')
      console.log('📋 [FarmBatchEdit] 当前状态:', form.state, '→ 新状态:', newState)
      console.log('📋 [FarmBatchEdit] 当前表单数据:', JSON.stringify(form, null, 2))
      
      try {
        stateChanging.value = true
        
        // 构造符合后端DTO的数据结构
        const updateData = {
          fbId: form.fbId,
          type: form.type,
          acqId: form.acqId,
          testName: form.testName,
          batchDate: form.batchDate,
          state: newState
        }
        
        console.log('📤 [FarmBatchEdit] 发送更新请求:', JSON.stringify(updateData, null, 2))
        
        const response = await farmBatchAPI.update(updateData)
        console.log('📥 [FarmBatchEdit] 后端响应:', JSON.stringify(response, null, 2))
        
        if (response && response.code === 0) {
          console.log('✅ [FarmBatchEdit] 后端更新成功，开始更新前端状态')
          
          // 保存旧状态用于对比
          const oldState = form.state
          form.state = newState
          
          console.log('🔄 [FarmBatchEdit] 前端状态已更新:', oldState, '→', form.state)
          
          // 强制触发响应式更新
          await nextTick()
          console.log('⚡ [FarmBatchEdit] nextTick完成，响应式更新已触发')
          
          ElMessage.success('状态更新成功')
          
          // 强制刷新数据以确保状态同步
          console.log('🔄 [FarmBatchEdit] 开始重新加载数据以确认状态同步')
          await loadBatchDetail()
          console.log('✅ [FarmBatchEdit] 数据重新加载完成')
        } else {
          console.error('❌ [FarmBatchEdit] 后端更新失败:', response?.message)
          ElMessage.error(response?.message || '状态更新失败')
        }
      } catch (error) {
        console.error('💥 [FarmBatchEdit] 状态更新异常:', error)
        ElMessage.error('状态更新失败')
      } finally {
        stateChanging.value = false
        console.log('🏁 [FarmBatchEdit] 状态更新流程结束')
      }
    }


    // 返回
    const goBack = () => {
      router.push('/circulation/farm/batch')
    }
    
    // 提交表单
    const handleSubmit = async () => {
      if (!formRef.value) return
      
      try {
        await formRef.value.validate()
        submitting.value = true
        
        // 构造符合后端DTO的数据结构
        const updateData = {
          fbId: form.fbId,
          type: form.type,
          acqId: form.acqId,
          testName: form.testName,
          batchDate: form.batchDate,
          state: form.state
        }
        
        const response = await farmBatchAPI.update(updateData)
        if (response && response.code === 0) {
          ElMessage.success('更新成功')
          router.push('/circulation/farm/batch')
        } else {
          ElMessage.error(response?.message || '更新失败')
        }
      } catch (error) {
        if (error !== false) {
          console.error('更新失败:', error)
          ElMessage.error('更新失败')
        }
      } finally {
        submitting.value = false
      }
    }
    
    onMounted(() => {
      loadBatchDetail()
    })
    
    return {
      formRef,
      form,
      rules,
      submitting,
      stateChanging,
      getStateTagType: stateTagType,
      getStateTextDetailed: stateText,
      changeState,
      goBack,
      handleSubmit
    }
  }
}
</script>

<style scoped>
.form-container {
  padding: 20px 20px 80px 20px; /* 增加底部内边距，避免被底部导航栏遮挡 */
  background: white;
  margin: 16px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.batch-form {
  width: 100%;
}

.batch-form .el-form-item {
  margin-bottom: 24px;
}

.batch-form .el-form-item__label {
  font-weight: 500;
  color: #333;
  font-size: 14px;
}

/* 状态管理区域 */
.status-section {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.status-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

/* 操作按钮区域 */
.action-buttons {
  display: flex;
  gap: 12px;
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid #f0f0f0;
}

.action-buttons .el-button {
  flex: 1;
  height: 48px;
  font-size: 16px;
  font-weight: 500;
}

/* 发布状态样式 */
.el-switch {
  --el-switch-on-color: #67c23a;
  --el-switch-off-color: #dcdfe6;
}

/* 状态标签样式 */
.el-tag {
  font-weight: 500;
  padding: 8px 16px;
  border-radius: 6px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .form-container {
    margin: 8px;
    padding: 12px 12px 80px 12px; /* 移动端也增加底部内边距 */
  }
  
  .status-section {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .status-actions {
    width: 100%;
    justify-content: flex-start;
  }
  
  .action-buttons {
    flex-direction: column;
  }
}
</style>





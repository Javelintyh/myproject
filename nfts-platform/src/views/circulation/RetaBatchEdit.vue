<template>
  <MobileContainer>
    <PageHeader 
      title="编辑零售批号" 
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
        
        <el-form-item label="批发批号" prop="wbId">
          <el-select
            v-model="form.wbId"
            placeholder="请选择批发批号"
            style="width: 100%"
            disabled
          >
            <el-option
              v-for="item in wholBatchOptions"
              :key="item.wbId"
              :label="`${item.batchId} - ${item.type}`"
              :value="item.wbId"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="产品类型" prop="type">
          <el-input
            v-model="form.type"
            placeholder="请输入产品类型"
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

        <el-form-item label="溯源码" prop="sourceId">
          <el-input
            v-model="form.sourceId"
            placeholder="请输入溯源码"
            disabled
            style="background-color: #f5f7fa;"
          />
        </el-form-item>

        <!-- 状态管理区域 -->
        <el-form-item label="当前状态">
          <div class="status-section">
            <el-tag :type="getStateTagType(form.state)" size="large">
              {{ getStateTextDetailed(form.state) }}
            </el-tag>
            <div class="status-actions">
              <!-- 零售企业可以提交审核 -->
              <el-button 
                v-if="form.state === 0" 
                type="warning" 
                size="small"
                @click="changeState(1)"
                :loading="stateChanging"
              >
                提交审核
              </el-button>
              <!-- 零售企业不能自己确认通过，必须等待上游企业确认 -->
              <el-button 
                v-if="form.state === 1 && isRetaEnterprise" 
                type="info" 
                size="small"
                disabled
              >
                等待上游企业确认
              </el-button>
              <!-- 零售企业编辑页面不显示确认通过按钮 -->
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
import { useStore } from 'vuex'
import { ElMessage } from 'element-plus'
import MobileContainer from '@/components/common/MobileContainer.vue'
import PageHeader from '@/components/common/PageHeader.vue'
import { retaBatchAPI, wholBatchAPI } from '@/api/circulation'
import { getStateTextDetailed, getStateTagType } from '@/utils/stateConfig'

export default {
  name: 'RetaBatchEdit',
  components: {
    MobileContainer,
    PageHeader
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    const store = useStore()
    const formRef = ref()
    const submitting = ref(false)
    const stateChanging = ref(false)
    const wholBatchOptions = ref([])
    
    // 获取当前用户信息
    const userInfo = store.getters.getUserInfo
    const isRetaEnterprise = userInfo && userInfo.type === 4 // 零售企业类型为4
    
    const form = reactive({
      rbId: null,
      batchId: '',
      wbId: null,
      type: '',
      batchDate: '',
      sourceId: '',
      state: 0
    })
    
    const rules = {
      type: [
        { required: true, message: '请输入产品类型', trigger: 'blur' }
      ],
      batchDate: [
        { required: true, message: '请选择批号日期', trigger: 'change' }
      ]
    }
    
    // 加载批发批号选项
    const loadWholBatches = async () => {
      try {
        const response = await wholBatchAPI.getList({})
        if (response && response.code === 0) {
          const items = response.data?.items || []
          wholBatchOptions.value = items.map(item => ({
            wbId: item.batch_pk || item.wb_id,
            batchId: item.batch_id,
            type: item.type
          }))
        }
      } catch (error) {
        console.error('加载批发批号失败:', error)
      }
    }
    
    // 加载批号详情
    const loadBatchDetail = async () => {
      try {
        const id = route.params.id
        const response = await retaBatchAPI.getDetail(id)
        if (response && response.code === 0) {
          Object.assign(form, response.data)
        }
      } catch (error) {
        console.error('加载批号详情失败:', error)
        ElMessage.error('加载批号详情失败')
      }
    }

    // 状态相关函数

    // 改变状态
    const changeState = async (newState) => {
      try {
        stateChanging.value = true
        
        // 构造符合后端DTO的数据结构
        const updateData = {
          rbId: form.rbId,
          type: form.type,
          batchDate: form.batchDate,
          sourceId: form.sourceId,
          state: newState
        }
        
        const response = await retaBatchAPI.update(updateData)
        if (response && response.code === 0) {
          form.state = newState
          
          // 强制触发响应式更新
          await nextTick()
          
          ElMessage.success('状态更新成功')
          
          // 强制刷新数据以确保状态同步
          await loadBatchDetail()
        } else {
          ElMessage.error(response?.message || '状态更新失败')
        }
      } catch (error) {
        console.error('状态更新失败:', error)
        ElMessage.error('状态更新失败')
      } finally {
        stateChanging.value = false
      }
    }


    // 返回
    const goBack = () => {
      router.push('/circulation/reta/batch')
    }
    
    // 提交表单
    const handleSubmit = async () => {
      if (!formRef.value) return
      
      try {
        await formRef.value.validate()
        submitting.value = true
        
        // 构造符合后端DTO的数据结构
        const updateData = {
          rbId: form.rbId,
          type: form.type,
          batchDate: form.batchDate,
          sourceId: form.sourceId,
          state: form.state
        }
        
        const response = await retaBatchAPI.update(updateData)
        if (response && response.code === 0) {
          ElMessage.success('更新成功')
          router.push('/circulation/reta/batch')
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
      loadWholBatches()
      loadBatchDetail()
    })
    
    return {
      formRef,
      form,
      rules,
      submitting,
      stateChanging,
      wholBatchOptions,
      isRetaEnterprise,
      getStateTagType,
      getStateTextDetailed,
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
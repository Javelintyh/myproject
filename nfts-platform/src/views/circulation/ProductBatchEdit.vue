<template>
  <MobileContainer>
    <PageHeader 
      title="编辑产品批号" 
      :show-back="true" 
      back-to="/circulation/product-batch" 
    />
    
    <!-- 顶部占位图 -->
    <PlaceholderImage height="200px" />
    
    <!-- 表单 -->
    <div class="form-container">
      <el-form 
        ref="formRef" 
        :model="form" 
        :rules="rules" 
        label-width="120px"
        class="product-form"
      >
        <el-form-item label="产品批号" prop="batchNumber">
          <el-input 
            v-model="form.batchNumber" 
            placeholder="请输入产品批号"
            size="large"
          />
        </el-form-item>
        
        <el-form-item label="产品品种" prop="variety">
          <el-input 
            v-model="form.variety" 
            placeholder="请输入产品品种"
            size="large"
          />
        </el-form-item>
        
        <el-form-item label="动物检验检疫合格证" prop="quarantineCertificate">
          <el-input 
            v-model="form.quarantineCertificate" 
            placeholder="请输入检疫合格证号"
            size="large"
          />
        </el-form-item>
        
        <el-form-item label="官方检疫员名称" prop="quarantineOfficer">
          <el-input 
            v-model="form.quarantineOfficer" 
            placeholder="请输入检疫员姓名"
            size="large"
          />
        </el-form-item>
        
        <el-form-item label="是否发布" prop="isPublished">
          <el-checkbox v-model="form.isPublished">
            发布此产品批号
          </el-checkbox>
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="primary" 
            size="large" 
            class="submit-btn"
            :loading="loading"
            @click="handleSubmit"
          >
            更新
          </el-button>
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
import PlaceholderImage from '@/components/common/PlaceholderImage.vue'
import BottomNavigation from '@/components/common/BottomNavigation.vue'
// import { productBatchAPI } from '@/api/circulation'

export default {
  name: 'ProductBatchEdit',
  components: {
    MobileContainer,
    PageHeader,
    PlaceholderImage,
    BottomNavigation
  },
  setup() {
    const router = useRouter()
    // const route = useRoute()
    const formRef = ref()
    const loading = ref(false)
    // const productId = route.params.id
    
    const form = reactive({
      batchNumber: '',
      variety: '',
      quarantineCertificate: '',
      quarantineOfficer: '',
      isPublished: false
    })
    
    const rules = {
      batchNumber: [
        { required: true, message: '请输入产品批号', trigger: 'blur' }
      ],
      variety: [
        { required: true, message: '请输入产品品种', trigger: 'blur' }
      ],
      quarantineCertificate: [
        { required: true, message: '请输入检疫合格证号', trigger: 'blur' }
      ],
      quarantineOfficer: [
        { required: true, message: '请输入检疫员姓名', trigger: 'blur' }
      ]
    }
    
    const loadProductDetail = async () => {
      try {
        loading.value = true
        
        // 调用获取详情API
        // const response = await productBatchAPI.getDetail(productId)
        // Object.assign(form, response.data)
        
        // 使用模拟数据
        Object.assign(form, {
          batchNumber: '3216546',
          variety: '生猪',
          quarantineCertificate: '3546864',
          quarantineOfficer: '张检疫员',
          isPublished: true
        })
        
      } catch (error) {
        console.error('加载产品详情失败:', error)
        ElMessage.error('加载数据失败')
      } finally {
        loading.value = false
      }
    }
    
    const handleSubmit = async () => {
      if (!formRef.value) return
      
      try {
        const valid = await formRef.value.validate()
        if (!valid) return
        
        loading.value = true
        
        // 调用更新API
        // await productBatchAPI.update(productId, form)
        
        ElMessage.success('产品批号更新成功')
        router.push('/circulation/product-batch')
        
      } catch (error) {
        console.error('更新失败:', error)
        ElMessage.error(error.response?.data?.message || '更新失败')
      } finally {
        loading.value = false
      }
    }
    
    onMounted(() => {
      loadProductDetail()
    })
    
    return {
      formRef,
      form,
      rules,
      loading,
      handleSubmit
    }
  }
}
</script>

<style scoped>
.form-container {
  padding: 16px 16px 80px 16px; /* 增加底部内边距，避免被底部导航栏遮挡 */
  background: white;
  margin: 16px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.product-form {
  width: 100%;
}

.product-form .el-form-item {
  margin-bottom: 20px;
}

.product-form .el-form-item__label {
  font-weight: 500;
  color: #333;
}

.submit-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 8px;
  transition: all 0.3s;
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.3);
}

/* 响应式设计 */
@media (max-width: 480px) {
  .form-container {
    margin: 8px;
    padding: 12px 12px 80px 12px; /* 移动端也增加底部内边距 */
  }
  
  .product-form .el-form-item {
    margin-bottom: 16px;
  }
  
  .product-form .el-form-item__label {
    font-size: 14px;
  }
}
</style>

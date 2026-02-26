<template>
  <div class="enterprise-edit">
    <div class="page-header">
      <div class="header-left">
        <BackButton to="/admin/dashboard" class="back-btn" />
      </div>
      <h1>编辑企业</h1>
      <div class="header-spacer"></div>
    </div>
    
    <div class="form-container">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        class="enterprise-form"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="企业名称" prop="name">
              <el-input
                v-model="form.name"
                placeholder="请输入企业名称"
                size="large"
              />
            </el-form-item>
          </el-col>
          
          <el-col :span="12">
            <el-form-item label="企业类型" prop="type">
              <el-select
                v-model="form.type"
                placeholder="请选择企业类型"
                size="large"
                style="width: 100%"
              >
                <el-option label="养殖企业" :value="1" />
                <el-option label="屠宰企业" :value="2" />
                <el-option label="批发商" :value="3" />
                <el-option label="零售商" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所属省份" prop="province">
              <el-select
                v-model="form.province"
                placeholder="请选择省份"
                size="large"
                style="width: 100%"
                @change="handleProvinceChange"
              >
                <el-option 
                  v-for="province in provinces" 
                  :key="province.value" 
                  :label="province.label" 
                  :value="province.value" 
                />
              </el-select>
            </el-form-item>
          </el-col>
          
          <el-col :span="12">
            <el-form-item label="所属城市" prop="city">
              <el-select
                v-model="form.city"
                placeholder="请选择城市"
                size="large"
                style="width: 100%"
                :disabled="!form.province"
              >
                <el-option 
                  v-for="city in cities" 
                  :key="city.value" 
                  :label="city.label" 
                  :value="city.value" 
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="详细地址" prop="address">
          <el-input
            v-model="form.address"
            placeholder="请输入详细地址"
            size="large"
            type="textarea"
            :rows="3"
          />
        </el-form-item>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="营业执照号" prop="license">
              <el-input
                v-model="form.license"
                placeholder="请输入营业执照号"
                size="large"
              />
            </el-form-item>
          </el-col>
          
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactPerson">
              <el-input
                v-model="form.contactPerson"
                placeholder="请输入联系人姓名"
                size="large"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input
                v-model="form.contactPhone"
                placeholder="请输入联系电话"
                size="large"
              />
            </el-form-item>
          </el-col>
          
          <el-col :span="12">
            <el-form-item label="邮箱地址" prop="email">
              <el-input
                v-model="form.email"
                placeholder="请输入邮箱地址"
                size="large"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="登录编码" prop="loginCode">
              <el-input
                v-model="form.loginCode"
                placeholder="请输入登录编码"
                size="large"
              />
            </el-form-item>
          </el-col>
          
          <el-col :span="12">
            <el-form-item label="登录密码" prop="password">
              <el-input
                v-model="form.password"
                type="password"
                placeholder="请输入新密码（留空则不修改）"
                size="large"
                show-password
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item>
          <div class="form-actions">
            <el-button size="large" @click="goBack">
              取消
            </el-button>
            <el-button 
              type="primary" 
              size="large" 
              @click="handleSubmit"
              :loading="loading"
            >
              更新企业
            </el-button>
          </div>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import BackButton from '@/components/common/BackButton.vue'
// import { enterpriseManagementAPI } from '@/api/admin'

export default {
  name: 'EnterpriseEdit',
  components: {
    BackButton
  },
  setup() {
    const router = useRouter()
    // const route = useRoute()
    const formRef = ref()
    const loading = ref(false)
    // const enterpriseId = route.params.id
    
    const form = reactive({
      name: '',
      type: '',
      province: '',
      city: '',
      address: '',
      license: '',
      contactPerson: '',
      contactPhone: '',
      email: '',
      loginCode: '',
      password: ''
    })
    
    // 省份数据
    const provinces = ref([
      { label: '辽宁省', value: 'liaoning' },
      { label: '山东省', value: 'shandong' },
      { label: '浙江省', value: 'zhejiang' },
      { label: '湖南省', value: 'hunan' },
      { label: '湖北省', value: 'hubei' },
      { label: '河南省', value: 'henan' },
      { label: '广东省', value: 'guangdong' },
      { label: '江苏省', value: 'jiangsu' }
    ])
    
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
      form.city = ''
      cities.value = cityData[province] || []
    }
    
    // 表单验证规则
    const rules = reactive({
      name: [
        { required: true, message: '请输入企业名称', trigger: 'blur' }
      ],
      type: [
        { required: true, message: '请选择企业类型', trigger: 'change' }
      ],
      province: [
        { required: true, message: '请选择省份', trigger: 'change' }
      ],
      city: [
        { required: true, message: '请选择城市', trigger: 'change' }
      ],
      address: [
        { required: true, message: '请输入详细地址', trigger: 'blur' }
      ],
      license: [
        { required: true, message: '请输入营业执照号', trigger: 'blur' }
      ],
      contactPerson: [
        { required: true, message: '请输入联系人姓名', trigger: 'blur' }
      ],
      contactPhone: [
        { required: true, message: '请输入联系电话', trigger: 'blur' },
        { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
      ],
      email: [
        { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
      ],
      loginCode: [
        { required: true, message: '请输入登录编码', trigger: 'blur' },
        { min: 6, max: 20, message: '登录编码长度在6到20个字符', trigger: 'blur' }
      ],
      password: [
        { min: 6, max: 20, message: '密码长度在6到20个字符', trigger: 'blur' }
      ]
    })
    
    const loadEnterpriseData = async () => {
      try {
        loading.value = true
        
        // 调用获取企业详情API
        // const response = await enterpriseManagementAPI.getDetail(enterpriseId)
        // const data = response.data
        
        // 模拟数据
        const data = {
          name: '亚西亚鲜肉铺',
          type: 'retail',
          province: 'shandong',
          city: 'jinan',
          address: '济南市历下区泉城路123号',
          license: '91370100MA3ABC123D',
          contactPerson: '张三',
          contactPhone: '13800138000',
          email: 'zhangsan@example.com',
          loginCode: 'ysxr001',
          password: ''
        }
        
        Object.assign(form, data)
        
        // 根据省份加载城市
        if (data.province) {
          cities.value = cityData[data.province] || []
        }
        
      } catch (error) {
        console.error('加载企业数据失败:', error)
        ElMessage.error('加载企业数据失败')
      } finally {
        loading.value = false
      }
    }
    
    const handleSubmit = async () => {
      try {
        await formRef.value.validate()
        loading.value = true
        
        // 调用更新企业API
        // await enterpriseManagementAPI.update(enterpriseId, form)
        
        ElMessage.success('企业更新成功')
        router.push('/admin/dashboard')
        
      } catch (error) {
        console.error('更新失败:', error)
        ElMessage.error('更新失败，请检查输入信息')
      } finally {
        loading.value = false
      }
    }
    
    const goBack = () => {
      router.push('/admin/dashboard')
    }
    
    onMounted(() => {
      loadEnterpriseData()
    })
    
    return {
      formRef,
      form,
      rules,
      loading,
      provinces,
      cities,
      handleProvinceChange,
      handleSubmit,
      goBack
    }
  }
}
</script>

<style scoped>
.enterprise-edit {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.header-left {
  flex: 1;
}

.page-header h1 {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin: 0;
  text-align: center;
  flex: 1;
}

.header-spacer {
  flex: 1;
}

.back-btn {
  color: #666;
  padding: 6px 8px;
  border-radius: 6px;
  background: #f5f5f5;
  transition: all 0.3s;
  font-size: 14px;
  width: fit-content;
  max-width: 80px;
}

.back-btn:hover {
  background: #e0e0e0;
  color: #333;
}

.form-container {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 30px;
}

.enterprise-form {
  max-width: 800px;
  margin: 0 auto;
}

.form-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 30px;
}

/* 移动端样式 */
@media (max-width: 768px) {
  .enterprise-edit {
    padding: 10px;
  }
  
  .form-container {
    padding: 20px;
  }
  
  .enterprise-form {
    max-width: 100%;
  }
  
  .enterprise-form .el-col {
    width: 100% !important;
  }
}
</style>

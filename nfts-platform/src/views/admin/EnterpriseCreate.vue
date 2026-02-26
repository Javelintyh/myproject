<template>
  <MobileContainer>
    <PageHeader title="创建企业" />
    
    <div class="form-container">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        @submit.prevent="handleSubmit"
      >
        <el-form-item label="企业编码" prop="code">
          <el-input v-model="form.code" placeholder="请输入企业编码" />
        </el-form-item>

        <el-form-item label="登录密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入登录密码" show-password />
        </el-form-item>

        <el-form-item label="企业名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入企业名称" />
        </el-form-item>

        <el-form-item label="企业类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择企业类型" style="width: 100%">
            <el-option label="养殖企业" :value="1" />
            <el-option label="屠宰企业" :value="2" />
            <el-option label="批发商" :value="3" />
            <el-option label="零售商" :value="4" />
          </el-select>
        </el-form-item>

        <el-form-item label="省份" prop="provId">
          <el-select v-model="form.provId" placeholder="请选择省份" style="width: 100%" @change="handleProvinceChange">
            <el-option
              v-for="province in provinces"
              :key="province.provId"
              :label="province.provName"
              :value="province.provId"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="城市" prop="cityId">
          <el-select v-model="form.cityId" placeholder="请选择城市" style="width: 100%" :disabled="!form.provId">
            <el-option
              v-for="city in cities"
              :key="city.cityId"
              :label="city.cityName"
              :value="city.cityId"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="详细地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入详细地址" />
        </el-form-item>

        <el-form-item label="法人代表" prop="corporation">
          <el-input v-model="form.corporation" placeholder="请输入法人代表姓名" />
        </el-form-item>

        <el-form-item label="联系电话" prop="telephone">
          <el-input v-model="form.telephone" placeholder="请输入联系电话" />
        </el-form-item>

        <!-- 根据企业类型显示不同的资质字段 -->
        <template v-if="form.type === 1">
          <!-- 养殖企业 -->
          <el-form-item label="环保证号" prop="epId">
            <el-input v-model="form.epId" placeholder="请输入环保证号" />
          </el-form-item>
          <el-form-item label="检疫证号" prop="aqId">
            <el-input v-model="form.aqId" placeholder="请输入检疫证号" />
          </el-form-item>
          <el-form-item label="兽医证号" prop="vetId">
            <el-input v-model="form.vetId" placeholder="请输入兽医证号" />
          </el-form-item>
        </template>

        <template v-else-if="form.type === 2">
          <!-- 屠宰企业 -->
          <el-form-item label="营业执照号" prop="businessId">
            <el-input v-model="form.businessId" placeholder="请输入营业执照号" />
          </el-form-item>
          <el-form-item label="检疫证号" prop="aqId">
            <el-input v-model="form.aqId" placeholder="请输入检疫证号" />
          </el-form-item>
        </template>

        <template v-else-if="form.type === 3">
          <!-- 批发商 -->
          <el-form-item label="流通证号" prop="cirId">
            <el-input v-model="form.cirId" placeholder="请输入流通证号" />
          </el-form-item>
          <el-form-item label="经营证号" prop="operId">
            <el-input v-model="form.operId" placeholder="请输入经营证号" />
          </el-form-item>
        </template>

        <template v-else-if="form.type === 4">
          <!-- 零售商 -->
          <el-form-item label="经营证号" prop="operId">
            <el-input v-model="form.operId" placeholder="请输入经营证号" />
          </el-form-item>
        </template>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="loading">
            创建企业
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
import { nodeManagementAPI } from '@/api/admin'
import { metaAPI } from '@/api/circulation'

export default {
  name: 'EnterpriseCreate',
  components: {
    MobileContainer,
    PageHeader,
    BottomNavigation
  },
  setup() {
    const router = useRouter()
    const formRef = ref()
    const loading = ref(false)
    const provinces = ref([])
    const cities = ref([])

    const form = reactive({
      code: '',
      password: '',
      name: '',
      type: null,
      provId: null,
      cityId: null,
      address: '',
      corporation: '',
      telephone: '',
      businessId: '',
      epId: '',
      aqId: '',
      vetId: '',
      cirId: '',
      operId: ''
    })

    const rules = {
      code: [
        { required: true, message: '请输入企业编码', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入登录密码', trigger: 'blur' },
        { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
      ],
      name: [
        { required: true, message: '请输入企业名称', trigger: 'blur' }
      ],
      type: [
        { required: true, message: '请选择企业类型', trigger: 'change' }
      ],
      provId: [
        { required: true, message: '请选择省份', trigger: 'change' }
      ],
      cityId: [
        { required: true, message: '请选择城市', trigger: 'change' }
      ],
      address: [
        { required: true, message: '请输入详细地址', trigger: 'blur' }
      ],
      corporation: [
        { required: true, message: '请输入法人代表姓名', trigger: 'blur' }
      ],
      telephone: [
        { required: true, message: '请输入联系电话', trigger: 'blur' }
      ]
    }

    const loadProvinces = async () => {
      try {
        const response = await metaAPI.getProvinces()
        provinces.value = response.data || []
      } catch (error) {
        console.error('加载省份失败:', error)
        ElMessage.error('加载省份失败')
      }
    }

    const handleProvinceChange = async (provId) => {
      form.cityId = null
      cities.value = []
      
      if (provId) {
        try {
          const response = await metaAPI.getCities(provId)
          cities.value = response.data || []
        } catch (error) {
          console.error('加载城市失败:', error)
          ElMessage.error('加载城市失败')
        }
      }
    }

    const handleSubmit = async () => {
      if (!formRef.value) return

      try {
        const valid = await formRef.value.validate()
        if (!valid) return

        loading.value = true

        // 构建提交数据，只包含有值的字段
        const submitData = {
          code: form.code,
          password: form.password,
          name: form.name,
          type: form.type,
          provId: form.provId,
          cityId: form.cityId,
          address: form.address,
          corporation: form.corporation,
          telephone: form.telephone
        }

        // 根据企业类型添加相应的资质字段
        if (form.type === 1) {
          if (form.epId) submitData.epId = form.epId
          if (form.aqId) submitData.aqId = form.aqId
          if (form.vetId) submitData.vetId = form.vetId
        } else if (form.type === 2) {
          if (form.businessId) submitData.businessId = form.businessId
          if (form.aqId) submitData.aqId = form.aqId
        } else if (form.type === 3) {
          if (form.cirId) submitData.cirId = form.cirId
          if (form.operId) submitData.operId = form.operId
        } else if (form.type === 4) {
          if (form.operId) submitData.operId = form.operId
        }

        await nodeManagementAPI.create(submitData)

        ElMessage.success('创建成功')
        router.push('/admin/dashboard')

      } catch (error) {
        console.error('创建失败:', error)
        ElMessage.error('创建失败')
      } finally {
        loading.value = false
      }
    }

    const goBack = () => {
      router.push('/admin/dashboard')
    }

    onMounted(() => {
      loadProvinces()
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
.form-container {
  padding: 20px;
  background: white;
  margin-bottom: 10px;
}

.el-form-item {
  margin-bottom: 20px;
}
</style>
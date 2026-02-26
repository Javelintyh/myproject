<template>
  <MobileContainer>
    <PageHeader 
      title="更新密码" 
      :show-back="true" 
      back-to="/circulation/profile" 
    />
    
    <!-- 顶部占位图 -->
    <PlaceholderImage height="200px" />
    
    <!-- 密码修改表单 -->
    <div class="form-container">
      <el-form 
        ref="formRef" 
        :model="form" 
        :rules="rules" 
        label-width="100px"
        class="password-form"
      >
        <el-form-item label="旧密码" prop="oldPassword">
          <el-input 
            v-model="form.oldPassword" 
            type="password"
            placeholder="请输入旧密码"
            size="large"
            show-password
          />
        </el-form-item>
        
        <el-form-item label="新密码" prop="newPassword">
          <el-input 
            v-model="form.newPassword" 
            type="password"
            placeholder="请输入新密码"
            size="large"
            show-password
          />
        </el-form-item>
        
        <el-form-item label="再次输入新密码" prop="confirmPassword">
          <el-input 
            v-model="form.confirmPassword" 
            type="password"
            placeholder="请再次输入新密码"
            size="large"
            show-password
          />
        </el-form-item>
        
        <el-form-item>
          <div class="button-group">
            <el-button 
              type="primary" 
              size="large" 
              class="update-btn"
              :loading="loading"
              @click="handleUpdatePassword"
            >
              更新密码
            </el-button>
            
            <el-button 
              type="danger" 
              size="large" 
              class="logout-btn"
              @click="handleLogout"
            >
              退出登录
            </el-button>
          </div>
        </el-form-item>
      </el-form>
    </div>
    
    <BottomNavigation />
  </MobileContainer>
</template>

<script>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import MobileContainer from '@/components/common/MobileContainer.vue'
import PageHeader from '@/components/common/PageHeader.vue'
import PlaceholderImage from '@/components/common/PlaceholderImage.vue'
import BottomNavigation from '@/components/common/BottomNavigation.vue'
// import { authAPI } from '@/api/circulation'

export default {
  name: 'ChangePassword',
  components: {
    MobileContainer,
    PageHeader,
    PlaceholderImage,
    BottomNavigation
  },
  setup() {
    const router = useRouter()
    const formRef = ref()
    const loading = ref(false)
    
    const form = reactive({
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    })
    
    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== form.newPassword) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }
    
    const rules = {
      oldPassword: [
        { required: true, message: '请输入旧密码', trigger: 'blur' }
      ],
      newPassword: [
        { required: true, message: '请输入新密码', trigger: 'blur' },
        { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
      ],
      confirmPassword: [
        { required: true, message: '请再次输入新密码', trigger: 'blur' },
        { validator: validateConfirmPassword, trigger: 'blur' }
      ]
    }
    
    const handleUpdatePassword = async () => {
      if (!formRef.value) return
      
      try {
        const valid = await formRef.value.validate()
        if (!valid) return
        
        loading.value = true
        
        // 调用修改密码API
        // await authAPI.changePassword({
        //   oldPassword: form.oldPassword,
        //   newPassword: form.newPassword
        // })
        
        ElMessage.success('密码修改成功')
        
        // 清空表单
        Object.assign(form, {
          oldPassword: '',
          newPassword: '',
          confirmPassword: ''
        })
        formRef.value.resetFields()
        
      } catch (error) {
        console.error('修改密码失败:', error)
        ElMessage.error(error.response?.data?.message || '修改密码失败')
      } finally {
        loading.value = false
      }
    }
    
    const handleLogout = async () => {
      try {
        await ElMessageBox.confirm('确定要退出登录吗？', '确认退出', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        // 调用登出API
        // await authAPI.logout()
        
        // 清除本地存储
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        
        ElMessage.success('已退出登录')
        
        // 跳转到登录页
        router.push('/circulation/login')
        
      } catch (error) {
        if (error !== 'cancel') {
          console.error('退出登录失败:', error)
          ElMessage.error('退出登录失败')
        }
      }
    }
    
    return {
      formRef,
      form,
      rules,
      loading,
      handleUpdatePassword,
      handleLogout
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

.password-form {
  width: 100%;
}

.password-form .el-form-item {
  margin-bottom: 20px;
}

.password-form .el-form-item__label {
  font-weight: 500;
  color: #333;
}

.button-group {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.update-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 8px;
  transition: all 0.3s;
}

.update-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.3);
}

.logout-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  background: #f44336;
  border: none;
  border-radius: 8px;
  transition: all 0.3s;
}

.logout-btn:hover {
  background: #d32f2f;
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(244, 67, 54, 0.3);
}

/* 响应式设计 */
@media (max-width: 480px) {
  .form-container {
    margin: 8px;
    padding: 12px 12px 80px 12px; /* 移动端也增加底部内边距 */
  }
  
  .password-form .el-form-item {
    margin-bottom: 16px;
  }
  
  .password-form .el-form-item__label {
    font-size: 14px;
  }
}
</style>

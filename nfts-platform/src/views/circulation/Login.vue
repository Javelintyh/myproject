<template>
  <div class="login-page">
    <div class="login-container">
      <!-- 顶部占位图 -->
      <div class="login-header">
        <PlaceholderImage height="200px" variant="gradient" />
      </div>
      
      <!-- 登录表单 -->
      <div class="login-form">
        <div class="form-title">
          <h2>肉类食品溯源系统</h2>
          <div class="title-divider">
            <span>流通节点端</span>
          </div>
        </div>
        
        <!-- 三端切换 -->
        <div class="switch-tabs">
          <div 
            class="tab-item active"
            @click="switchToCirculation"
          >
            流通节点
          </div>
          <div 
            class="tab-item"
            @click="switchToConsumer"
          >
            消费者
          </div>
          <div 
            class="tab-item"
            @click="switchToAdmin"
          >
            管理员
          </div>
        </div>
        
        <el-form 
          ref="loginFormRef" 
          :model="loginForm" 
          :rules="rules" 
          class="login-form-content"
          @submit.prevent="handleLogin"
        >
          <el-form-item prop="code">
            <el-input
              v-model="loginForm.code"
              placeholder="请输入企业编码"
              size="large"
              prefix-icon="User"
            />
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入登录密码"
              size="large"
              prefix-icon="Lock"
              show-password
            />
          </el-form-item>
          
          <el-form-item>
            <el-button 
              type="primary" 
              size="large" 
              class="login-btn"
              :loading="loading"
              @click.prevent="handleLogin"
            >
              登录
            </el-button>
          </el-form-item>
          <el-form-item>
            <div class="quick-fill">
              <el-button size="small" @click="fill('FARM001','farm123')">养殖一键填入</el-button>
              <el-button size="small" @click="fill('SLAU001','slau123')">屠宰一键填入</el-button>
              <el-button size="small" @click="fill('WHOL001','whol123')">批发一键填入</el-button>
              <el-button size="small" @click="fill('RETA001','reta123')">零售一键填入</el-button>
            </div>
          </el-form-item>
          
          
          <!-- 示例账号信息 -->
          <el-form-item>
            <div class="example-accounts">
              <el-divider>示例账号</el-divider>
              <div class="account-list">
                <div class="account-item">
                  <span class="account-type">养殖企业：</span>
                  <span class="account-info">FARM001 / farm123</span>
                </div>
                <div class="account-item">
                  <span class="account-type">屠宰企业：</span>
                  <span class="account-info">SLAU001 / slau123</span>
                </div>
                <div class="account-item">
                  <span class="account-type">批发商：</span>
                  <span class="account-info">WHOL001 / whol123</span>
                </div>
                <div class="account-item">
                  <span class="account-type">零售商：</span>
                  <span class="account-info">RETA001 / reta123</span>
                </div>
              </div>
            </div>
          </el-form-item>
          
        </el-form>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import PlaceholderImage from '@/components/common/PlaceholderImage.vue'
import { authAPI } from '@/api/circulation'

export default {
  name: 'CirculationLogin',
  components: {
    PlaceholderImage
  },
  setup() {
    const router = useRouter()
    const loginFormRef = ref()
    const loading = ref(false)
    
    const loginForm = reactive({
      code: '',
      password: ''
    })
    
    const rules = {
      code: [
        { required: true, message: '请输入企业编码', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入登录密码', trigger: 'blur' },
        { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
      ]
    }
    
    const handleLogin = async () => {
      if (!loginFormRef.value) return
      
      try {
        const valid = await loginFormRef.value.validate()
        if (!valid) return
        
        loading.value = true
        
        const response = await authAPI.login(loginForm)
        
        if (response.code === 0) {
          // 保存用户信息到sessionStorage
          sessionStorage.setItem('userInfo', JSON.stringify(response.data))
          
          ElMessage.success('登录成功')
          
          // 跳转到首页
          router.push('/circulation/home')
        } else {
          ElMessage.error(response.message || '登录失败')
        }
        
      } catch (error) {
        console.error('登录失败:', error)
        ElMessage.error(error.response?.data?.message || '登录失败，请检查用户名和密码')
      } finally {
        loading.value = false
      }
    }
    
    const fill = (code, password) => {
      loginForm.code = code
      loginForm.password = password
      ElMessage.success('已填入示例账号：' + code)
    }
    
    
    const switchToCirculation = () => {
      router.push('/circulation/login')
    }
    
    const switchToConsumer = () => {
      router.push('/consumer/home')
    }
    
    const switchToAdmin = () => {
      router.push('/admin/login')
    }
    
    return {
      loginFormRef,
      loginForm,
      rules,
      loading,
      handleLogin,
      fill,
      switchToCirculation,
      switchToConsumer,
      switchToAdmin
    }
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.login-container {
  width: 100%;
  max-width: 400px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.login-header {
  padding: 0;
}

.login-form {
  padding: 40px 30px;
}

.form-title {
  text-align: center;
  margin-bottom: 30px;
}

.form-title h2 {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin: 0 0 10px 0;
}

.title-divider {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.title-divider::before,
.title-divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: #ddd;
}

.title-divider span {
  padding: 0 20px;
  color: #666;
  font-size: 14px;
  background: white;
}

.login-form-content {
  width: 100%;
}

.login-form-content .el-form-item {
  margin-bottom: 20px;
}

.login-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 8px;
  transition: all 0.3s;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.3);
}



.switch-tabs {
  display: flex;
  background: #f5f5f5;
  border-radius: 8px;
  padding: 4px;
  margin-bottom: 20px;
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 8px 12px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  color: #666;
  transition: all 0.3s;
}

.tab-item:hover {
  background: #e9ecef;
  color: #333;
}

.tab-item.active {
  background: white;
  color: #667eea;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.example-accounts {
  margin-top: 20px;
}

.account-list {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
  margin-top: 15px;
}

.account-item {
  display: flex;
  flex-direction: column;
  padding: 8px 12px;
  background: #f8f9fa;
  border-radius: 6px;
  font-size: 12px;
}

.account-type {
  color: #666;
  font-weight: 500;
  margin-bottom: 2px;
}

.account-info {
  color: #409eff;
  font-family: monospace;
  font-weight: 600;
}

/* 响应式设计 */
@media (max-width: 480px) {
  .login-page {
    padding: 10px;
  }
  
  .login-form {
    padding: 30px 20px;
  }
  
  .form-title h2 {
    font-size: 20px;
  }
}
</style>

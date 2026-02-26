<template>
  <div class="admin-login">
    <div class="login-container">
      <div class="login-form">
        <div class="form-header">
          <h2>管理员登录</h2>
          <p>食品溯源平台节点管理</p>
        </div>
        
        <!-- 三端切换 -->
        <div class="switch-tabs">
          <div 
            class="tab-item"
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
            class="tab-item active"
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
          <el-form-item prop="username">
            <el-input
              v-model="loginForm.username"
              placeholder="登录编码"
              size="large"
              prefix-icon="User"
            />
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="登录密码"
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
            <el-button type="success" plain size="default" @click="fillExample">一键填入示例</el-button>
          </el-form-item>
          
          <!-- 示例账号信息 -->
          <el-form-item>
            <div class="example-accounts">
              <el-divider>示例账号</el-divider>
              <div class="account-info">
                <div class="account-item">
                  <span class="account-type">管理员：</span>
                  <span class="account-detail">admin / admin123</span>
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
import { adminAuthAPI } from '@/api/admin'

export default {
  name: 'AdminLogin',
  setup() {
    const router = useRouter()
    const loginFormRef = ref()
    const loading = ref(false)
    
    const loginForm = reactive({
      username: '',
      password: ''
    })
    
    const rules = {
      username: [
        { required: true, message: '请输入登录编码', trigger: 'blur' }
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
        
        console.log('发送登录请求:', loginForm)
        
        const response = await adminAuthAPI.login(loginForm)
        
        console.log('登录响应:', response)
        
        if (response.code === 0) {
          sessionStorage.setItem('adminInfo', JSON.stringify(response.data))
          
          ElMessage.success('登录成功')
          
          // 跳转到管理首页
          router.push('/admin/dashboard')
        } else {
          ElMessage.error(response.message || '登录失败')
        }
        
      } catch (error) {
        console.error('登录失败详情:', error)
        console.error('错误响应:', error.response)
        ElMessage.error(error.response?.data?.message || '登录失败，请检查用户名和密码')
      } finally {
        loading.value = false
      }
    }
    
    const fillExample = () => {
      loginForm.username = 'admin'
      loginForm.password = 'admin123'
      ElMessage.success('已填入示例管理员账号')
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
      fillExample,
      switchToCirculation,
      switchToConsumer,
      switchToAdmin
    }
  }
}
</script>

<style scoped>
.admin-login {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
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

.login-form {
  padding: 40px 30px;
}

.form-header {
  text-align: center;
  margin-bottom: 30px;
}

.form-header h2 {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin: 0 0 10px 0;
}

.form-header p {
  font-size: 14px;
  color: #666;
  margin: 0;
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

.example-accounts {
  margin-top: 20px;
}

.account-info {
  margin-top: 15px;
}

.account-item {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  background: #f8f9fa;
  border-radius: 8px;
  font-size: 14px;
}

.account-type {
  color: #666;
  font-weight: 500;
  margin-right: 10px;
}

.account-detail {
  color: #409eff;
  font-family: monospace;
  font-weight: 600;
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

/* 响应式设计 */
@media (max-width: 480px) {
  .admin-login {
    padding: 10px;
  }
  
  .login-form {
    padding: 30px 20px;
  }
  
  .form-header h2 {
    font-size: 20px;
  }
}
</style>

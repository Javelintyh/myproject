<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <h2>粤语学习与文化互动系统</h2>
      </template>
      <el-form :model="loginForm" :rules="rules" ref="loginFormRef">
        <el-form-item prop="username">
          <el-input v-model="loginForm.username" placeholder="用户名">
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input 
            v-model="loginForm.password" 
            type="password" 
            placeholder="密码"
            show-password
          >
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleLogin" :loading="loading" style="width: 100%">
            登录
          </el-button>
        </el-form-item>
        <el-form-item>
          <el-link type="primary" @click="$router.push('/register')">还没有账号？立即注册</el-link>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import axios from 'axios'

const router = useRouter()
const loginFormRef = ref(null)
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

// 页面加载时检查是否有临时存储的账号密码
onMounted(() => {
  const tempUsername = localStorage.getItem('temp_username')
  const tempPassword = localStorage.getItem('temp_password')
  
  if (tempUsername && tempPassword) {
    loginForm.username = tempUsername
    loginForm.password = tempPassword
    // 清除临时存储
    localStorage.removeItem('temp_username')
    localStorage.removeItem('temp_password')
  }
})

const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        // 清除之前的登录信息
        localStorage.removeItem('access_token')
        localStorage.removeItem('role')
        localStorage.removeItem('userInfo')
        
        const response = await axios.post('/api/login', loginForm)
        console.log('登录响应:', response.data)
        
        // 保存登录信息
        localStorage.setItem('access_token', response.data.access_token)
        localStorage.setItem('role', response.data.user.role)
        localStorage.setItem('username', response.data.user.username)
        localStorage.setItem('userInfo', JSON.stringify(response.data.user))
        
        ElMessage.success('登录成功')
        
        const role = response.data.user.role
        console.log('用户角色:', role)
        
        if (role === 'learner') {
          console.log('跳转到学习页面')
          await router.push('/learner/learn')
        } else if (role === 'organization') {
          console.log('跳转到社区页面')
          await router.push('/organization/community')
        } else if (role === 'admin') {
          console.log('跳转到管理页面')
          await router.push('/admin/community')
        }
      } catch (error) {
        console.error('登录失败:', error.response?.data)
        ElMessage.error(error.response?.data?.error || '登录失败')
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #f5f7fa;
}

.login-card {
  width: 400px;
}

.card-header {
  text-align: center;
}

.card-header h2 {
  margin: 0;
  color: #409EFF;
}
</style> 
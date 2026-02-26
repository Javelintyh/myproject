<template>
  <div class="learner-layout">
    <el-container>
      <el-aside width="200px">
        <div class="logo">
          <span>粤语学习系统</span>
        </div>
        <el-menu
          :router="true"
          :default-active="$route.path"
          class="el-menu-vertical"
        >
          <el-menu-item index="/learner/learn">
            <el-icon><Reading /></el-icon>
            <span>学习</span>
          </el-menu-item>
          <el-menu-item index="/learner/community">
            <el-icon><ChatDotRound /></el-icon>
            <span>社区</span>
          </el-menu-item>
          <el-menu-item index="/learner/profile">
            <el-icon><User /></el-icon>
            <span>个人中心</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      
      <el-container>
        <el-header>
          <div class="header-content">
            <div class="header-left">
              <el-breadcrumb>
                <el-breadcrumb-item>学习者</el-breadcrumb-item>
                <el-breadcrumb-item>{{ currentPage }}</el-breadcrumb-item>
              </el-breadcrumb>
            </div>
            <div class="header-right">
              <el-dropdown @command="handleCommand">
                <span class="el-dropdown-link">
                  {{ username }}
                  <el-icon class="el-icon--right"><arrow-down /></el-icon>
                </span>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                    <el-dropdown-item command="logout">退出登录</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>
        </el-header>
        
        <el-main>
          <router-view></router-view>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Reading, ChatDotRound, User, ArrowDown } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const username = ref(localStorage.getItem('username') || '用户')

const currentPage = computed(() => {
  const path = route.path
  if (path.includes('learn')) return '学习'
  if (path.includes('community')) return '社区'
  if (path.includes('profile')) return '个人中心'
  return ''
})

const handleCommand = (command) => {
  if (command === 'logout') {
    localStorage.removeItem('access_token')
    localStorage.removeItem('role')
    localStorage.removeItem('username')
    router.push('/login')
    ElMessage.success('退出成功')
  } else if (command === 'profile') {
    router.push('/learner/profile')
  }
}
</script>

<style scoped>
.learner-layout {
  height: 100vh;
}

.el-container {
  height: 100%;
}

.el-aside {
  background-color: #304156;
  color: #fff;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  background-color: #2b3649;
}

.logo span {
  font-size: 16px;
  font-weight: bold;
  color: #fff;
}

.el-menu {
  border-right: none;
}

.el-header {
  background-color: #fff;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.header-content {
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-right {
  display: flex;
  align-items: center;
}

.el-dropdown-link {
  cursor: pointer;
  display: flex;
  align-items: center;
  color: #606266;
}

.el-main {
  background-color: #f0f2f5;
  padding: 20px;
}
</style> 
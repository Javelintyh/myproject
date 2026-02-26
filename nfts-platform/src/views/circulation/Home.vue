<template>
  <MobileContainer>
    <PageHeader 
      title="肉类食品溯源系统" 
      subtitle="流通节点端"
    >
      <template #right>
        <el-button 
          type="danger" 
          size="small" 
          @click="handleLogout"
          class="logout-btn"
        >
          <el-icon><SwitchButton /></el-icon>
          退出登录
        </el-button>
      </template>
    </PageHeader>
    
    <!-- 顶部占位图 -->
    <PlaceholderImage height="200px" />
    
    <!-- 企业信息 -->
    <div class="enterprise-info" v-if="userProfile">
      <div class="company-name">{{ userProfile.name }}</div>
      <div class="node-type">当前溯源节点类型: {{ getNodeTypeText(userProfile.type) }}</div>
    </div>
    
    <!-- 功能菜单 -->
    <div class="function-menu" v-if="menuItems.length > 0">
      <div 
        class="menu-item" 
        v-for="item in menuItems" 
        :key="item.path"
        @click="goToPage(item.path)"
      >
        <div class="menu-icon">
          <el-icon><component :is="item.icon" /></el-icon>
        </div>
        <div class="menu-text">{{ item.name }}</div>
      </div>
    </div>
    
    <BottomNavigation />
  </MobileContainer>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, List, Check, Edit } from '@element-plus/icons-vue'
import MobileContainer from '@/components/common/MobileContainer.vue'
import PageHeader from '@/components/common/PageHeader.vue'
import PlaceholderImage from '@/components/common/PlaceholderImage.vue'
import BottomNavigation from '@/components/common/BottomNavigation.vue'
import { menuAPI, authAPI } from '@/api/circulation'

export default {
  name: 'CirculationHome',
  components: {
    MobileContainer,
    PageHeader,
    PlaceholderImage,
    BottomNavigation
  },
  setup() {
    const router = useRouter()
    const userProfile = ref(null)
    const menuItems = ref([])
    
    // 获取用户信息和菜单
    const loadUserInfo = async () => {
      try {
        const response = await menuAPI.getMenu()
        if (response.code === 0) {
          userProfile.value = response.data.profile
          menuItems.value = response.data.menus.map(item => ({
            ...item,
            icon: getMenuIcon(item.name)
          }))
        }
      } catch (error) {
        console.error('获取用户信息失败:', error)
        ElMessage.error('获取用户信息失败')
      }
    }
    
            // 根据菜单名称获取图标
            const getMenuIcon = (menuName) => {
              const iconMap = {
                '新建产品批号': Plus,
                '产品批号管理': List,
                '下游企业进场确认': Check,
                '更新密码': Edit
              }
              return iconMap[menuName] || List
            }

            // 根据菜单路径跳转
            const goToPage = (path) => {
              // 根据企业类型和菜单路径进行路由跳转
              // 养殖企业
              if (path === '/farm/batch/new') {
                router.push('/circulation/farm/batch/create')
              } else if (path === '/farm/batch/list') {
                router.push('/circulation/farm/batch')
              }
              // 屠宰企业
              else if (path === '/slau/batch/new') {
                router.push('/circulation/slau/batch/create')
              } else if (path === '/slau/batch/list') {
                router.push('/circulation/slau/batch')
              }
              // 批发商
              else if (path === '/whol/batch/new') {
                router.push('/circulation/whol/batch/create')
              } else if (path === '/whol/batch/list') {
                router.push('/circulation/whol/batch')
              }
              // 零售商
              else if (path === '/reta/batch/new') {
                router.push('/circulation/reta/batch/create')
              } else if (path === '/reta/batch/list') {
                router.push('/circulation/reta/batch')
              }
              // 下游企业进场确认
              else if (path === '/downstream/confirm') {
                // 根据企业类型跳转到不同的确认页面
                if (userProfile.value.type === 1) {
                  router.push('/circulation/upstream/slau')
                } else if (userProfile.value.type === 2) {
                  router.push('/circulation/upstream/whol')
                } else if (userProfile.value.type === 3) {
                  router.push('/circulation/upstream/reta')
                }
              }
              // 更新密码
              else if (path === '/password') {
                router.push('/circulation/change-password')
              }
            }
    
    // 获取节点类型文本
    const getNodeTypeText = (type) => {
      const typeMap = {
        1: '养殖企业',
        2: '屠宰企业',
        3: '批发商',
        4: '零售商'
      }
      return typeMap[type] || '未知类型'
    }
    
    
    const handleLogout = async () => {
      try {
        await ElMessageBox.confirm('确定要退出登录吗？', '确认退出', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        // 调用登出API
        await authAPI.logout()
        
        ElMessage.success('已退出登录')
        
        // 跳转到登录页面
        router.push('/circulation/login')
        
      } catch (error) {
        if (error !== 'cancel') {
          console.error('退出登录失败:', error)
          ElMessage.error('退出登录失败')
        }
      }
    }
    
    onMounted(() => {
      loadUserInfo()
    })
    
    return {
      userProfile,
      menuItems,
      getNodeTypeText,
      goToPage,
      handleLogout
    }
  }
}
</script>

<style scoped>
.enterprise-info {
  padding: 20px;
  text-align: center;
  background: white;
  margin: 16px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.company-name {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}

.node-type {
  font-size: 14px;
  color: #666;
}

.function-menu {
  padding: 0 16px 100px 16px;
}

.menu-item {
  background: white;
  margin-bottom: 12px;
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  cursor: pointer;
  transition: all 0.3s;
}

.menu-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.menu-icon {
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  color: white;
  font-size: 20px;
}

.menu-text {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  flex: 1;
}

/* 响应式设计 */
@media (max-width: 480px) {
  .enterprise-info {
    margin: 8px;
    padding: 16px;
  }
  
  .function-menu {
    padding: 0 8px 100px 8px;
  }
  
  .menu-item {
    padding: 16px;
  }
  
  .menu-icon {
    width: 40px;
    height: 40px;
    font-size: 18px;
  }
  
  .menu-text {
    font-size: 14px;
  }
}

.logout-btn {
  margin-left: auto;
}
</style>

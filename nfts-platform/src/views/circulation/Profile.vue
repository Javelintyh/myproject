<template>
  <MobileContainer>
    <PageHeader title="我的" />
    
    <!-- 顶部占位图 -->
    <PlaceholderImage height="200px" />
    
    <!-- 企业信息 -->
    <div class="enterprise-info">
      <div class="info-item">
        <span class="label">企业名称:</span>
        <span class="value">{{ enterpriseInfo.name }}</span>
      </div>
      
      <div class="info-item">
        <span class="label">企业类型:</span>
        <span class="value">{{ enterpriseInfo.type }}</span>
      </div>
      
      <div class="info-item">
        <span class="label">所属省市区域:</span>
        <span class="value">{{ enterpriseInfo.region }}</span>
      </div>
      
      <div class="info-item">
        <span class="label">企业所在地址:</span>
        <span class="value">{{ enterpriseInfo.address }}</span>
      </div>
      
      <div class="info-item">
        <span class="label">营业执照:</span>
        <span class="value">{{ enterpriseInfo.license }}</span>
      </div>
    </div>
    
    <BottomNavigation />
  </MobileContainer>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import MobileContainer from '@/components/common/MobileContainer.vue'
import PageHeader from '@/components/common/PageHeader.vue'
import PlaceholderImage from '@/components/common/PlaceholderImage.vue'
import BottomNavigation from '@/components/common/BottomNavigation.vue'
// import { enterpriseAPI } from '@/api/circulation'

export default {
  name: 'CirculationProfile',
  components: {
    MobileContainer,
    PageHeader,
    PlaceholderImage,
    BottomNavigation
  },
  setup() {
    const loading = ref(false)
    
    const enterpriseInfo = reactive({
      name: '',
      type: '',
      region: '',
      address: '',
      license: ''
    })
    
    const   loadEnterpriseInfo = async () => {
      try {
        loading.value = true
        
        // 调用获取企业信息API
        // const response = await enterpriseAPI.getProfile()
        // Object.assign(enterpriseInfo, response.data)
        
        // 使用模拟数据
        Object.assign(enterpriseInfo, {
          name: '牧原农牧有限公司',
          type: '养殖企业',
          region: '辽宁 沈阳',
          address: '沈阳市苏家屯区武安县营城子村',
          license: '254785656244852'
        })
        
      } catch (error) {
        console.error('加载企业信息失败:', error)
        ElMessage.error('加载数据失败')
      } finally {
        loading.value = false
      }
    }
    
    onMounted(() => {
      loadEnterpriseInfo()
    })
    
    return {
      enterpriseInfo
    }
  }
}
</script>

<style scoped>
.enterprise-info {
  background: white;
  margin: 16px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.info-item {
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  align-items: flex-start;
}

.info-item:last-child {
  border-bottom: none;
}

.label {
  font-weight: 600;
  color: #333;
  min-width: 100px;
  margin-right: 16px;
  flex-shrink: 0;
}

.value {
  color: #666;
  flex: 1;
  word-break: break-all;
}

/* 响应式设计 */
@media (max-width: 480px) {
  .enterprise-info {
    margin: 8px;
  }
  
  .info-item {
    padding: 12px;
    flex-direction: column;
  }
  
  .label {
    min-width: auto;
    margin-right: 0;
    margin-bottom: 4px;
    font-size: 14px;
  }
  
  .value {
    font-size: 14px;
  }
}
</style>

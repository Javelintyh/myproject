<template>
  <MobileContainer>
    <PageHeader 
      title="批发批号详情" 
      :show-back="true"
    />
    
    <div class="placeholder-content">
      <el-icon class="placeholder-icon"><View /></el-icon>
      <div class="placeholder-text">批发批号详情功能开发中...</div>
    </div>
  </MobileContainer>
</template>

<script>
// import { View } from '@element-plus/icons-vue'
import MobileContainer from '@/components/common/MobileContainer.vue'
import PageHeader from '@/components/common/PageHeader.vue'

export default {
  name: 'WholBatchDetail',
  components: {
    MobileContainer,
    PageHeader
  }
}
</script>

<style scoped>
.placeholder-content {
  text-align: center;
  padding: 60px 20px;
  background: white;
  margin: 16px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.placeholder-icon {
  font-size: 64px;
  color: #ccc;
  margin-bottom: 16px;
}

.placeholder-text {
  font-size: 16px;
  color: #666;
}
</style>

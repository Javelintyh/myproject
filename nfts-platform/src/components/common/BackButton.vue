<template>
  <div class="back-button" @click="handleBack">
    <el-icon class="back-icon">
      <ArrowLeft />
    </el-icon>
    <span class="back-text">{{ text }}</span>
  </div>
</template>

<script>
import { useRouter } from 'vue-router'

export default {
  name: 'BackButton',
  props: {
    text: {
      type: String,
      default: '返回'
    },
    to: {
      type: String,
      default: ''
    }
  },
  setup(props) {
    const router = useRouter()
    
    const handleBack = () => {
      if (props.to) {
        router.push(props.to)
      } else {
        router.go(-1)
      }
    }
    
    return {
      handleBack
    }
  }
}
</script>

<style scoped>
.back-button {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 6px 8px;
  border-radius: 6px;
  transition: all 0.3s;
  color: #666;
  font-size: 14px;
  user-select: none;
  white-space: nowrap;
  width: fit-content;
  max-width: 80px;
}

.back-button:hover {
  background-color: #f5f5f5;
  color: #333;
}

.back-icon {
  margin-right: 4px;
  font-size: 16px;
}

.back-text {
  font-weight: 500;
}

/* 移动端样式 */
@media (max-width: 768px) {
  .back-button {
    padding: 5px 8px;
    font-size: 13px;
    max-width: 70px;
  }
  
  .back-icon {
    font-size: 14px;
    margin-right: 3px;
  }
}
</style>





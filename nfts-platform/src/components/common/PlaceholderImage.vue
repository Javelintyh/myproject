<template>
  <div class="placeholder-image" :style="imageStyle">
    <div class="placeholder-content">
      <div class="mountain-icon"></div>
      <div class="sun-icon"></div>
    </div>
    <div v-if="showText" class="placeholder-text">{{ text }}</div>
  </div>
</template>

<script>
export default {
  name: 'PlaceholderImage',
  props: {
    height: {
      type: String,
      default: '200px'
    },
    text: {
      type: String,
      default: ''
    },
    showText: {
      type: Boolean,
      default: false
    },
    variant: {
      type: String,
      default: 'default', // default, blue, gradient
      validator: value => ['default', 'blue', 'gradient'].includes(value)
    }
  },
  computed: {
    imageStyle() {
      const styles = {
        height: this.height
      }
      
      switch (this.variant) {
        case 'blue':
          styles.background = 'linear-gradient(135deg, #e3f2fd 0%, #bbdefb 100%)'
          break
        case 'gradient':
          styles.background = 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
          break
        default:
          styles.background = 'linear-gradient(135deg, #f5f5f5 0%, #e0e0e0 100%)'
      }
      
      return styles
    }
  }
}
</script>

<style scoped>
.placeholder-image {
  width: 100%;
  border: 1px solid #e0e0e0;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  border-radius: 8px;
}

.placeholder-content {
  position: relative;
  width: 80px;
  height: 60px;
}

.mountain-icon {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #2196f3 0%, #1976d2 100%);
  clip-path: polygon(20% 0%, 80% 0%, 100% 40%, 60% 100%, 40% 100%, 0% 40%);
  position: relative;
}

.mountain-icon::before {
  content: '';
  position: absolute;
  top: -10px;
  left: 20%;
  width: 30%;
  height: 20px;
  background: linear-gradient(135deg, #1976d2 0%, #1565c0 100%);
  clip-path: polygon(20% 0%, 80% 0%, 100% 40%, 60% 100%, 40% 100%, 0% 40%);
}

.sun-icon {
  position: absolute;
  top: 10px;
  right: 10px;
  width: 20px;
  height: 20px;
  background: #90a4ae;
  border-radius: 50%;
  box-shadow: 0 0 0 2px rgba(255, 255, 255, 0.3);
}

.placeholder-text {
  position: absolute;
  bottom: 16px;
  left: 50%;
  transform: translateX(-50%);
  color: #666;
  font-size: 14px;
  font-weight: 500;
  background: rgba(255, 255, 255, 0.9);
  padding: 4px 12px;
  border-radius: 16px;
  backdrop-filter: blur(4px);
}

/* 动画效果 */
.placeholder-image:hover .mountain-icon {
  transform: scale(1.05);
  transition: transform 0.3s ease;
}

.placeholder-image:hover .sun-icon {
  background: #ffc107;
  transition: background 0.3s ease;
}
</style>

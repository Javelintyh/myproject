<template>
  <div class="page-header">
    <div class="header-content">
      <div class="header-left">
        <BackButton v-if="showBack" :to="backTo" class="back-btn" />
        <div v-else class="header-icon">
          <div class="icon-placeholder"></div>
        </div>
      </div>
      <div class="header-title">
        <h1>{{ title }}</h1>
        <p v-if="subtitle" class="subtitle">{{ subtitle }}</p>
      </div>
      <div class="header-right">
        <slot name="right"></slot>
      </div>
    </div>
  </div>
</template>

<script>
import BackButton from './BackButton.vue'

export default {
  name: 'PageHeader',
  components: {
    BackButton
  },
  props: {
    title: {
      type: String,
      required: true
    },
    subtitle: {
      type: String,
      default: ''
    },
    showBack: {
      type: Boolean,
      default: false
    },
    backTo: {
      type: String,
      default: ''
    }
  }
}
</script>

<style scoped>
.page-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 20px;
  position: relative;
  overflow: hidden;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  position: relative;
  z-index: 2;
}

.header-left {
  display: flex;
  align-items: center;
  min-width: 100px;
}

.header-icon {
  margin-right: 12px;
}

.back-btn {
  color: white !important;
  padding: 8px 12px;
  border-radius: 6px;
  background: rgba(255, 255, 255, 0.1);
  transition: all 0.3s;
}

.back-btn:hover {
  background: rgba(255, 255, 255, 0.2) !important;
  color: white !important;
}

.header-title {
  flex: 1;
  text-align: center;
}

.header-right {
  min-width: 100px;
  display: flex;
  justify-content: flex-end;
}

.icon-placeholder {
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.icon-placeholder::before {
  content: '';
  width: 20px;
  height: 16px;
  background: white;
  clip-path: polygon(20% 0%, 80% 0%, 100% 40%, 60% 100%, 40% 100%, 0% 40%);
}

.header-title h1 {
  font-size: 18px;
  font-weight: 600;
  margin: 0;
  line-height: 1.2;
}

.subtitle {
  font-size: 14px;
  opacity: 0.9;
  margin: 4px 0 0 0;
}

/* 装饰性背景 */
.page-header::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -20%;
  width: 200px;
  height: 200px;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.1) 0%, transparent 70%);
  border-radius: 50%;
}

.page-header::after {
  content: '';
  position: absolute;
  bottom: -30%;
  left: -10%;
  width: 150px;
  height: 150px;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.05) 0%, transparent 70%);
  border-radius: 50%;
}
</style>

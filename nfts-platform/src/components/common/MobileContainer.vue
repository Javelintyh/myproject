<template>
  <div class="mobile-container" :class="containerClass">
    <slot />
  </div>
</template>

<script>
export default {
  name: 'MobileContainer',
  props: {
    showBottomNav: {
      type: Boolean,
      default: true
    },
    padding: {
      type: String,
      default: '0'
    }
  },
  computed: {
    containerClass() {
      return {
        'with-bottom-nav': this.showBottomNav,
        'no-padding': this.padding === '0'
      }
    }
  }
}
</script>

<style scoped>
.mobile-container {
  max-width: 375px;
  margin: 0 auto;
  background: #fff;
  min-height: 100vh;
  position: relative;
  box-shadow: 0 0 20px rgba(0, 0, 0, 0.1);
}

.mobile-container.with-bottom-nav {
  padding-bottom: 80px;
}

.mobile-container.no-padding {
  padding: 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .mobile-container {
    max-width: 100%;
    box-shadow: none;
  }
}

/* 深色模式支持 */
@media (prefers-color-scheme: dark) {
  .mobile-container {
    background: #1a1a1a;
    color: #fff;
  }
}
</style>

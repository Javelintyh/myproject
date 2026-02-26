<template>
  <div class="bottom-nav">
    <router-link 
      v-for="item in navItems" 
      :key="item.name"
      :to="item.path" 
      class="nav-item"
      :class="{ active: $route.name === item.name }"
    >
      <div class="icon">
        <i :class="item.icon"></i>
      </div>
      <span class="label">{{ item.label }}</span>
    </router-link>
  </div>
</template>

<script>
export default {
  name: 'BottomNavigation',
  props: {
    items: {
      type: Array,
      default: () => []
    }
  },
  computed: {
    navItems() {
      return this.items.length > 0 ? this.items : this.defaultItems
    },
    defaultItems() {
      return [
        {
          name: 'circulation-home',
          path: '/circulation/home',
          label: '首页',
          icon: 'el-icon-house'
        },
        {
          name: 'circulation-profile',
          path: '/circulation/profile',
          label: '我的',
          icon: 'el-icon-user'
        },
        {
          name: 'circulation-change-password',
          path: '/circulation/change-password',
          label: '更新密码',
          icon: 'el-icon-key'
        }
      ]
    }
  }
}
</script>

<style scoped>
.bottom-nav {
  position: fixed;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 100%;
  max-width: 375px;
  background: #fff;
  border-top: 1px solid #e0e0e0;
  display: flex;
  justify-content: space-around;
  padding: 8px 0;
  z-index: 1000;
  box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.1);
}

.nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-decoration: none;
  color: #666;
  font-size: 12px;
  transition: all 0.3s;
  padding: 4px 8px;
  border-radius: 6px;
  min-width: 60px;
}

.nav-item:hover {
  color: #2196f3;
  background-color: #f5f5f5;
}

.nav-item.active {
  color: #2196f3;
  background-color: #e3f2fd;
}

.nav-item .icon {
  width: 24px;
  height: 24px;
  margin-bottom: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}

.nav-item .label {
  font-weight: 500;
  line-height: 1;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .bottom-nav {
    max-width: 100%;
  }
}
</style>

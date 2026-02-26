import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import LearnerLayout from '../views/learner/Layout.vue'
import OrganizationLayout from '../views/organization/Layout.vue'
import Profile from '../views/learner/Profile.vue'
import Community from '../views/learner/Community.vue'
import DialectStats from '../views/organization/DialectStats.vue'
import FeedbackStats from '../views/organization/FeedbackStats.vue'
import AdminLayout from '../views/admin/Layout.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      redirect: to => {
        const token = localStorage.getItem('access_token')
        if (!token) {
          return '/login'
        }
        const role = localStorage.getItem('role')
        switch (role) {
          case 'organization':
            return '/organization/community'
          case 'admin':
            return '/admin/community'
          case 'learner':
            return '/learner/learn'
          default:
            return '/login'  // 如果角色无效，重定向到登录页
        }
      }
    },
    {
      path: '/login',
      name: 'login',
      component: Login
    },
    {
      path: '/register',
      name: 'register',
      component: Register
    },
    {
      path: '/organization',
      component: OrganizationLayout,  // 使用组织者的布局
      meta: { requiresAuth: true, role: 'organization' },
      children: [
        {
          path: 'community',
          name: 'organization-community',
          component: Community
        },
        {
          path: 'profile',
          name: 'organization-profile',
          component: () => import('../views/organization/Profile.vue')
        },
        {
          path: 'dialect-stats',
          name: 'DialectStats',
          component: DialectStats,
          meta: { title: '方言使用统计' }
        },
        {
          path: 'feedback-stats',
          name: 'FeedbackStats',
          component: FeedbackStats,
          meta: { title: '学习反馈统计' }
        }
      ]
    },
    {
      path: '/admin',
      component: AdminLayout,  // 使用管理者的布局
      meta: { requiresAuth: true, role: 'admin' },
      children: [
        {
          path: 'community',
          name: 'admin-community',
          component: Community
        },
        {
          path: 'profile',
          name: 'admin-profile',
          component: () => import('../views/admin/Profile.vue')  // 使用管理者的个人中心组件
        },
        {
          path: 'users',
          name: 'admin-users',
          component: () => import('../views/admin/Users.vue'),
          meta: { title: '用户管理' }
        },
        {
          path: 'words',
          name: 'admin-words',
          component: () => import('../views/admin/Words.vue'),
          meta: { title: '词语管理' }
        }
      ]
    },
    {
      path: '/learner',
      component: LearnerLayout,
      children: [
        {
          path: 'learn',
          name: 'learner-learn',
          component: () => import('../views/learner/Learn.vue'),
          meta: { requiresAuth: true, role: 'learner' }
        },
        {
          path: 'profile',
          name: 'learner-profile',
          component: Profile,
          meta: { requiresAuth: true }
        },
        {
          path: 'community',
          name: 'learner-community',
          component: Community,
          meta: { requiresAuth: true }
        },
        {
          path: 'scenes',
          name: 'learner-scenes',
          component: () => import('../views/learner/Scenes.vue'),
          meta: { requiresAuth: true, role: 'learner' }
        }
      ]
    }
  ]
})

// 全局前置守卫
router.beforeEach((to, from, next) => {
  console.log('路由跳转:', { from: from.path, to: to.path })
  
  const token = localStorage.getItem('access_token')
  const role = localStorage.getItem('role')
  console.log('当前token:', token)
  console.log('当前角色:', role)
  
  // 如果访问登录或注册页面，直接放行
  if (to.path === '/login' || to.path === '/register') {
    if (token) {
      // 如果已登录，重定向到对应角色的首页
      switch (role) {
        case 'organization':
          return next('/organization/community')
        case 'admin':
          return next('/admin/community')
        case 'learner':
          return next('/learner/learn')
        default:
          localStorage.removeItem('access_token')
          localStorage.removeItem('role')
          return next('/login')
      }
    }
    return next()
  }
  
  // 需要认证但未登录
  if (to.meta.requiresAuth && !token) {
    console.log('需要认证，重定向到登录页')
    return next('/login')
  }
  
  // 角色权限检查
  if (to.meta.role && to.meta.role !== role) {
    console.log('角色权限不足，重定向到对应页面')
    switch (role) {
      case 'organization':
        return next('/organization/community')
      case 'admin':
        return next('/admin/community')
      case 'learner':
        return next('/learner/learn')
      default:
        localStorage.removeItem('access_token')
        localStorage.removeItem('role')
        return next('/login')
    }
  }
  
  // 其他情况放行
  console.log('允许访问')
  next()
})

export default router 
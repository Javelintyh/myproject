import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/circulation/login'
  },
  // 流通节点端路由
  {
    path: '/circulation',
    children: [
      {
        path: 'login',
        name: 'circulation-login',
        component: () => import('../views/circulation/Login.vue')
      },
      {
        path: 'home',
        name: 'circulation-home',
        component: () => import('../views/circulation/Home.vue')
      },
      // 养殖企业路由
      {
        path: 'farm/batch',
        name: 'circulation-farm-batch',
        component: () => import('../views/circulation/FarmBatch.vue')
      },
      {
        path: 'farm/batch/create',
        name: 'circulation-farm-batch-create',
        component: () => import('../views/circulation/FarmBatchCreate.vue')
      },
      {
        path: 'farm/batch/edit/:id',
        name: 'circulation-farm-batch-edit',
        component: () => import('../views/circulation/FarmBatchEdit.vue')
      },
      {
        path: 'farm/batch/detail/:id',
        name: 'circulation-farm-batch-detail',
        component: () => import('../views/circulation/FarmBatchDetail.vue')
      },
      // 屠宰企业路由
      {
        path: 'slau/batch',
        name: 'circulation-slau-batch',
        component: () => import('../views/circulation/SlauBatch.vue')
      },
      {
        path: 'slau/batch/create',
        name: 'circulation-slau-batch-create',
        component: () => import('../views/circulation/SlauBatchCreate.vue')
      },
      {
        path: 'slau/batch/edit/:id',
        name: 'circulation-slau-batch-edit',
        component: () => import('../views/circulation/SlauBatchEdit.vue')
      },
      {
        path: 'slau/batch/detail/:id',
        name: 'circulation-slau-batch-detail',
        component: () => import('../views/circulation/SlauBatchDetail.vue')
      },
      // 批发商路由
      {
        path: 'whol/batch',
        name: 'circulation-whol-batch',
        component: () => import('../views/circulation/WholBatch.vue')
      },
      {
        path: 'whol/batch/create',
        name: 'circulation-whol-batch-create',
        component: () => import('../views/circulation/WholBatchCreate.vue')
      },
      {
        path: 'whol/batch/edit/:id',
        name: 'circulation-whol-batch-edit',
        component: () => import('../views/circulation/WholBatchEdit.vue')
      },
      {
        path: 'whol/batch/detail/:id',
        name: 'circulation-whol-batch-detail',
        component: () => import('../views/circulation/WholBatchDetail.vue')
      },
      // 零售商路由
      {
        path: 'reta/batch',
        name: 'circulation-reta-batch',
        component: () => import('../views/circulation/RetaBatch.vue')
      },
      {
        path: 'reta/batch/create',
        name: 'circulation-reta-batch-create',
        component: () => import('../views/circulation/RetaBatchCreate.vue')
      },
      {
        path: 'reta/batch/edit/:id',
        name: 'circulation-reta-batch-edit',
        component: () => import('../views/circulation/RetaBatchEdit.vue')
      },
      {
        path: 'reta/batch/detail/:id',
        name: 'circulation-reta-batch-detail',
        component: () => import('../views/circulation/RetaBatchDetail.vue')
      },
      // 统一批号详情页（新）
      {
        path: 'batch-detail/:type/:id',
        name: 'circulation-batch-detail',
        component: () => import('../views/circulation/ProductBatchDetail.vue')
      },
      // 上游确认路由（统一使用EntryConfirmation组件）
      {
        path: 'upstream/slau',
        name: 'circulation-upstream-slau',
        component: () => import('../views/circulation/EntryConfirmation.vue')
      },
      {
        path: 'upstream/whol',
        name: 'circulation-upstream-whol',
        component: () => import('../views/circulation/EntryConfirmation.vue')
      },
      {
        path: 'upstream/reta',
        name: 'circulation-upstream-reta',
        component: () => import('../views/circulation/EntryConfirmation.vue')
      },
      {
        path: 'profile',
        name: 'circulation-profile',
        component: () => import('../views/circulation/Profile.vue')
      },
      {
        path: 'change-password',
        name: 'circulation-change-password',
        component: () => import('../views/circulation/ChangePassword.vue')
      }
    ]
  },
  // 消费者端路由
  {
    path: '/consumer',
    children: [
      {
        path: 'home',
        name: 'consumer-home',
        component: () => import('../views/consumer/Home.vue')
      },
      {
        path: 'traceability/:code',
        name: 'consumer-traceability',
        component: () => import('../views/consumer/TraceabilityDetail.vue')
      }
    ]
  },
  // 系统管理端路由
  {
    path: '/admin',
    children: [
      {
        path: 'login',
        name: 'admin-login',
        component: () => import('../views/admin/Login.vue')
      },
      {
        path: 'dashboard',
        name: 'admin-dashboard',
        component: () => import('../views/admin/Dashboard.vue')
      },
      {
        path: 'enterprise/create',
        name: 'admin-enterprise-create',
        component: () => import('../views/admin/EnterpriseCreate.vue')
      },
      {
        path: 'enterprise/edit/:id',
        name: 'admin-enterprise-edit',
        component: () => import('../views/admin/EnterpriseEdit.vue')
      },
    ]
  }
]

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes
})

export default router

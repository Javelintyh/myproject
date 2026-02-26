import api from './index'

// 管理端认证API
export const adminAuthAPI = {
  // 管理员登录
  login(credentials) {
    return api.post('/admin/auth/login', credentials)
  },
  
  // 管理员登出
  logout() {
    return api.post('/admin/auth/logout')
  }
}

// 节点企业管理API
export const nodeManagementAPI = {
  // 获取节点企业列表
  getList(params) {
    return api.get('/admin/node/list', { params })
  },
  
  // 创建节点企业
  create(data) {
    return api.post('/admin/node/create', data)
  },
  
  // 更新节点企业
  update(data) {
    return api.post('/admin/node/update', data)
  },
  
  // 查询企业详情
  getDetail(nodeId) {
    return api.get(`/admin/node/detail/${nodeId}`)
  },
  
  // 删除节点企业
  delete(nodeId) {
    return api.post(`/admin/node/delete/${nodeId}`)
  }
}

// 统计数据API
export const statisticsAPI = {
  // 获取统计概览
  getOverview(months = 12) {
    return api.get('/stats/overview', { params: { months } })
  }
}


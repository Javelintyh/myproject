import api from './index'

// 认证相关API
export const authAPI = {
  // 登录
  login(credentials) {
    return api.post('/auth/login', credentials)
  },
  
  // 登出
  logout() {
    return api.post('/auth/logout')
  },
  
  // 修改密码
  updatePassword(data) {
    return api.post('/auth/password', data)
  }
}

// 菜单API
export const menuAPI = {
  // 获取主菜单
  getMenu() {
    return api.get('/menu/main')
  }
}

// 元数据API
export const metaAPI = {
  // 获取省份列表
  getProvinces() {
    return api.get('/meta/provinces')
  },
  
  // 获取城市列表
  getCities(provId) {
    return api.get('/meta/cities', { params: { provId } })
  },
  
  // 获取企业列表（按区域与类型）
  getNodes(params) {
    return api.get('/meta/nodes', { params })
  },
  
  // 获取养殖批号列表
  getFarmBatches(farmId) {
    return api.get('/meta/farm-batches', { params: { farmId } })
  },
  
  // 获取屠宰批号列表
  getSlauBatches(slauId) {
    return api.get('/meta/slau-batches', { params: { slauId } })
  },
  
  // 获取批发批号列表
  getWholBatches(wholId) {
    return api.get('/meta/whol-batches', { params: { wholId } })
  }
}

// 养殖批号API
export const farmBatchAPI = {
  // 预获取下一个批号
  nextId() {
    return api.get('/farm/batch/next-id')
  },
  // 检查批号是否存在
  exists(batchId) {
    return api.get('/farm/batch/exists', { params: { batchId } })
  },
  
  // 创建养殖批号
  create(data) {
    return api.post('/farm/batch/create', data)
  },
  
  // 获取批号列表
  getList(params) {
    return api.get('/farm/batch/list', { params })
  },
  
  // 更新批号
  update(data) {
    console.log('📤 [FarmBatchAPI] 更新批号请求:', JSON.stringify(data, null, 2))
    return api.post('/farm/batch/update', data)
  },
  
  // 删除批号
  delete(fbId) {
    console.log('📤 [FarmBatchAPI] 删除批号请求，ID:', fbId)
    return api.post(`/farm/batch/delete/${fbId}`)
  },
  
  // 下架批号
  offline(fbId) {
    console.log('📤 [FarmBatchAPI] 下架批号请求，ID:', fbId)
    return api.post(`/farm/batch/offline/${fbId}`)
  },
  
  // 获取批号详情
  getDetail(fbId) {
    console.log('📤 [FarmBatchAPI] 获取批号详情请求，ID:', fbId)
    return api.get(`/farm/batch/detail/${fbId}`)
  }
}

// 屠宰批号API
export const slauBatchAPI = {
  // 检查批号是否存在
  exists(batchId) {
    return api.get('/slau/batch/exists', { params: { batchId } })
  },
  
  // 预获取下一个批号
  nextId() {
    return api.get('/slau/batch/next-id')
  },
  
  // 创建屠宰批号
  create(data) {
    return api.post('/slau/batch/create', data)
  },
  
  // 获取批号列表
  getList(params) {
    return api.get('/slau/batch/list', { params })
  },
  
  // 更新批号
  update(data) {
    return api.post('/slau/batch/update', data)
  },
  
  // 提交审核
  submit(sbId) {
    return api.post(`/slau/batch/submit/${sbId}`)
  },
  
  // 删除批号
  delete(sbId) {
    return api.post(`/slau/batch/delete/${sbId}`)
  },
  
  // 下架批号
  offline(sbId) {
    return api.post(`/slau/batch/offline/${sbId}`)
  },
  
  // 获取批号详情
  getDetail(sbId) {
    return api.get(`/slau/batch/detail/${sbId}`)
  }
}

// 批发批号API
export const wholBatchAPI = {
  // 检查批号是否存在
  exists(batchId) {
    return api.get('/whol/batch/exists', { params: { batchId } })
  },
  // 预获取下一个批号
  nextId() {
    return api.get('/whol/batch/next-id')
  },
  // 创建批发批号
  create(data) {
    return api.post('/whol/batch/create', data)
  },
  
  // 获取批号列表
  getList(params) {
    return api.get('/whol/batch/list', { params })
  },
  
  // 更新批号
  update(data) {
    return api.post('/whol/batch/update', data)
  },
  
  // 提交审核
  submit(wbId) {
    return api.post(`/whol/batch/submit/${wbId}`)
  },
  
  // 删除批号
  delete(wbId) {
    return api.post(`/whol/batch/delete/${wbId}`)
  },
  
  // 下架批号
  offline(wbId) {
    return api.post(`/whol/batch/offline/${wbId}`)
  },
  
  // 获取批号详情
  getDetail(wbId) {
    return api.get(`/whol/batch/detail/${wbId}`)
  }
}

// 零售批号API
export const retaBatchAPI = {
  // 检查批号是否存在
  exists(batchId) {
    return api.get('/reta/batch/exists', { params: { batchId } })
  },
  // 预获取下一个批号
  nextId() {
    return api.get('/reta/batch/next-id')
  },
  // 创建零售批号
  create(data) {
    return api.post('/reta/batch/create', data)
  },
  
  // 获取批号列表
  getList(params) {
    return api.get('/reta/batch/list', { params })
  },
  
  // 更新批号
  update(data) {
    return api.post('/reta/batch/update', data)
  },
  
  // 提交审核
  submit(rbId) {
    return api.post(`/reta/batch/submit/${rbId}`)
  },
  
  // 删除批号
  delete(rbId) {
    return api.post(`/reta/batch/delete/${rbId}`)
  },
  
  // 下架批号
  offline(rbId) {
    return api.post(`/reta/batch/offline/${rbId}`)
  },
  
  // 获取批号详情
  getDetail(rbId) {
    return api.get(`/reta/batch/detail/${rbId}`)
  }
}

// 上游确认API
export const upstreamConfirmAPI = {
  // 养殖查看屠宰待确认列表
  getSlauList(params) {
    return api.get('/upstream/slau/list', { params })
  },
  
  // 养殖确认屠宰批号
  confirmSlau(sbId) {
    return api.post(`/upstream/slau/confirm/${sbId}`)
  },
  
  // 养殖取消确认屠宰批号
  cancelSlau(sbId) {
    return api.post(`/upstream/slau/cancel/${sbId}`)
  },
  
  // 屠宰查看批发待确认列表
  getWholList(params) {
    return api.get('/upstream/whol/list', { params })
  },
  
  // 屠宰确认批发批号
  confirmWhol(wbId) {
    return api.post(`/upstream/whol/confirm/${wbId}`)
  },
  
  // 屠宰取消确认批发批号
  cancelWhol(wbId) {
    return api.post(`/upstream/whol/cancel/${wbId}`)
  },
  
  // 批发查看零售待确认列表
  getRetaList(params) {
    return api.get('/upstream/reta/list', { params })
  },
  
  // 批发确认零售批号
  confirmReta(rbId) {
    return api.post(`/upstream/reta/confirm/${rbId}`)
  },
  
  // 批发取消确认零售批号
  cancelReta(rbId) {
    return api.post(`/upstream/reta/cancel/${rbId}`)
  }
}

// 统一批号查询API
export const unifiedBatchAPI = {
  // 获取当前企业的批号列表（统一接口）
  getList(params) {
    return api.get('/batch/unified/list', { params })
  },
  
  // 获取我的所有批号
  getMyBatches() {
    return api.get('/batch/unified/my-batches')
  },
  
  // 按类型查询
  getByType(batchType) {
    return api.get(`/batch/unified/by-type/${batchType}`)
  }
}


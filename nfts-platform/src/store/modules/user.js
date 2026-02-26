// 用户状态管理
const state = {
  // 用户信息
  userInfo: null,
  // 登录状态
  isLoggedIn: false,
  // 用户类型 (circulation, consumer, admin)
  userType: null,
  // 权限列表
  permissions: []
}

const getters = {
  // 获取用户信息
  getUserInfo: state => state.userInfo,
  // 是否已登录
  isLoggedIn: state => state.isLoggedIn,
  // 获取用户类型
  getUserType: state => state.userType,
  // 获取权限列表
  getPermissions: state => state.permissions,
  // 是否有某个权限
  hasPermission: state => permission => {
    return state.permissions.includes(permission)
  }
}

const mutations = {
  // 设置用户信息
  SET_USER_INFO(state, userInfo) {
    state.userInfo = userInfo
    state.isLoggedIn = !!userInfo
  },
  
  // 设置用户类型
  SET_USER_TYPE(state, userType) {
    state.userType = userType
  },
  
  // 设置权限列表
  SET_PERMISSIONS(state, permissions) {
    state.permissions = permissions
  },
  
  // 清除用户信息
  CLEAR_USER_INFO(state) {
    state.userInfo = null
    state.isLoggedIn = false
    state.userType = null
    state.permissions = []
  }
}

const actions = {
  // 登录
  async login({ commit }, { userInfo, userType, permissions }) {
    commit('SET_USER_INFO', userInfo)
    commit('SET_USER_TYPE', userType)
    commit('SET_PERMISSIONS', permissions || [])
    
    // 保存到localStorage
    localStorage.setItem('userInfo', JSON.stringify(userInfo))
    localStorage.setItem('userType', userType)
    localStorage.setItem('permissions', JSON.stringify(permissions || []))
  },
  
  // 登出
  async logout({ commit }) {
    commit('CLEAR_USER_INFO')
    
    // 清除localStorage
    localStorage.removeItem('userInfo')
    localStorage.removeItem('userType')
    localStorage.removeItem('permissions')
    localStorage.removeItem('token')
    localStorage.removeItem('adminToken')
  },
  
  // 更新用户信息
  updateUserInfo({ commit }, userInfo) {
    commit('SET_USER_INFO', userInfo)
    localStorage.setItem('userInfo', JSON.stringify(userInfo))
  },
  
  // 初始化用户状态
  initUserState({ commit }) {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || 'null')
    const userType = localStorage.getItem('userType')
    const permissions = JSON.parse(localStorage.getItem('permissions') || '[]')
    
    if (userInfo && userType) {
      commit('SET_USER_INFO', userInfo)
      commit('SET_USER_TYPE', userType)
      commit('SET_PERMISSIONS', permissions)
    }
  }
}

export default {
  namespaced: true,
  state,
  getters,
  mutations,
  actions
}

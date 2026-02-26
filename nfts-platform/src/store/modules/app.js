// 应用状态管理
const state = {
  // 侧边栏折叠状态
  sidebarCollapsed: false,
  // 主题模式 (light, dark)
  theme: 'light',
  // 语言设置
  locale: 'zh-CN',
  // 加载状态
  loading: false,
  // 页面标题
  pageTitle: '',
  // 面包屑导航
  breadcrumbs: [],
  // 设备类型 (desktop, tablet, mobile)
  deviceType: 'desktop',
  // 屏幕尺寸
  screenSize: {
    width: window.innerWidth,
    height: window.innerHeight
  }
}

const getters = {
  // 获取侧边栏状态
  getSidebarCollapsed: state => state.sidebarCollapsed,
  // 获取主题
  getTheme: state => state.theme,
  // 获取语言
  getLocale: state => state.locale,
  // 获取加载状态
  getLoading: state => state.loading,
  // 获取页面标题
  getPageTitle: state => state.pageTitle,
  // 获取面包屑
  getBreadcrumbs: state => state.breadcrumbs,
  // 获取设备类型
  getDeviceType: state => state.deviceType,
  // 获取屏幕尺寸
  getScreenSize: state => state.screenSize,
  // 是否为移动设备
  isMobile: state => state.deviceType === 'mobile',
  // 是否为平板设备
  isTablet: state => state.deviceType === 'tablet',
  // 是否为桌面设备
  isDesktop: state => state.deviceType === 'desktop'
}

const mutations = {
  // 切换侧边栏状态
  TOGGLE_SIDEBAR(state) {
    state.sidebarCollapsed = !state.sidebarCollapsed
  },
  
  // 设置侧边栏状态
  SET_SIDEBAR_COLLAPSED(state, collapsed) {
    state.sidebarCollapsed = collapsed
  },
  
  // 设置主题
  SET_THEME(state, theme) {
    state.theme = theme
    localStorage.setItem('theme', theme)
  },
  
  // 设置语言
  SET_LOCALE(state, locale) {
    state.locale = locale
    localStorage.setItem('locale', locale)
  },
  
  // 设置加载状态
  SET_LOADING(state, loading) {
    state.loading = loading
  },
  
  // 设置页面标题
  SET_PAGE_TITLE(state, title) {
    state.pageTitle = title
    document.title = title
  },
  
  // 设置面包屑
  SET_BREADCRUMBS(state, breadcrumbs) {
    state.breadcrumbs = breadcrumbs
  },
  
  // 设置设备类型
  SET_DEVICE_TYPE(state, deviceType) {
    state.deviceType = deviceType
  },
  
  // 设置屏幕尺寸
  SET_SCREEN_SIZE(state, size) {
    state.screenSize = size
  }
}

const actions = {
  // 切换侧边栏
  toggleSidebar({ commit }) {
    commit('TOGGLE_SIDEBAR')
  },
  
  // 设置侧边栏状态
  setSidebarCollapsed({ commit }, collapsed) {
    commit('SET_SIDEBAR_COLLAPSED', collapsed)
  },
  
  // 设置主题
  setTheme({ commit }, theme) {
    commit('SET_THEME', theme)
  },
  
  // 设置语言
  setLocale({ commit }, locale) {
    commit('SET_LOCALE', locale)
  },
  
  // 设置加载状态
  setLoading({ commit }, loading) {
    commit('SET_LOADING', loading)
  },
  
  // 设置页面标题
  setPageTitle({ commit }, title) {
    commit('SET_PAGE_TITLE', title)
  },
  
  // 设置面包屑
  setBreadcrumbs({ commit }, breadcrumbs) {
    commit('SET_BREADCRUMBS', breadcrumbs)
  },
  
  // 更新屏幕尺寸
  updateScreenSize({ commit }) {
    const width = window.innerWidth
    const height = window.innerHeight
    
    commit('SET_SCREEN_SIZE', { width, height })
    
    // 根据屏幕宽度判断设备类型
    let deviceType = 'desktop'
    if (width < 768) {
      deviceType = 'mobile'
    } else if (width < 1024) {
      deviceType = 'tablet'
    }
    
    commit('SET_DEVICE_TYPE', deviceType)
  },
  
  // 初始化应用状态
  initAppState({ commit }) {
    // 从localStorage恢复设置
    const theme = localStorage.getItem('theme') || 'light'
    const locale = localStorage.getItem('locale') || 'zh-CN'
    
    commit('SET_THEME', theme)
    commit('SET_LOCALE', locale)
    
    // 初始化屏幕尺寸
    commit('updateScreenSize')
  }
}

export default {
  namespaced: true,
  state,
  getters,
  mutations,
  actions
}

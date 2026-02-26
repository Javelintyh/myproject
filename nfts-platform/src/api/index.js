import axios from 'axios'

// 开发模式：设置为true可以在未登录时查看页面，不会被401跳转
const DEV_MODE = true

// 创建axios实例
const api = axios.create({
  baseURL: process.env.VUE_APP_API_BASE_URL || 'http://localhost:8080/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    // 后端使用Session认证，不需要添加Authorization头
    // 但需要确保请求包含Cookie
    config.withCredentials = true
    
    // 防止缓存，确保获取最新数据
    if (config.method === 'get') {
      config.params = {
        ...config.params,
        _t: Date.now()
      }
    }
    
    // 添加防缓存头部
    config.headers['Cache-Control'] = 'no-cache, no-store, must-revalidate'
    config.headers['Pragma'] = 'no-cache'
    config.headers['Expires'] = '0'
    
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    // 处理错误
    if (error.response) {
      const { status, data } = error.response
      
      // 获取当前路径
      const currentPath = window.location.pathname
      const isLoginPage = currentPath.includes('/login')
      
      switch (status) {
        case 401:
          // 开发模式：不自动跳转，方便查看页面
          if (DEV_MODE) {
            console.warn('401未授权 (开发模式：已禁用自动跳转)')
            break
          }
          
          // 如果不是登录页面才跳转到登录页
          if (!isLoginPage) {
            // 根据当前路径判断跳转到哪个登录页
            if (currentPath.includes('/admin')) {
              window.location.href = '/admin/login'
            } else {
              window.location.href = '/circulation/login'
            }
          }
          // 如果是登录页面，不做跳转，让组件自己处理错误
          break
        case 403:
          console.error('权限不足')
          break
        case 404:
          console.error('请求的资源不存在')
          break
        case 500:
          console.error('服务器内部错误')
          break
        default:
          console.error('请求失败:', data?.message || '未知错误')
      }
    } else {
      console.error('网络错误:', error.message)
    }
    return Promise.reject(error)
  }
)

export default api

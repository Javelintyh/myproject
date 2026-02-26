// 应用配置

export default {
  // 应用信息
  app: {
    title: '肉类食品溯源平台',
    version: '1.0.0',
    description: '基于区块链技术的肉类食品溯源系统'
  },
  
  // API配置
  api: {
    baseURL: process.env.VUE_APP_API_BASE_URL || 'http://localhost:8080/api',
    timeout: 10000,
    retry: 3
  },
  
  // 分页配置
  pagination: {
    pageSize: 10,
    pageSizes: [10, 20, 50, 100]
  },
  
  // 文件上传配置
  upload: {
    maxSize: 10 * 1024 * 1024, // 10MB
    allowedTypes: ['image/jpeg', 'image/png', 'image/gif', 'application/pdf'],
    maxCount: 5
  },
  
  // 企业类型配置
  enterpriseTypes: [
    { value: 'breeding', label: '养殖企业', color: '#67c23a' },
    { value: 'slaughtering', label: '屠宰企业', color: '#e6a23c' },
    { value: 'wholesale', label: '批发商', color: '#409eff' },
    { value: 'retail', label: '零售商', color: '#f56c6c' }
  ],
  
  // 省份配置
  provinces: [
    { value: 'liaoning', label: '辽宁' },
    { value: 'shandong', label: '山东' },
    { value: 'zhejiang', label: '浙江' },
    { value: 'hunan', label: '湖南' },
    { value: 'hubei', label: '湖北' },
    { value: 'henan', label: '河南' },
    { value: 'beijing', label: '北京' },
    { value: 'tianjin', label: '天津' },
    { value: 'hebei', label: '河北' },
    { value: 'shanxi', label: '山西' },
    { value: 'neimenggu', label: '内蒙古' },
    { value: 'jilin', label: '吉林' },
    { value: 'heilongjiang', label: '黑龙江' },
    { value: 'shanghai', label: '上海' },
    { value: 'jiangsu', label: '江苏' },
    { value: 'anhui', label: '安徽' },
    { value: 'fujian', label: '福建' },
    { value: 'jiangxi', label: '江西' },
    { value: 'guangdong', label: '广东' },
    { value: 'guangxi', label: '广西' },
    { value: 'hainan', label: '海南' },
    { value: 'chongqing', label: '重庆' },
    { value: 'sichuan', label: '四川' },
    { value: 'guizhou', label: '贵州' },
    { value: 'yunnan', label: '云南' },
    { value: 'xizang', label: '西藏' },
    { value: 'shaanxi', label: '陕西' },
    { value: 'gansu', label: '甘肃' },
    { value: 'qinghai', label: '青海' },
    { value: 'ningxia', label: '宁夏' },
    { value: 'xinjiang', label: '新疆' }
  ],
  
  // 城市配置
  cities: {
    liaoning: [
      { value: 'shenyang', label: '沈阳' },
      { value: 'dalian', label: '大连' },
      { value: 'anshan', label: '鞍山' },
      { value: 'fushun', label: '抚顺' }
    ],
    shandong: [
      { value: 'jinan', label: '济南' },
      { value: 'qingdao', label: '青岛' },
      { value: 'yantai', label: '烟台' },
      { value: 'weifang', label: '潍坊' }
    ],
    zhejiang: [
      { value: 'hangzhou', label: '杭州' },
      { value: 'ningbo', label: '宁波' },
      { value: 'wenzhou', label: '温州' },
      { value: 'jiaxing', label: '嘉兴' }
    ],
    hunan: [
      { value: 'changsha', label: '长沙' },
      { value: 'zhuzhou', label: '株洲' },
      { value: 'xiangtan', label: '湘潭' },
      { value: 'hengyang', label: '衡阳' }
    ],
    hubei: [
      { value: 'wuhan', label: '武汉' },
      { value: 'huangshi', label: '黄石' },
      { value: 'shiyan', label: '十堰' },
      { value: 'yichang', label: '宜昌' }
    ],
    henan: [
      { value: 'zhengzhou', label: '郑州' },
      { value: 'kaifeng', label: '开封' },
      { value: 'luoyang', label: '洛阳' },
      { value: 'pingdingshan', label: '平顶山' }
    ]
  },
  
  // 产品品种配置
  productVarieties: [
    { value: 'pig', label: '生猪' },
    { value: 'pig_carcass', label: '猪胴体' },
    { value: 'pig_sides', label: '猪白条' },
    { value: 'pork', label: '猪肉' },
    { value: 'beef', label: '牛肉' },
    { value: 'mutton', label: '羊肉' },
    { value: 'chicken', label: '鸡肉' },
    { value: 'duck', label: '鸭肉' }
  ],
  
  // 状态配置
  status: {
    productBatch: [
      { value: 'new', label: '新建', color: '#909399' },
      { value: 'pending', label: '待确认', color: '#e6a23c' },
      { value: 'confirmed', label: '已确认', color: '#67c23a' },
      { value: 'unpublished', label: '已下架', color: '#f56c6c' }
    ],
    entryConfirmation: [
      { value: 'pending', label: '待确认', color: '#e6a23c' },
      { value: 'confirmed', label: '已确认', color: '#67c23a' },
      { value: 'rejected', label: '已拒绝', color: '#f56c6c' }
    ]
  },
  
  // 图表配置
  chart: {
    colors: [
      '#667eea', '#764ba2', '#f093fb', '#f5576c',
      '#4facfe', '#00f2fe', '#43e97b', '#38f9d7',
      '#ffecd2', '#fcb69f', '#a8edea', '#fed6e3'
    ],
    defaultOptions: {
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      tooltip: {
        trigger: 'axis'
      },
      legend: {
        type: 'scroll',
        orient: 'horizontal',
        bottom: 0
      }
    }
  },
  
  // 路由配置
  routes: {
    circulation: {
      login: '/circulation/login',
      home: '/circulation/home',
      productBatch: '/circulation/product-batch',
      profile: '/circulation/profile'
    },
    consumer: {
      home: '/consumer/home',
      traceability: '/consumer/traceability'
    },
    admin: {
      login: '/admin/login',
      dashboard: '/admin/dashboard',
      enterprise: '/admin/enterprise'
    }
  }
}

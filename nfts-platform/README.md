# 肉类食品溯源平台

基于Vue 3 + Element Plus的肉类食品溯源系统，支持流通节点端、消费者端和管理端三个模块。

## 🚀 项目特性

- **多端支持**: 流通节点端、消费者端、系统管理端
- **现代化技术栈**: Vue 3 + Element Plus + ECharts + Axios
- **响应式设计**: 支持桌面端和移动端
- **数据可视化**: 集成ECharts图表组件
- **状态管理**: 使用Vuex进行状态管理
- **路由管理**: Vue Router 4路由系统
- **API管理**: 统一的API接口管理

## 📁 项目结构

```
src/
├── api/                    # API接口
│   ├── index.js           # API基础配置
│   ├── circulation.js     # 流通节点端API
│   ├── consumer.js        # 消费者端API
│   └── admin.js          # 管理端API
├── assets/                # 静态资源
│   └── styles/
│       └── global.css    # 全局样式
├── components/            # 公共组件
│   └── common/
│       ├── PageHeader.vue        # 页面头部组件
│       ├── BottomNavigation.vue  # 底部导航组件
│       ├── PlaceholderImage.vue  # 占位图组件
│       ├── MobileContainer.vue   # 移动端容器组件
│       └── EChartsComponent.vue  # 图表组件
├── config/                # 配置文件
│   └── index.js          # 应用配置
├── router/                # 路由配置
│   └── index.js          # 路由定义
├── store/                 # 状态管理
│   ├── index.js          # Store入口
│   └── modules/
│       ├── user.js       # 用户状态
│       └── app.js        # 应用状态
├── utils/                 # 工具函数
│   └── index.js          # 通用工具函数
├── views/                 # 页面组件
│   ├── circulation/      # 流通节点端页面
│   │   ├── Login.vue                    # 登录页
│   │   ├── Home.vue                     # 首页
│   │   ├── ProductBatch.vue             # 产品批号管理
│   │   ├── ProductBatchCreate.vue       # 新建产品批号
│   │   ├── ProductBatchEdit.vue         # 编辑产品批号
│   │   ├── ProductBatchDetail.vue       # 产品批号详情
│   │   ├── EntryConfirmation.vue        # 进场确认
│   │   ├── Profile.vue                  # 个人资料
│   │   └── ChangePassword.vue           # 修改密码
│   ├── consumer/         # 消费者端页面
│   │   ├── Home.vue                     # 首页
│   │   └── TraceabilityDetail.vue       # 溯源详情
│   └── admin/            # 管理端页面
│       ├── Login.vue                    # 管理员登录
│       ├── Dashboard.vue                # 仪表板
│       ├── Enterprise.vue               # 企业管理
│       ├── EnterpriseCreate.vue         # 新建企业
│       └── EnterpriseEdit.vue           # 编辑企业
├── App.vue               # 根组件
└── main.js               # 入口文件
```

## 🛠️ 技术栈

- **前端框架**: Vue 3.2.13
- **UI组件库**: Element Plus 2.4.4
- **状态管理**: Vuex 4.0.0
- **路由管理**: Vue Router 4.0.3
- **HTTP客户端**: Axios 1.6.0
- **图表库**: ECharts 5.4.3
- **构建工具**: Vue CLI 5.0.0
- **样式预处理**: Less 4.0.0

## 🚀 快速开始

### 环境要求

- Node.js >= 14.0.0
- npm >= 6.0.0

### 安装依赖

```bash
npm install
```

### 开发环境运行

```bash
npm run serve
```

### 生产环境构建

```bash
npm run build
```

### 代码检查

```bash
npm run lint
```

## 📱 功能模块

### 流通节点端

- **登录认证**: 企业用户登录
- **首页**: 企业信息展示和功能入口
- **产品批号管理**: 创建、编辑、查看、删除产品批号
- **进场确认**: 下游企业进场确认流程
- **个人资料**: 企业信息查看和修改
- **密码管理**: 修改登录密码

### 消费者端

- **溯源查询**: 通过溯源标识码查询产品信息
- **扫码功能**: 支持二维码扫描（待实现）
- **溯源详情**: 展示完整的溯源链路信息

### 系统管理端

- **管理员登录**: 系统管理员认证
- **企业管理**: 企业信息的增删改查
- **数据统计**: 多维度数据可视化展示
- **权限管理**: 用户权限控制

## 🎨 设计特色

- **统一设计语言**: 采用Element Plus设计规范
- **响应式布局**: 适配不同屏幕尺寸
- **现代化UI**: 渐变色彩和卡片式设计
- **交互友好**: 丰富的动画效果和反馈
- **可定制性**: 支持主题切换和个性化配置

## 📊 数据可视化

- **趋势图表**: 企业注册数量趋势
- **分布图表**: 省份和类型分布统计
- **柱状图表**: 多维度数据对比
- **饼状图表**: 比例关系展示

## 🔧 配置说明

### API配置

在 `src/config/index.js` 中配置API基础URL和其他参数：

```javascript
export default {
  api: {
    baseURL: process.env.VUE_APP_API_BASE_URL || 'http://localhost:8080/api',
    timeout: 10000
  }
}
```

### 路由配置

系统支持三个主要路由模块：

- `/circulation/*` - 流通节点端
- `/consumer/*` - 消费者端  
- `/admin/*` - 系统管理端

### 状态管理

使用Vuex进行状态管理，包含以下模块：

- `user` - 用户信息和权限管理
- `app` - 应用全局状态

## 🚀 部署说明

### 开发环境

1. 克隆项目到本地
2. 安装依赖: `npm install`
3. 启动开发服务器: `npm run serve`
4. 访问 `http://localhost:8080`

### 生产环境

1. 构建项目: `npm run build`
2. 将 `dist` 目录部署到Web服务器
3. 配置Nginx或其他Web服务器
4. 确保API接口可正常访问

## 🤝 贡献指南

1. Fork 本仓库
2. 创建特性分支: `git checkout -b feature/AmazingFeature`
3. 提交更改: `git commit -m 'Add some AmazingFeature'`
4. 推送到分支: `git push origin feature/AmazingFeature`
5. 提交Pull Request

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情

## 📞 联系方式

- 邮箱: support@example.com
- 项目地址: [GitHub Repository]

## 🙏 致谢

感谢以下开源项目的支持：

- [Vue.js](https://vuejs.org/)
- [Element Plus](https://element-plus.org/)
- [ECharts](https://echarts.apache.org/)
- [Axios](https://axios-http.com/)
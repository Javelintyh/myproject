# Vue 3 + Vite

This template should help get you started developing with Vue 3 in Vite. The template uses Vue 3 `<script setup>` SFCs, check out the [script setup docs](https://v3.vuejs.org/api/sfc-script-setup.html#sfc-script-setup) to learn more.

Learn more about IDE Support for Vue in the [Vue Docs Scaling up Guide](https://vuejs.org/guide/scaling-up/tooling.html#ide-support).

# 粤语学习系统

一个基于 Flask + Vue3 的粤语学习平台，支持词汇学习、场景对话、学习记录等功能。

内置账号：
学习者账号：study / 123456
组织成员账号：organization / 123456
管理员账号：admin / 123456

## 技术栈

### 后端技术栈
- **Python 环境**
  - Python 3.9+
  - pip (Python 包管理器)

- **数据库**
  - SQLite 3 (开发环境)
  - SQLAlchemy 2.0.23 (ORM)
  - Alembic 1.12.1 (数据库迁移)

- **Web 框架**
  - Flask 2.3.3
  - Flask-SQLAlchemy 3.1.1
  - Flask-JWT-Extended 4.7.1
  - Flask-CORS 4.0.0

- **安全组件**
  - PyJWT 2.8.0
  - bcrypt 4.0.1
  - cryptography 41.0.5

### 前端技术栈
- **核心框架**
  - Vue 3.x
  - Vite (构建工具)

- **UI 组件库**
  - Element Plus (Vue 3 版本)

- **状态管理**
  - Pinia (Vue 3 推荐的状态管理)

- **路由**
  - Vue Router 4.x

- **HTTP 客户端**
  - Axios

- **开发工具**
  - Node.js 16+
  - npm/yarn (包管理器)

## 开发环境要求

### 开发工具
- **版本控制**
  - Git

- **IDE/编辑器**
  - VS Code (推荐)
  - PyCharm (Python 开发)

- **数据库工具**
  - SQLite Browser (开发环境)

- **API 测试**
  - Postman/Insomnia

### 浏览器兼容性
- Chrome 80+
- Firefox 75+
- Edge 80+
- Safari 13+

## 项目结构
```
yueyu-system/
├── backend/                # 后端项目目录
│   ├── flaskProject/      # Flask 项目
│   │   ├── app.py        # 主应用
│   │   ├── models.py     # 数据模型
│   │   └── ...
│   ├── requirements.txt   # Python 依赖
│   └── ...
├── frontend/              # 前端项目目录
│   └── vue3-yueyu/       # Vue3 项目
│       ├── src/          # 源代码
│       ├── public/       # 静态资源
│       └── ...
└── README.md             # 项目文档
```

## 快速开始

### 后端启动
1. 进入后端 Flask 项目目录
```bash
cd backend/flaskProject
```

2. 创建虚拟环境（若尚未创建）
```bash
python -m venv venv
```

3. 激活虚拟环境并安装依赖
```bash
# Windows：激活
venv\Scripts\activate
# 然后安装依赖
pip install flask flask-cors flask-sqlalchemy flask-jwt-extended flask-migrate werkzeug
# Linux/Mac：激活
source venv/bin/activate
pip install flask flask-cors flask-sqlalchemy flask-jwt-extended flask-migrate werkzeug
```

4. 启动服务（任选一种方式）
```bash
# 方式 A：已激活 venv 时
python app.py

# 方式 B：未激活 venv 时，直接用 venv 的 Python（推荐，避免用到系统 Python）
# Windows
venv\Scripts\python.exe app.py
# 或双击运行 backend/flaskProject/run.bat
```

### 前端启动
1. 进入前端目录
```bash
cd frontend/vue3-yueyu
```

2. 安装依赖
```bash
npm install
```

3. 启动开发服务器
```bash
npm run dev
```

## 部署说明

### 开发环境
- 使用 SQLite 数据库
- 后端运行在 `http://localhost:5000`
- 前端运行在 `http://localhost:5173`

### 生产环境
- **服务器要求**
  - Windows Server 2019/2022
  - Linux (推荐)

- **Web 服务器**
  - Nginx
  - Gunicorn/uWSGI (Python WSGI 服务器)

- **数据库**
  - MySQL/PostgreSQL (推荐)

## 功能特性
- 用户认证与授权
- 粤语词汇学习
- 场景对话练习
- 学习进度追踪
- 管理员后台管理

## 贡献指南
1. Fork 本仓库
2. 创建特性分支
3. 提交更改
4. 推送到分支
5. 创建 Pull Request

## 许可证
MIT License 
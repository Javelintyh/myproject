#!/bin/bash

echo "肉类食品溯源平台 - 启动脚本"
echo "================================"

# 检查Node.js环境
echo "正在检查Node.js环境..."
if ! command -v node &> /dev/null; then
    echo "错误: 未检测到Node.js，请先安装Node.js"
    echo "下载地址: https://nodejs.org/"
    exit 1
fi

# 检查npm环境
echo "正在检查npm环境..."
if ! command -v npm &> /dev/null; then
    echo "错误: 未检测到npm，请检查Node.js安装"
    exit 1
fi

# 安装依赖
echo "正在安装项目依赖..."
npm install

if [ $? -ne 0 ]; then
    echo "错误: 依赖安装失败"
    exit 1
fi

# 启动开发服务器
echo "正在启动开发服务器..."
echo "项目将在 http://localhost:8080 启动"
echo "按 Ctrl+C 停止服务器"
echo ""

npm run serve

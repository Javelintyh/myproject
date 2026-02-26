@echo off
echo 肉类食品溯源平台 - 启动脚本
echo ================================

echo 正在检查Node.js环境...
node --version >nul 2>&1
if %errorlevel% neq 0 (
    echo 错误: 未检测到Node.js，请先安装Node.js
    echo 下载地址: https://nodejs.org/
    pause
    exit /b 1
)

echo 正在检查npm环境...
npm --version >nul 2>&1
if %errorlevel% neq 0 (
    echo 错误: 未检测到npm，请检查Node.js安装
    pause
    exit /b 1
)

echo 正在安装项目依赖...
call npm install

if %errorlevel% neq 0 (
    echo 错误: 依赖安装失败
    pause
    exit /b 1
)

echo 正在启动开发服务器...
echo 项目将在 http://localhost:8080 启动
echo 按 Ctrl+C 停止服务器
echo.

call npm run serve

pause

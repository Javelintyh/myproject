@echo off
cd /d "%~dp0"
if not exist "venv\Scripts\python.exe" (
    echo venv 不存在，请先执行: python -m venv venv
    echo 然后: venv\Scripts\pip install flask flask-cors flask-sqlalchemy flask-jwt-extended flask-migrate werkzeug
    pause
    exit /b 1
)
venv\Scripts\python.exe app.py
pause

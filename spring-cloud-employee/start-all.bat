@echo off
chcp 65001 >nul
title 员工管理系统 - 一键启动
set "JAVA_HOME=C:\Program Files\Java\jdk1.8.0_172"
set "JAVA=%JAVA_HOME%\bin\java.exe"
set "ROOT=%~dp0"
set "MYSQL=D:\tools\mysql\bin\mysqld.exe"
set "REDIS=D:\tools\redis\redis-server.exe"

echo [1/5] MySQL ...
tasklist /FI "IMAGENAME eq mysqld.exe" 2>nul | find /I "mysqld.exe" >nul
if errorlevel 1 (
    start "MySQL" /min "%MYSQL%" --console --basedir=D:\tools\mysql --datadir=D:\tools\mysql\data --port=3306
    timeout /t 8 >nul
) else (
    echo       already running
)

echo [2/5] Redis ...
tasklist /FI "IMAGENAME eq redis-server.exe" 2>nul | find /I "redis-server.exe" >nul
if errorlevel 1 (
    start "Redis" /min "%REDIS%"
    timeout /t 3 >nul
) else (
    echo       already running
)

echo [3/5] Eureka 8761 ...
start "emp-eureka" "%JAVA%" -jar "%ROOT%emp-eureka\target\emp-eureka-1.0.0.jar"
timeout /t 15 >nul

echo [4/5] Provider 8001 ...
start "emp-provider" "%JAVA%" -jar "%ROOT%emp-provider\target\emp-provider-1.0.0.jar"
timeout /t 8 >nul

echo [5/5] Consumer 8002 + Zuul 9000 ...
start "emp-consumer" "%JAVA%" -jar "%ROOT%emp-consumer\target\emp-consumer-1.0.0.jar"
start "emp-zuul" "%JAVA%" -jar "%ROOT%emp-zuul\target\emp-zuul-1.0.0.jar"

echo.
echo 四个服务窗口已弹出，等 40 秒后打开 http://localhost:8761
echo 看到 EMP-PROVIDER / EMP-CONSUMER / EMP-ZUUL 三行 UP 即为启动成功
pause

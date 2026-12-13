@echo off
chcp 65001 >nul
title 员工管理系统 - 停止全部服务
echo 正在停止四个微服务 ...
powershell -NoProfile -Command "Get-CimInstance Win32_Process -Filter \"Name='java.exe'\" | Where-Object { $_.CommandLine -like '*emp-*1.0.0.jar*' } | ForEach-Object { Stop-Process -Id $_.ProcessId -Force }"
echo 微服务已停止（MySQL 与 Redis 保持运行，如需一并停止请手动关闭对应窗口）
pause

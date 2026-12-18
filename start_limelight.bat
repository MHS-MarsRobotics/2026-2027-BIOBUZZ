@echo off
title Limelight 3A Connection Setup
echo ===================================================
echo   Limelight 3A Automatic Connection ^& Forwarder
echo ===================================================
echo.

set ADB="%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"

if not exist %ADB% (
    echo [ERROR] ADB executable not found at %ADB%.
    echo Please ensure Android Studio SDK platform-tools are installed.
    pause
    exit /b 1
)

echo [1/3] Connecting to Control Hub Wi-Fi (192.168.43.1:5555)...
%ADB% connect 192.168.43.1:5555

echo [2/3] Setting up local port forwards (5801, 5800, 5802, 5807)...
%ADB% forward tcp:5801 tcp:5801
%ADB% forward tcp:5800 tcp:5800
%ADB% forward tcp:5802 tcp:5802
%ADB% forward tcp:5807 tcp:5807

echo [3/3] Setting up Control Hub hardware bridge to Limelight 3A (172.29.0.1)...
%ADB% shell "nohup toybox nc -s 0.0.0.0 -p 5801 -L toybox nc 172.29.0.1 5801 >/dev/null 2>&1 &"
%ADB% shell "nohup toybox nc -s 0.0.0.0 -p 5800 -L toybox nc 172.29.0.1 5800 >/dev/null 2>&1 &"
%ADB% shell "nohup toybox nc -s 0.0.0.0 -p 5802 -L toybox nc 172.29.0.1 5802 >/dev/null 2>&1 &"
%ADB% shell "nohup toybox nc -s 0.0.0.0 -p 5807 -L toybox nc 172.29.0.1 5807 >/dev/null 2>&1 &"

echo [4/4] Launching Limelight Web Dashboard...
start http://localhost:5801

echo.
echo ===================================================
echo SUCCESS! Dashboard active at http://localhost:5801
echo ===================================================
pause

# Limelight 3A Automatic Connection Setup Script

Write-Host "===================================================" -ForegroundColor Cyan
Write-Host "  Limelight 3A Automatic Connection Setup" -ForegroundColor Cyan
Write-Host "===================================================" -ForegroundColor Cyan
Write-Host ""

$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"

if (-not (Test-Path $adb)) {
    Write-Host "[ERROR] ADB not found at $adb" -ForegroundColor Red
    return
}

Write-Host "[1/3] Connecting to Control Hub (192.168.43.1:5555)..." -ForegroundColor Yellow
& $adb connect 192.168.43.1:5555

Write-Host "[2/3] Setting up local port forwards (5801, 5800, 5802, 5807)..." -ForegroundColor Yellow
& $adb forward tcp:5801 tcp:5801
& $adb forward tcp:5800 tcp:5800
& $adb forward tcp:5802 tcp:5802
& $adb forward tcp:5807 tcp:5807

Write-Host "[3/3] Setting up Control Hub hardware bridge to Limelight..." -ForegroundColor Yellow
& $adb shell "nohup toybox nc -s 0.0.0.0 -p 5801 -L toybox nc 172.29.0.1 5801 >/dev/null 2>&1 &"
& $adb shell "nohup toybox nc -s 0.0.0.0 -p 5800 -L toybox nc 172.29.0.1 5800 >/dev/null 2>&1 &"
& $adb shell "nohup toybox nc -s 0.0.0.0 -p 5802 -L toybox nc 172.29.0.1 5802 >/dev/null 2>&1 &"
& $adb shell "nohup toybox nc -s 0.0.0.0 -p 5807 -L toybox nc 172.29.0.1 5807 >/dev/null 2>&1 &"

Write-Host "[4/4] Opening Limelight Web Dashboard in browser..." -ForegroundColor Green
Start-Process "http://localhost:5801"

Write-Host ""
Write-Host "===================================================" -ForegroundColor Green
Write-Host " SUCCESS! Dashboard active at http://localhost:5801" -ForegroundColor Green
Write-Host "===================================================" -ForegroundColor Green

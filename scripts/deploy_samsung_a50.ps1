# =============================================================================
# NextAI Punch Game — Automated ADB Wireless Pairing & Deployment Script
# Target Device: SAMSUNG A50 (Android 11+ Wireless Debugging)
# IP & Port: 192.168.1.2:35977 | Pairing Port: 28721 | Pairing Code: 741742
# =============================================================================

param(
    [string]$DeviceIp = "192.168.1.2",
    [int]$ConnectPort = 35977,
    [int]$PairPort = 28721,
    [string]$PairCode = "741742",
    [string]$AdbPath = "E:\AndroidSDK\platform-tools\adb.exe",
    [string]$ApkPath = "$PSScriptRoot\..\CONVERT\apps\android\app\build\outputs\apk\debug\app-debug.apk"
)

$ErrorActionPreference = "Continue"
Write-Host "=================================================================" -ForegroundColor Cyan
Write-Host " NextAI Punch Game (global.nextai.punchgame) - SAMSUNG A50 Deploy" -ForegroundColor Cyan
Write-Host "=================================================================" -ForegroundColor Cyan

if (-not (Test-Path $AdbPath)) {
    Write-Error "ADB executable not found at $AdbPath"
    exit 1
}

Write-Host "[1/5] Checking TCP reachability to $DeviceIp`:$ConnectPort ..." -ForegroundColor Yellow
$tcpCheck = Test-NetConnection -ComputerName $DeviceIp -Port $ConnectPort -WarningAction SilentlyContinue
Write-Host "      TcpTestSucceeded = $($tcpCheck.TcpTestSucceeded)"

Write-Host "[2/5] Attempting ADB Wireless Pairing with $DeviceIp`:$PairPort (Code: $PairCode) ..." -ForegroundColor Yellow
& $AdbPath pair "$DeviceIp`:$PairPort" $PairCode

Write-Host "[3/5] Connecting ADB to $DeviceIp`:$ConnectPort ..." -ForegroundColor Yellow
$connectOutput = & $AdbPath connect "$DeviceIp`:$ConnectPort"
Write-Host "      $connectOutput"

$devicesOutput = & $AdbPath devices -l
Write-Host "[4/5] Connected ADB Devices:" -ForegroundColor Yellow
Write-Host $devicesOutput

if ($devicesOutput -match "$DeviceIp`:$ConnectPort\s+device") {
    Write-Host "[5/5] Device online! Installing $ApkPath ..." -ForegroundColor Green
    & $AdbPath -s "$DeviceIp`:$ConnectPort" install -r $ApkPath
    & $AdbPath -s "$DeviceIp`:$ConnectPort" shell am start -n "global.nextai.punchgame/.MainActivity"
    Start-Sleep -Seconds 3
    & $AdbPath -s "$DeviceIp`:$ConnectPort" logcat -d -t 80 | Select-String "nextai|AndroidRuntime|FATAL"
} else {
    Write-Warning "Device $DeviceIp`:$ConnectPort is currently unreachable/offline on LAN. Wake SAMSUNG A50 screen, enable Wireless Debugging, and re-run this script."
}

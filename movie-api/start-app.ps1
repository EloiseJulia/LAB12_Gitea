# Movie API 启动脚本
Write-Host "=== Movie API 启动脚本 ===" -ForegroundColor Cyan
Write-Host ""

# 检查并停止已运行的Java进程
$javaProcesses = Get-Process | Where-Object {$_.ProcessName -eq "java"}
if ($javaProcesses) {
    Write-Host "发现正在运行的 Java 进程，正在停止..." -ForegroundColor Yellow
    $javaProcesses | Stop-Process -Force
    Start-Sleep -Seconds 2
}

# 检查端口占用
$port8080 = netstat -ano | findstr :8080
if ($port8080) {
    Write-Host "警告: 端口 8080 已被占用!" -ForegroundColor Red
    Write-Host $port8080
    Write-Host "请先释放端口或更改配置" -ForegroundColor Yellow
    exit
}

Write-Host "正在启动应用..." -ForegroundColor Green
Write-Host "这可能需要 30-60 秒，请耐心等待..." -ForegroundColor Yellow
Write-Host ""

# 启动应用
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$PWD'; mvn spring-boot:run" -WindowStyle Normal

Write-Host "应用正在后台启动..." -ForegroundColor Cyan
Write-Host ""
Write-Host "等待 45 秒后检查应用状态..." -ForegroundColor Yellow
Start-Sleep -Seconds 45

Write-Host ""
Write-Host "=== 检查应用状态 ===" -ForegroundColor Cyan
$port = netstat -ano | findstr :8080
if ($port) {
    Write-Host "✓ 应用已成功启动!" -ForegroundColor Green
    Write-Host ""
    Write-Host "可以访问以下地址:" -ForegroundColor Cyan
    Write-Host "  • http://localhost:8080/api/movies" -ForegroundColor White
    Write-Host "  • http://localhost:8080/swagger-ui.html" -ForegroundColor White
    Write-Host "  • http://localhost:8080/api-docs" -ForegroundColor White
    Write-Host ""
    
    # 测试 API
    try {
        $response = Invoke-RestMethod -Uri "http://localhost:8080/api/movies" -TimeoutSec 3
        Write-Host "✓ API 测试成功! 返回 $($response.Count) 部电影" -ForegroundColor Green
    } catch {
        Write-Host "API 响应异常: $($_.Exception.Message)" -ForegroundColor Yellow
    }
} else {
    Write-Host "✗ 应用未启动，端口 8080 未监听" -ForegroundColor Red
    Write-Host ""
    Write-Host "可能的原因:" -ForegroundColor Yellow
    Write-Host "  1. 应用还在启动中（请再等待 30 秒）" -ForegroundColor White
    Write-Host "  2. 编译错误或依赖问题" -ForegroundColor White
    Write-Host "  3. 查看新打开的 PowerShell 窗口中的错误信息" -ForegroundColor White
    Write-Host ""
    Write-Host "提示: 查看新打开的 PowerShell 窗口以查看详细启动日志" -ForegroundColor Cyan
}


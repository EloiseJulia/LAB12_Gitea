# Flask Docker Compose Lab - 测试脚本
# 使用方法: .\test.ps1

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Flask Docker Compose Lab - 测试脚本" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 检查 Docker 是否运行
Write-Host "[1/5] 检查 Docker 状态..." -ForegroundColor Yellow
try {
    docker ps | Out-Null
    Write-Host "✓ Docker 正在运行" -ForegroundColor Green
} catch {
    Write-Host "✗ Docker Desktop 未运行！" -ForegroundColor Red
    Write-Host "请先启动 Docker Desktop，然后重新运行此脚本。" -ForegroundColor Red
    exit 1
}

# 检查 .env 文件
Write-Host "[2/5] 检查环境变量文件..." -ForegroundColor Yellow
if (Test-Path .env) {
    Write-Host "✓ .env 文件存在" -ForegroundColor Green
} else {
    if (Test-Path .env.example) {
        Copy-Item .env.example .env
        Write-Host "✓ 已从 .env.example 创建 .env 文件" -ForegroundColor Green
    } else {
        Write-Host "✗ .env.example 文件不存在" -ForegroundColor Red
        exit 1
    }
}

# 停止旧容器（如果存在）
Write-Host "[3/5] 清理旧容器..." -ForegroundColor Yellow
docker compose down 2>&1 | Out-Null
Write-Host "✓ 清理完成" -ForegroundColor Green

# 构建并启动服务
Write-Host "[4/5] 构建并启动服务..." -ForegroundColor Yellow
docker compose up -d --build
if ($LASTEXITCODE -eq 0) {
    Write-Host "✓ 服务启动成功" -ForegroundColor Green
} else {
    Write-Host "✗ 服务启动失败" -ForegroundColor Red
    exit 1
}

# 等待服务就绪
Write-Host "等待服务就绪（最多30秒）..." -ForegroundColor Yellow
$maxAttempts = 30
$attempt = 0
$ready = $false

while ($attempt -lt $maxAttempts -and -not $ready) {
    Start-Sleep -Seconds 1
    $attempt++
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:5000/health" -TimeoutSec 2 -UseBasicParsing -ErrorAction Stop
        if ($response.StatusCode -eq 200) {
            $ready = $true
        }
    } catch {
        Write-Host "." -NoNewline -ForegroundColor Gray
    }
}
Write-Host ""

if (-not $ready) {
    Write-Host "✗ 服务未能在30秒内就绪" -ForegroundColor Red
    Write-Host "查看日志: docker compose logs" -ForegroundColor Yellow
    exit 1
}

Write-Host "✓ 服务已就绪" -ForegroundColor Green
Write-Host ""

# 测试 API 端点
Write-Host "[5/5] 测试 API 端点..." -ForegroundColor Yellow
Write-Host ""

# 测试 1: 欢迎端点
Write-Host "测试 1: GET /" -ForegroundColor Cyan
try {
    $response = Invoke-RestMethod -Uri "http://localhost:5000/" -Method Get
    Write-Host "✓ 成功: $($response | ConvertTo-Json -Compress)" -ForegroundColor Green
} catch {
    Write-Host "✗ 失败: $_" -ForegroundColor Red
}
Write-Host ""

# 测试 2: 健康检查
Write-Host "测试 2: GET /health" -ForegroundColor Cyan
try {
    $response = Invoke-RestMethod -Uri "http://localhost:5000/health" -Method Get
    Write-Host "✓ 成功: $($response | ConvertTo-Json -Compress)" -ForegroundColor Green
} catch {
    Write-Host "✗ 失败: $_" -ForegroundColor Red
}
Write-Host ""

# 测试 3: 获取所有用户
Write-Host "测试 3: GET /users" -ForegroundColor Cyan
try {
    $response = Invoke-RestMethod -Uri "http://localhost:5000/users" -Method Get
    Write-Host "✓ 成功: 找到 $($response.Count) 个用户" -ForegroundColor Green
    if ($response.Count -gt 0) {
        $response | ConvertTo-Json | Write-Host
    }
} catch {
    Write-Host "✗ 失败: $_" -ForegroundColor Red
}
Write-Host ""

# 测试 4: 创建新用户
Write-Host "测试 4: POST /users" -ForegroundColor Cyan
try {
    $body = @{
        username = "testuser_$(Get-Random)"
        email = "test$(Get-Random)@example.com"
    } | ConvertTo-Json
    
    $response = Invoke-RestMethod -Uri "http://localhost:5000/users" -Method Post -Body $body -ContentType "application/json"
    Write-Host "✓ 成功创建用户: $($response | ConvertTo-Json -Compress)" -ForegroundColor Green
} catch {
    Write-Host "✗ 失败: $_" -ForegroundColor Red
}
Write-Host ""

# 测试 5: 再次获取所有用户
Write-Host "测试 5: GET /users (验证新用户)" -ForegroundColor Cyan
try {
    $response = Invoke-RestMethod -Uri "http://localhost:5000/users" -Method Get
    Write-Host "✓ 成功: 现在有 $($response.Count) 个用户" -ForegroundColor Green
} catch {
    Write-Host "✗ 失败: $_" -ForegroundColor Red
}
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "测试完成！" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "有用的命令:" -ForegroundColor Yellow
Write-Host "  查看日志: docker compose logs -f" -ForegroundColor White
Write-Host "  停止服务: docker compose down" -ForegroundColor White
Write-Host "  查看状态: docker compose ps" -ForegroundColor White
Write-Host ""


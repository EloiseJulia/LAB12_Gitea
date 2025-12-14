# 测试 Movie API
Write-Host "=== Testing Movie API ===" -ForegroundColor Green

# 测试 1: 获取所有电影
Write-Host "`n1. Testing GET /api/movies" -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/movies" -Method GET
    Write-Host "   Status: Success" -ForegroundColor Green
    Write-Host "   Response: $($response | ConvertTo-Json -Depth 3)"
} catch {
    Write-Host "   Status: Failed" -ForegroundColor Red
    Write-Host "   Error: $($_.Exception.Message)"
}

# 测试 2: 创建一部电影
Write-Host "`n2. Testing POST /api/movies" -ForegroundColor Yellow
try {
    $movie = @{
        title = "The Matrix"
        director = "Wachowski Brothers"
        releaseDate = "1999-03-31"
        duration = 136
    } | ConvertTo-Json

    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/movies" -Method POST -Body $movie -ContentType "application/json"
    Write-Host "   Status: Success" -ForegroundColor Green
    Write-Host "   Created Movie ID: $($response.id)"
    Write-Host "   Movie Title: $($response.title)"
    $movieId = $response.id
} catch {
    Write-Host "   Status: Failed" -ForegroundColor Red
    Write-Host "   Error: $($_.Exception.Message)"
    $movieId = $null
}

# 测试 3: 获取特定电影
if ($movieId) {
    Write-Host "`n3. Testing GET /api/movies/$movieId" -ForegroundColor Yellow
    try {
        $response = Invoke-RestMethod -Uri "http://localhost:8080/api/movies/$movieId" -Method GET
        Write-Host "   Status: Success" -ForegroundColor Green
        Write-Host "   Movie: $($response.title) by $($response.director)"
    } catch {
        Write-Host "   Status: Failed" -ForegroundColor Red
        Write-Host "   Error: $($_.Exception.Message)"
    }

    # 测试 4: 添加评分
    Write-Host "`n4. Testing POST /api/movies/$movieId/ratings" -ForegroundColor Yellow
    try {
        $rating = @{
            score = 9
            comment = "Amazing movie!"
        } | ConvertTo-Json

        $response = Invoke-RestMethod -Uri "http://localhost:8080/api/movies/$movieId/ratings" -Method POST -Body $rating -ContentType "application/json"
        Write-Host "   Status: Success" -ForegroundColor Green
        Write-Host "   Rating ID: $($response.id)"
        Write-Host "   Score: $($response.score)/10"
    } catch {
        Write-Host "   Status: Failed" -ForegroundColor Red
        Write-Host "   Error: $($_.Exception.Message)"
    }
}

# 测试 5: Swagger UI
Write-Host "`n5. Testing Swagger UI" -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/swagger-ui.html" -Method GET
    if ($response.StatusCode -eq 200) {
        Write-Host "   Status: Success" -ForegroundColor Green
        Write-Host "   Swagger UI is available at: http://localhost:8080/swagger-ui.html"
    }
} catch {
    Write-Host "   Status: Failed" -ForegroundColor Red
    Write-Host "   Error: $($_.Exception.Message)"
}

Write-Host "`n=== Test Complete ===" -ForegroundColor Green


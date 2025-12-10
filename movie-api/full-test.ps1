function GET { Invoke-RestMethod -Uri $args[0] -Method GET }

function POST { 
    param([string]$Uri, [string]$Body)
    Invoke-RestMethod -Uri $Uri -Method POST -Body $Body -ContentType "application/json"
}

Write-Host "=== Movie Rating API Test ===" -ForegroundColor Cyan

# Test successful cases
Write-Host "
Testing successful operations..." -ForegroundColor Yellow

$movies = GET "http://localhost:8080/api/movies"
Write-Host "Found $($movies.Count) movies"

$ratingData = @{
    movieId = 1
    userName = "API Tester"
    stars = 5
    comment = "Perfect for testing"
} | ConvertTo-Json

$result = POST -Uri "http://localhost:8080/api/ratings" -Body $ratingData
Write-Host "Added rating with ID: $($result.id)"

$ratings = GET "http://localhost:8080/api/ratings/movie/1"
Write-Host "Movie 1 has $($ratings.Count) ratings"

$average = GET "http://localhost:8080/api/movies/1/average"
Write-Host "Movie 1 average rating: $average"

# Test error cases
Write-Host "
Testing error cases..." -ForegroundColor Yellow

$invalidData = @{
    movieId = 1
    userName = "A"  # Too short
    stars = 6       # Out of range
    comment = ""
} | ConvertTo-Json

try {
    POST -Uri "http://localhost:8080/api/ratings" -Body $invalidData
} catch {
    Write-Host "Validation error test passed: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "
Test completed!" -ForegroundColor Green

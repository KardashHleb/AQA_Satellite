$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent $PSScriptRoot
Set-Location $ProjectRoot

Write-Host "Running API tests..." -ForegroundColor Cyan
& .\gradlew.bat clean test
if ($LASTEXITCODE -ne 0) {
    Write-Host "Tests failed. Allure report will still be generated from partial results." -ForegroundColor Yellow
}

Write-Host "Starting Allure server (Ctrl+C to stop)..." -ForegroundColor Cyan
& .\gradlew.bat allureServe

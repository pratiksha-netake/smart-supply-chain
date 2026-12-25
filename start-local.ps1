<#
.SYNOPSIS
  Starts both the Python FastAPI AI/ML Microservice (port 8001) and the
  Java Spring Boot Enterprise Backend + Web Dashboard (port 8080) locally.

.EXAMPLE
  .\start-local.ps1              # Runs with zero-config H2 dev DB (MySQL-mode)
  .\start-local.ps1 -UseMySQL    # Runs against your local MySQL 8.0 Server
#>
param(
    [switch]$UseMySQL
)

$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $MyInvocation.MyCommand.Path

Write-Host "=== SmartSupply AI Enterprise Launcher ===" -ForegroundColor Cyan

# 1. Start Python FastAPI ML Engine
$MlDir = Join-Path $Root "ml-service-python"
$VenvUvicorn = Join-Path $MlDir ".venv\Scripts\uvicorn.exe"
if (-not (Test-Path $VenvUvicorn)) {
    Write-Host "Setting up Python ML virtual environment..." -ForegroundColor Yellow
    python -m venv (Join-Path $MlDir ".venv")
    & (Join-Path $MlDir ".venv\Scripts\pip.exe") install -r (Join-Path $MlDir "requirements.txt")
}

Write-Host "[1/2] Launching Python AI/ML Microservice on http://localhost:8001 ..." -ForegroundColor Green
Start-Process powershell -ArgumentList "-NoExit", "-Command", "Set-Location '$MlDir'; & '$VenvUvicorn' app.main:app --host 0.0.0.0 --port 8001"

Start-Sleep -Seconds 3

# 2. Start Java Spring Boot Backend (also serves frontend/ on port 8080)
$BackendDir = Join-Path $Root "backend-spring"
$Profile = if ($UseMySQL) { "mysql" } else { "dev" }
Write-Host "[2/2] Launching Spring Boot 3 Backend (profile=$Profile) on http://localhost:8080 ..." -ForegroundColor Green
Write-Host "      Web Dashboard : http://localhost:8080" -ForegroundColor Cyan
Write-Host "      Swagger API   : http://localhost:8080/swagger-ui.html" -ForegroundColor Cyan
Write-Host "      ML Engine Docs: http://localhost:8001/docs" -ForegroundColor Cyan

Set-Location $BackendDir
& ".\mvnw.cmd" spring-boot:run "-Dspring-boot.run.profiles=$Profile"

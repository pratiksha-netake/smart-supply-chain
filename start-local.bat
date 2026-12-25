@echo off
setlocal
set "ROOT=%~dp0"
set "ML_DIR=%ROOT%ml-service-python"
set "BE_DIR=%ROOT%backend-spring"
set "UVICORN=%ML_DIR%\.venv\Scripts\uvicorn.exe"
set "JAR=%BE_DIR%\target\smart-supply-chain-backend-2.0.0.jar"

set "PROFILE=dev"
if /I "%1"=="mysql" set "PROFILE=mysql"
if /I "%1"=="-UseMySQL" set "PROFILE=mysql"

if exist "C:\Program Files\Java\jdk-23\bin\java.exe" (
    set "JAVA_EXE=C:\Program Files\Java\jdk-23\bin\java.exe"
) else if exist "C:\Program Files\Java\jdk-20\bin\java.exe" (
    set "JAVA_EXE=C:\Program Files\Java\jdk-20\bin\java.exe"
) else (
    set "JAVA_EXE=java"
)

echo ============================================================
echo   SmartSupply AI Enterprise Launcher (Profile: %PROFILE%)
echo ============================================================
echo.

echo [1/2] Starting Python FastAPI AI/ML Microservice on http://localhost:8001 ...
start "SmartSupply AI - Python ML Engine (Port 8001)" cmd /k "cd /d "%ML_DIR%" && "%UVICORN%" app.main:app --host 0.0.0.0 --port 8001"

timeout /t 3 /nobreak >nul

echo [2/2] Starting Java Spring Boot Backend + Web Dashboard on http://localhost:8080 ...
echo.
echo   Web Dashboard : http://localhost:8080
echo   Swagger API   : http://localhost:8080/swagger-ui.html
echo   ML Engine Docs: http://localhost:8001/docs
echo.

cd /d "%BE_DIR%"
if exist "%JAR%" (
    "%JAVA_EXE%" -jar "%JAR%" --spring.profiles.active=%PROFILE%
) else (
    call mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=%PROFILE%
)

endlocal

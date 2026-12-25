@echo off
setlocal
set "MAVEN_VERSION=3.9.9"
set "MAVEN_DIR=%~dp0.mvn\apache-maven-%MAVEN_VERSION%"
set "MAVEN_CMD=%MAVEN_DIR%\bin\mvn.cmd"

if not exist "%MAVEN_CMD%" (
    echo Downloading Apache Maven %MAVEN_VERSION%...
    powershell -NoProfile -ExecutionPolicy Bypass -Command ^
      "$ProgressPreference = 'SilentlyContinue'; " ^
      "$dir = '%~dp0.mvn'; New-Item -ItemType Directory -Force -Path $dir | Out-Null; " ^
      "$zip = Join-Path $dir 'maven.zip'; " ^
      "Invoke-WebRequest -Uri 'https://archive.apache.org/dist/maven/maven-3/%MAVEN_VERSION%/binaries/apache-maven-%MAVEN_VERSION%-bin.zip' -OutFile $zip; " ^
      "Expand-Archive -Path $zip -DestinationPath $dir -Force; " ^
      "Remove-Item $zip -Force"
)

if exist "C:\Program Files\Java\jdk-23" (
    if "%JAVA_HOME%"=="" set "JAVA_HOME=C:\Program Files\Java\jdk-23"
) else if exist "C:\Program Files\Java\jdk-20" (
    if "%JAVA_HOME%"=="" set "JAVA_HOME=C:\Program Files\Java\jdk-20"
)

call "%MAVEN_CMD%" %*
endlocal

@echo off
setlocal EnableExtensions
set "GRADLE_VERSION=9.9.1"
set "GRADLE_ROOT=%USERPROFILE%\.gradle\parking-bootstrap"
set "GRADLE_HOME=%GRADLE_ROOT%\gradle-%GRADLE_VERSION%"
set "GRADLE_EXE=%GRADLE_HOME%\bin\gradle.bat"

if not exist "%GRADLE_EXE%" (
    echo Gradle %GRADLE_VERSION% not found. Downloading it for the first run...
    powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $root=Join-Path $env:USERPROFILE '.gradle\parking-bootstrap'; New-Item -ItemType Directory -Force -Path $root | Out-Null; $zip=Join-Path $root 'gradle-%GRADLE_VERSION%-bin.zip'; Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip' -OutFile $zip; Expand-Archive -LiteralPath $zip -DestinationPath $root -Force; Remove-Item -LiteralPath $zip -Force"
    if errorlevel 1 (
        echo Gradle download failed. Check your internet connection.
        exit /b 1
    )
)

pushd "%~dp0"
call "%GRADLE_EXE%" %*
set "RESULT=%ERRORLEVEL%"
popd
exit /b %RESULT%

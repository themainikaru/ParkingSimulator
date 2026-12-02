@echo off
setlocal
pushd "%~dp0"
echo Starting parking simulator...
call gradlew.bat run
set "RESULT=%ERRORLEVEL%"
popd
if not "%RESULT%"=="0" pause
exit /b %RESULT%

@echo off
setlocal

set BASE=%~dp0

powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%BASE%package.ps1" %*
set EXITCODE=%ERRORLEVEL%

if %EXITCODE% neq 0 (
    echo.
    echo [ERROR] Build failed with exit code %EXITCODE%
    echo.
)

if not "%1"=="--no-pause" pause
exit /b %EXITCODE%

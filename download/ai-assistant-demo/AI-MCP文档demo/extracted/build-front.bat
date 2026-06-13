@echo off
cd /d "%~dp0front"
echo Building frontend...
call npm run build
echo.
echo Build complete! Output: %~dp0front\dist
pause

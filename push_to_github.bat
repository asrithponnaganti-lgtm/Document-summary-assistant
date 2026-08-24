@echo off
setlocal
cd /d "%~dp0"
set PATH=%LOCALAPPDATA%\Programs\Git\cmd;%PATH%
echo [INFO] Pushing branch 'main' to origin...
git push -u origin main
pause

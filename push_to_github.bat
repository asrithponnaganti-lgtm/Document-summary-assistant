@echo off
setlocal
cd /d "%~dp0"

set /p TOKEN="Enter your GitHub Personal Access Token (PAT): "
if "%TOKEN%"=="" (
    echo [ERROR] No token entered. Aborting push.
    pause
    exit /b 1
)

echo [INFO] Pushing branch 'main' to https://github.com/asrithponnaganti-lgtm/Document-summary-assistant.git ...
python -c "from dulwich import porcelain, repo; r = repo.Repo('.'); porcelain.push(r, remote_location='https://oauth2:%TOKEN%@github.com/asrithponnaganti-lgtm/Document-summary-assistant.git', refspecs=[b'refs/heads/main:refs/heads/main']); print('Successfully pushed to GitHub!')"
pause

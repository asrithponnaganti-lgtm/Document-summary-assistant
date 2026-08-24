# Push to GitHub
Set-Location $PSScriptRoot

$token = $env:GITHUB_TOKEN
if ([string]::IsNullOrWhiteSpace($token)) {
    $token = Read-Host -Prompt "Enter your GitHub Personal Access Token (PAT)"
}

if ([string]::IsNullOrWhiteSpace($token)) {
    Write-Host "[ERROR] No token entered. Aborting push." -ForegroundColor Red
    exit 1
}

Write-Host "[INFO] Pushing branch 'main' to GitHub..." -ForegroundColor Cyan
python -c "from dulwich import porcelain, repo; r = repo.Repo('.'); porcelain.push(r, remote_location='https://oauth2:$token@github.com/asrithponnaganti-lgtm/Document-summary-assistant.git', refspecs=[b'refs/heads/main:refs/heads/main']); print('Successfully pushed to GitHub!')"

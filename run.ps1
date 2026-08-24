# Document Summary Assistant Launcher
Set-Location $PSScriptRoot

if ([string]::IsNullOrWhiteSpace($env:GEMINI_API_KEY)) {
    Write-Host "[INFO] GEMINI_API_KEY is not set. Running in Demo mode with intelligent fallback." -ForegroundColor Yellow
    Write-Host "[INFO] To enable live Gemini AI, run: `$env:GEMINI_API_KEY='your_key_here'` before starting." -ForegroundColor Cyan
} else {
    Write-Host "[INFO] GEMINI_API_KEY detected. Live Gemini AI model active." -ForegroundColor Green
}

Write-Host "[INFO] Starting application on http://localhost:8080 ..." -ForegroundColor Cyan
java -jar target/document-summary-assistant-1.0.0.jar

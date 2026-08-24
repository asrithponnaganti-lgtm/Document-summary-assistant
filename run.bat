@echo off
setlocal
cd /d "%~dp0"
if "%GEMINI_API_KEY%"=="" (
    echo [INFO] GEMINI_API_KEY is not set. Running in Demo mode with intelligent fallback.
    echo [INFO] To enable live Gemini 2.5 Flash API inference, set GEMINI_API_KEY first:
    echo        set GEMINI_API_KEY=your_key_here
)
echo [INFO] Starting Document Summary Assistant on http://localhost:8080 ...
java -jar target/document-summary-assistant-1.0.0.jar
pause

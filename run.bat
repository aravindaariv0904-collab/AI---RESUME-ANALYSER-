@echo off
title AI Resume Analyzer Launcher
color 0A

echo.
echo  ==============================================================
echo     AI Resume Analyzer - Pro Full-Stack System
echo  ==============================================================
echo.

:: Ensure UTF-8 output in Python
set PYTHONUTF8=1

:: Option prompt
echo  Select Run Mode:
echo    [1] Web Application (React UI + Express API + Python AI Service)
echo    [2] Java Desktop Application (JavaFX Native UI + JDBC SQLite)
echo.
set /p mode="Enter choice [1 or 2, default=1]: "
if "%mode%"=="" set mode=1

if "%mode%"=="2" goto run_java
goto run_web

:run_web
echo.
echo  --------------------------------------------------------------
echo  Starting Full-Stack Web Services...
echo  --------------------------------------------------------------
echo.

:: 1. Python AI Service (port 8000)
echo  [1/3] Starting Python AI Service on http://localhost:8000 ...
start "AI Service :8000" cmd /k "cd /d "%~dp0ai-service" && set PYTHONUTF8=1 && python -m uvicorn main:app --host 127.0.0.1 --port 8000 --reload"
timeout /t 3 /nobreak >nul

:: 2. Node.js Backend (port 5000)
echo  [2/3] Starting Node.js API Backend on http://localhost:5000 ...
start "Backend :5000" cmd /k "cd /d "%~dp0backend" && npm run dev"
timeout /t 3 /nobreak >nul

:: 3. React Frontend (port 5173)
echo  [3/3] Starting React Frontend on http://localhost:5173 ...
start "Frontend :5173" cmd /k "cd /d "%~dp0website" && npm run dev"
timeout /t 5 /nobreak >nul

echo.
echo  Opening browser to: http://localhost:5173
start "" "http://localhost:5173"

echo.
echo  ==============================================================
echo   All 3 services are running in background terminals!
echo   Close their respective windows to stop them.
echo  ==============================================================
echo.
pause
exit /b 0

:run_java
echo.
echo  --------------------------------------------------------------
echo  Launching Java Native Desktop Pro Application...
echo  --------------------------------------------------------------
echo.
if exist "target\ai-resume-analyzer-1.0-SNAPSHOT-jar-with-dependencies.jar" (
    java -jar target\ai-resume-analyzer-1.0-SNAPSHOT-jar-with-dependencies.jar
) else (
    echo  Building package first...
    call .maven\apache-maven-3.9.6\bin\mvn.cmd clean package -DskipTests
    java -jar target\ai-resume-analyzer-1.0-SNAPSHOT-jar-with-dependencies.jar
)
pause
exit /b 0

@echo off
REM =============================================
REM   AI Resume Screening System - Build Script
REM =============================================

echo ========================================
echo   Building AI Resume Screening System
echo ========================================

REM Create output directory
if not exist "out" mkdir out

REM Compile all Java source files
echo [1/2] Compiling Java sources...
javac -d out -cp "lib\sqlite-jdbc-3.45.1.0.jar;lib\slf4j-api-2.0.9.jar" src\main\java\com\resumescreener\model\Candidate.java src\main\java\com\resumescreener\parser\ResumeParser.java src\main\java\com\resumescreener\engine\Matcher.java src\main\java\com\resumescreener\db\DatabaseManager.java src\main\java\com\resumescreener\ui\DashboardFrame.java src\main\java\com\resumescreener\Main.java

if %ERRORLEVEL% neq 0 (
    echo [ERROR] Compilation failed!
    pause
    exit /b 1
)

echo [2/2] Compilation successful!
echo.
echo ========================================
echo   To run the application:
echo   run.bat
echo ========================================
pause

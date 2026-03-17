@echo off
REM =============================================
REM   AI Resume Screening System - Run Script
REM =============================================

echo ========================================
echo   AI Resume Screening System v1.0
echo ========================================

REM Run the application with all libraries
java -cp "out;lib\sqlite-jdbc-3.45.1.0.jar;lib\slf4j-api-2.0.9.jar;lib\slf4j-simple-2.0.9.jar" com.resumescreener.Main

pause

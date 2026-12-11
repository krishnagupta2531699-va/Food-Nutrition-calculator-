@echo off
cd /d "%~dp0src"
javac *.java
if errorlevel 1 (echo Compile error. & pause & exit /b 1)
java -cp ".;../lib/*" Main
pause

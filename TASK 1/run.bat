@echo off
cd /d "%~dp0"
javac -encoding UTF-8 Student.java GradeManager.java Main.java
if errorlevel 1 exit /b 1
java Main

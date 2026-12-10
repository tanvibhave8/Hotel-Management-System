@echo off
setlocal
cd /d "%~dp0"

set "JAVAC=javac.exe"
if defined JAVA_HOME set "JAVAC=%JAVA_HOME%\bin\javac.exe"
"%JAVAC%" -version
if errorlevel 1 (
    echo.
    echo Install JDK 21 or newer. Set JAVA_HOME to the JDK folder and open a new Command Prompt.
    echo Example: C:\Program Files\Java\jdk-21
    exit /b 1
)

if not defined HOTEL_PORT set "HOTEL_PORT=8080"
call "%~dp0mvnw.cmd" spring-boot:run -Dspring-boot.run.profiles=split-backend
exit /b %ERRORLEVEL%

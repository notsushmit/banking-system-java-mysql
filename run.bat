@echo off
echo Banking System - Compilation and Execution
echo ==========================================

echo.
echo Compiling Java files...
javac -cp "lib/mysql-connector-java-5.1.49.jar" src/*.java

if %errorlevel% neq 0 (
    echo.
    echo Compilation failed! Please check for errors.
    pause
    exit /b 1
)

echo.
echo Compilation successful!
echo.
echo Starting Banking System...
java -cp "src;lib/mysql-connector-java-5.1.49.jar" Main

pause
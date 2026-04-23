@echo off
echo Compiling Java Server...
if not exist bin mkdir bin
javac src\*.java -d bin

if %ERRORLEVEL% NEQ 0 (
    echo Compilation failed!
    pause
    exit /b %ERRORLEVEL%
)

echo Starting City Issue Reporting Platform...
java -cp bin src.Main
pause

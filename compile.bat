@echo off
echo Compiling Else-if Image Compression Tool...

REM Create bin directory if it doesn't exist
if not exist bin mkdir bin

REM Compile all Java files
javac -d bin src\com\cvut\koval\*.java src\com\cvut\koval\core\*.java src\com\cvut\koval\io\*.java

if %ERRORLEVEL% EQU 0 (
    echo.
    echo Compilation successful!
    echo Run the application with: run.bat
) else (
    echo.
    echo Compilation failed!
)

pause

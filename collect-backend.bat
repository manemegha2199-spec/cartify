@echo off
set "OUTPUT_FILE=all_backend_code.txt"

:: Clear the output file if it already exists
if exist "%OUTPUT_FILE%" del "%OUTPUT_FILE%"

echo Collecting project files into %OUTPUT_FILE%...

:: 1. Process pom.xml first
if exist "pom.xml" (
    echo ================================================================================ >> "%OUTPUT_FILE%"
    echo FILE: pom.xml >> "%OUTPUT_FILE%"
    echo ================================================================================ >> "%OUTPUT_FILE%"
    type "pom.xml" >> "%OUTPUT_FILE%"
    echo. >> "%OUTPUT_FILE%"
    echo. >> "%OUTPUT_FILE%"
)

:: 2. Process all .java and .properties files inside src
for /r "src" %%f in (*.java *.properties) do (
    echo ================================================================================ >> "%OUTPUT_FILE%"
    echo FILE: %%f >> "%OUTPUT_FILE%"
    echo ================================================================================ >> "%OUTPUT_FILE%"
    type "%%f" >> "%OUTPUT_FILE%"
    echo. >> "%OUTPUT_FILE%"
    echo. >> "%OUTPUT_FILE%"
)

echo Finished! Your code is ready in %OUTPUT_FILE%.
pause
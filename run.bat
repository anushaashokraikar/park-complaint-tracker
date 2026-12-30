@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

if not exist data mkdir data

if not exist libs (
    echo Downloading Apache POI dependencies with Maven...
    call mvn dependency:copy-dependencies -DoutputDirectory=libs
    if errorlevel 1 (
        echo Failed to download dependencies. Please check Maven and internet connectivity.
        pause
        exit /b 1
    )
)

if not exist out mkdir out
if exist sources.txt del sources.txt
for /r src %%F in (*.java) do (
    set "SRC_PATH=%%F"
    echo "!SRC_PATH:\=/!" >> sources.txt
)

echo Compiling Java source files...
javac -encoding UTF-8 -d out -classpath "out;libs\*" @sources.txt
set "BUILD_ERR=%errorlevel%"
if exist sources.txt del sources.txt

if not "%BUILD_ERR%"=="0" (
    echo.
    echo *** COMPILATION FAILED ***
    pause
    exit /b 1
)

echo Launching Public Park ^& Garden Maintenance Complaint Tracker...
java -classpath "out;libs\*" src.Main
endlocal

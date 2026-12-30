@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

if not exist data mkdir data

if not exist libs\javalin-6.3.0.jar (
    echo Downloading Javalin and Apache POI dependencies with Maven...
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

echo Opening browser at http://localhost:8080 ...
start "" http://localhost:8080

echo Starting GreenSpace Park Care (Javalin Web Server)...
java -classpath "out;libs\*" src.web.WebMain
endlocal

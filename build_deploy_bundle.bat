@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

if not exist libs (
    echo Downloading dependencies with Maven...
    call mvn dependency:copy-dependencies -DoutputDirectory=libs
    if errorlevel 1 (
        echo Failed to download dependencies.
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

echo Compiling Desktop + Web sources...
javac -encoding UTF-8 -d out -classpath "out;libs\*" @sources.txt
set "BUILD_ERR=%errorlevel%"
if exist sources.txt del sources.txt
if not "%BUILD_ERR%"=="0" (
    echo Compilation failed.
    pause
    exit /b 1
)

set "DEST=deploy\ParkComplaintTracker"
if exist "%DEST%" rmdir /s /q "%DEST%"
mkdir "%DEST%\out"
mkdir "%DEST%\libs"
mkdir "%DEST%\data\images"

xcopy /e /i /q out "%DEST%\out" > nul
xcopy /e /i /q libs "%DEST%\libs" > nul
if exist data\park_tracker.xlsx copy /y data\park_tracker.xlsx "%DEST%\data\" > nul
if exist data\images\* xcopy /e /i /q data\images "%DEST%\data\images" > nul

(
echo @echo off
echo cd /d "%%~dp0"
echo start "" http://localhost:8080
echo java -classpath "out;libs\*" src.web.WebMain
) > "%DEST%\start_web.bat"

(
echo @echo off
echo cd /d "%%~dp0"
echo java -classpath "out;libs\*" src.Main
) > "%DEST%\start_desktop.bat"

echo.
echo ============================================================
echo   Deployment bundle created at: %DEST%
echo   You can ZIP and copy that folder to any Windows PC with Java!
echo   - Run start_web.bat     for the Web Application
echo   - Run start_desktop.bat for the Desktop Swing Application
echo ============================================================
pause
endlocal

@echo off
setlocal
cd /d "%~dp0"
set "target=%~1"
if not defined target set "target=1.21.1-fabric"
if not exist "versions\%target%\gradle.properties" (
    echo Unknown Candlelit target: %target%
    exit /b 2
)
call gradlew.bat :%target%:runClient --console=plain
exit /b %ERRORLEVEL%

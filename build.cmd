@echo off
setlocal
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0build-java17.ps1" %*
exit /b %ERRORLEVEL%

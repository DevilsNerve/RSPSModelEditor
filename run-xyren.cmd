@echo off
setlocal
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0run-xyren.ps1"
set "EXITCODE=%ERRORLEVEL%"
echo.
echo The editor has exited. This window will remain open so you can copy the log.
echo Press any key only when you are finished reviewing it.
pause
exit /b %EXITCODE%

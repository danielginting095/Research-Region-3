@echo off
title Hapus Research Agronomy Region 3
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0app\aplikasi.ps1" -Mode hapus
echo.
pause

@echo off
setlocal
title Los Colgantes 1.6.0 - Aplicador automatico
cd /d "%~dp0"
echo ================================================
echo       LOS COLGANTES 1.6.0 - PARCHE AUTOMATICO
echo ================================================
echo.
where powershell.exe >nul 2>nul
if errorlevel 1 (
  echo ERROR: Windows PowerShell no esta disponible.
  pause
  exit /b 1
)
if not exist "%~dp0PATCH_1.6.0\ApplyPatch.ps1" (
  echo ERROR: Falta PATCH_1.6.0\ApplyPatch.ps1.
  echo Extrae el ZIP completo del repositorio, no solamente este BAT.
  pause
  exit /b 1
)
powershell.exe -NoLogo -NoProfile -ExecutionPolicy Bypass -File "%~dp0PATCH_1.6.0\ApplyPatch.ps1" -BaseDir "%~dp0"
if errorlevel 1 (
  echo.
  echo El parche no pudo completarse. No se borro el proyecto original.
  pause
  exit /b 1
)
echo.
echo LISTO. Ya podes entrar a la carpeta Los_Colgantes_1.6.0 y ejecutar build.bat.
pause
exit /b 0

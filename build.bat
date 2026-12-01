@echo off
setlocal
cd /d "%~dp0"

echo ==============================================
echo   LOS COLGANTES - Forge 1.20.1 - Build 1.6.0
echo ==============================================
echo.

where java >nul 2>nul
if errorlevel 1 (
  echo ERROR: No se encontro Java. Instala JDK 17 de 64 bits.
  pause
  exit /b 1
)
where javac >nul 2>nul
if errorlevel 1 (
  echo ERROR: No se encontro javac. Necesitas instalar un JDK 17, no solo Java Runtime.
  pause
  exit /b 1
)

powershell -NoProfile -ExecutionPolicy Bypass -Command "$v = (java -version 2>&1 | Select-Object -First 1).ToString(); if ($v -notmatch '17') { Write-Host 'Se necesita JDK 17. Version detectada:' $v; exit 1 }; $c = (javac -version 2>&1 | Select-Object -First 1).ToString(); if ($c -notmatch '17') { Write-Host 'Se necesita javac 17. Version detectada:' $c; exit 1 }"
if errorlevel 1 (
  echo Instala JDK 17 de 64 bits y asegurate de que java y javac sean de esa version.
  pause
  exit /b 1
)

set "TOOLS=%~dp0.tools"
set "GRADLE_HOME=%TOOLS%\gradle-8.8"
set "GRADLE_ZIP=%TOOLS%\gradle-8.8-bin.zip"
if not exist "%GRADLE_HOME%\bin\gradle.bat" (
  if not exist "%TOOLS%" mkdir "%TOOLS%"
  echo Descargando Gradle 8.8 para la primera compilacion...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-8.8-bin.zip' -OutFile '%GRADLE_ZIP%'"
  if errorlevel 1 (
    echo ERROR: No se pudo descargar Gradle. Revisa tu conexion a internet.
    pause
    exit /b 1
  )
  powershell -NoProfile -ExecutionPolicy Bypass -Command "Expand-Archive -LiteralPath '%GRADLE_ZIP%' -DestinationPath '%TOOLS%' -Force"
  if errorlevel 1 (
    echo ERROR: No se pudo extraer Gradle.
    pause
    exit /b 1
  )
)

echo.
echo Compilando... El registro completo se guardara en compilacion.log.
call "%GRADLE_HOME%\bin\gradle.bat" clean build --no-daemon --console=plain > "%~dp0compilacion.log" 2>&1
set "BUILD_EXIT=%ERRORLEVEL%"
echo.
echo ==============================================
echo   REGISTRO DE COMPILACION
echo ==============================================
type "%~dp0compilacion.log"
echo.
if not "%BUILD_EXIT%"=="0" (
  echo ERROR: La compilacion fallo. Envia el archivo compilacion.log para revisar el siguiente error.
  pause
  exit /b %BUILD_EXIT%
)

echo COMPILACION COMPLETADA.
echo JAR: %~dp0build\libs\colgantes-1.6.0.jar
echo.
pause
exit /b 0

@echo off
REM Script para ejecutar la aplicación Apache Shiro

echo ========================================
echo   APLICACION CRUD CON APACHE SHIRO
echo   UPTC - Software II
echo ========================================
echo.

REM Verificar si existe Maven
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Maven no esta instalado o no esta en el PATH
    echo Por favor instale Maven desde https://maven.apache.org/
    pause
    exit /b 1
)

REM Verificar si existe Java
where java >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Java no esta instalado o no esta en el PATH
    echo Por favor instale Java JDK 17 o superior
    pause
    exit /b 1
)

echo Verificando Java...
java -version
echo.

echo Compilando proyecto...
call mvn clean compile
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Fallo la compilacion
    pause
    exit /b 1
)

echo.
echo ========================================
echo   Iniciando aplicacion...
echo ========================================
echo.

REM Ejecutar la aplicación
call mvn exec:java -Dexec.mainClass="com.uptc.software2.ShiroApplication"

pause

# Script PowerShell para ejecutar la aplicación Apache Shiro

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  APLICACION CRUD CON APACHE SHIRO" -ForegroundColor Cyan
Write-Host "  UPTC - Software II" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Verificar si existe Maven
$mavenCmd = Get-Command mvn -ErrorAction SilentlyContinue
if (-not $mavenCmd) {
    Write-Host "ERROR: Maven no esta instalado o no esta en el PATH" -ForegroundColor Red
    Write-Host "Por favor instale Maven desde https://maven.apache.org/" -ForegroundColor Yellow
    Read-Host "Presione Enter para salir"
    exit 1
}

# Verificar si existe Java
$javaCmd = Get-Command java -ErrorAction SilentlyContinue
if (-not $javaCmd) {
    Write-Host "ERROR: Java no esta instalado o no esta en el PATH" -ForegroundColor Red
    Write-Host "Por favor instale Java JDK 17 o superior" -ForegroundColor Yellow
    Read-Host "Presione Enter para salir"
    exit 1
}

Write-Host "Verificando Java..." -ForegroundColor Yellow
java -version
Write-Host ""

Write-Host "Compilando proyecto..." -ForegroundColor Yellow
mvn clean compile
if ($LASTEXITCODE -ne 0) {
    Write-Host "ERROR: Fallo la compilacion" -ForegroundColor Red
    Read-Host "Presione Enter para salir"
    exit 1
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "  Iniciando aplicacion..." -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""

# Ejecutar la aplicación (sin comillas en PowerShell)
mvn exec:java "-Dexec.mainClass=com.uptc.software2.ShiroApplication"

Read-Host "`nPresione Enter para salir"

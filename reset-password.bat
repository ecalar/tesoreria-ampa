@echo off
echo ============================================
echo  Resetear contrasena de admin a "admin"
echo ============================================
echo.
echo IMPORTANTE: La aplicacion debe estar DETENIDA.
pause

set H2_JAR=%~dp0target\dependency\h2-2.2.224.jar
if not exist "%H2_JAR%" (
    echo No se encuentra el H2 JAR en %H2_JAR%
    echo Ajusta la ruta manualmente.
    pause
    exit /b 1
)

set DB_URL=jdbc:h2:file:./data/ampa_db

java -cp "%H2_JAR%" org.h2.tools.Shell -url "%DB_URL%" -user sa -password "" -sql "UPDATE usuario SET password = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy' WHERE username = 'admin';"

echo.
echo Contrasena de admin reseteada a "admin".
pause
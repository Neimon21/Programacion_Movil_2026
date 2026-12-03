@echo off
title Smart-Travel Sync API (Puerto 8080)
cd /d "%~dp0"
if "%JAVA_HOME%"=="" set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.9.10-hotspot"
echo Iniciando Smart-Travel Sync API en http://localhost:8080 ...
echo Swagger UI: http://localhost:8080/swagger-ui.html
call mvnw.cmd spring-boot:run
pause

@echo off
cd /d "%~dp0backend"
echo Dang khoi dong Spring Boot voi PostgreSQL...
echo Neu mat khau PostgreSQL cua ban khong phai postgres, hay sua backend\src\main\resources\application.yml
mvn clean spring-boot:run
pause

@echo off
rem Duplo clique para iniciar. Precisa de Java 17+ e Node.js 22+ instalados.
cd /d "%~dp0"

echo Preparando a tela...
cd frontend
call npm install || goto erro
call npm run build || goto erro
cd ..\backend

echo.
echo Quando aparecer "Started SobrouApplication", abra http://localhost:8080
call mvnw.cmd -q spring-boot:run
pause
exit /b

:erro
echo Nao consegui preparar a tela. Veja a mensagem acima.
pause

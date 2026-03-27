@echo off
echo ========================
echo AI-Trip 后端一键启动脚本
echo ========================

set MAVEN_OPTS=-Xmx512m

echo.
echo [1/2] 编译项目...
cd /d "%~dp0"
call mvn clean package -DskipTests

if %ERRORLEVEL% NEQ 0 (
    echo 编译失败！
    pause
    exit /b 1
)

echo.
echo [2/2] 启动所有模块...
echo.
echo 启动 trip-common...
start "trip-common" cmd /k "cd /d "%~dp0trip-common" && mvn spring-boot:run"

timeout /t 3 /nobreak > nul

echo 启动 trip-user (8081)...
start "trip-user" cmd /k "cd /d "%~dp0trip-user" && mvn spring-boot:run -Dserver.port=8081"

timeout /t 3 /nobreak > nul

echo 启动 trip-hotel (8082)...
start "trip-hotel" cmd /k "cd /d "%~dp0trip-hotel" && mvn spring-boot:run -Dserver.port=8082"

timeout /t 3 /nobreak > nul

echo 启动 trip-scenic (8083)...
start "trip-scenic" cmd /k "cd /d "%~dp0trip-scenic" && mvn spring-boot:run -Dserver.port=8083"

timeout /t 3 /nobreak > nul

echo 启动 trip-order (8084)...
start "trip-order" cmd /k "cd /d "%~dp0trip-order" && mvn spring-boot:run -Dserver.port=8084"

timeout /t 3 /nobreak > nul

echo 启动 trip-search (8085)...
start "trip-search" cmd /k "cd /d "%~dp0trip-search" && mvn spring-boot:run -Dserver.port=8085"

timeout /t 3 /nobreak > nul

echo 启动 trip-merchant (8086)...
start "trip-merchant" cmd /k "cd /d "%~dp0trip-merchant" && mvn spring-boot:run -Dserver.port=8086"

timeout /t 3 /nobreak > nul

echo 启动 trip-chat (8087)...
start "trip-chat" cmd /k "cd /d "%~dp0trip-chat" && mvn spring-boot:run -Dserver.port=8087"

timeout /t 3 /nobreak > nul

echo 启动 trip-gateway (8080) - 网关入口...
start "trip-gateway" cmd /k "cd /d "%~dp0trip-gateway" && mvn spring-boot:run -Dserver.port=8080"

echo.
echo ========================
echo 所有模块已启动！
echo 网关入口: http://localhost:8080
echo ========================
echo.
pause

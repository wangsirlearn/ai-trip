Write-Host "========================================"
Write-Host "   AI-Trip Backend Startup Script"
Write-Host "========================================"
Write-Host ""

$baseDir = "C:\Users\21030\Desktop\New folder (2)\ai-trip\ai-trip-java"

Write-Host "Starting trip-common..."
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$baseDir\trip-common'; mvn spring-boot:run" -WindowStyle Normal

Start-Sleep -Seconds 3

Write-Host "Starting trip-user (8081)..."
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$baseDir\trip-user'; mvn spring-boot:run -Dserver.port=8081" -WindowStyle Normal

Start-Sleep -Seconds 3

Write-Host "Starting trip-hotel (8082)..."
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$baseDir\trip-hotel'; mvn spring-boot:run -Dserver.port=8082" -WindowStyle Normal

Start-Sleep -Seconds 3

Write-Host "Starting trip-scenic (8083)..."
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$baseDir\trip-scenic'; mvn spring-boot:run -Dserver.port=8083" -WindowStyle Normal

Start-Sleep -Seconds 3

Write-Host "Starting trip-order (8084)..."
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$baseDir\trip-order'; mvn spring-boot:run -Dserver.port=8084" -WindowStyle Normal

Start-Sleep -Seconds 3

Write-Host "Starting trip-search (8085)..."
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$baseDir\trip-search'; mvn spring-boot:run -Dserver.port=8085" -WindowStyle Normal

Start-Sleep -Seconds 3

Write-Host "Starting trip-merchant (8086)..."
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$baseDir\trip-merchant'; mvn spring-boot:run -Dserver.port=8086" -WindowStyle Normal

Start-Sleep -Seconds 3

Write-Host "Starting trip-chat (8087)..."
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$baseDir\trip-chat'; mvn spring-boot:run -Dserver.port=8087" -WindowStyle Normal

Start-Sleep -Seconds 3

Write-Host "Starting trip-gateway (8080) - Gateway Entry..."
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$baseDir\trip-gateway'; mvn spring-boot:run -Dserver.port=8080" -WindowStyle Normal

Write-Host ""
Write-Host "========================================"
Write-Host "All modules started!"
Write-Host "Gateway: http://localhost:8080"
Write-Host "========================================"

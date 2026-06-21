# build.ps1
lein deps
lein uberjar
Write-Host "Сборка завершена!"
Write-Host ""
Write-Host "Запуск сервера: java -jar target\url-shortener-0.1.0-SNAPSHOT-standalone.jar server 8080"
Write-Host "Запуск клиента: java -jar target\url-shortener-0.1.0-SNAPSHOT-standalone.jar"
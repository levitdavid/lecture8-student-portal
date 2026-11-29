#!/bin/bash
# Запуск приложения (остановить: Ctrl+C или закрыть окно)
cd "$(dirname "$0")"
mkdir -p logs
export JAVA_HOME=$(/usr/libexec/java_home -v 25)
chmod +x mvnw
PORT=8080
if lsof -iTCP:$PORT -sTCP:LISTEN >/dev/null 2>&1; then PORT=8088; fi
export SERVER_PORT=$PORT
echo "Приложение будет доступно на http://localhost:$PORT"
./mvnw -B -DskipTests spring-boot:run 2>&1 | tee logs/run_app.log

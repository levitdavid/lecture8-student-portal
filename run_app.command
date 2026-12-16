#!/bin/bash
cd "$(dirname "$0")"
mkdir -p logs
export JAVA_HOME=$(/usr/libexec/java_home -v 25)
chmod +x mvnw
echo "http://localhost:8088  (Swagger: http://localhost:8088/swagger-ui.html)"
./mvnw -B -DskipTests spring-boot:run 2>&1 | tee logs/run_app.log

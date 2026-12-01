FROM maven:3.9-eclipse-temurin-21

WORKDIR /app

COPY pom.xml ./
COPY src ./src
COPY config ./config

EXPOSE 8080

ENTRYPOINT ["sh", "-ec", "mvn --batch-mode --no-transfer-progress -Dmaven.test.skip=true clean package && exec java -jar target/task-manager.jar"]

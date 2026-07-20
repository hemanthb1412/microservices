# NOTE: build this image from the REPOSITORY ROOT as build context
# (docker compose does this via `context: .`), because message-producer
# depends on the local `commonDto` library which lives in a sibling folder.

# Stage 1: Build
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Build & install the shared commonDto library into the local Maven repo first
COPY commonDto/pom.xml commonDto/pom.xml
COPY commonDto/src commonDto/src
RUN mvn -f commonDto/pom.xml clean install -DskipTests -B

# Build the service
COPY message-producer/pom.xml message-producer/pom.xml
RUN mvn -f message-producer/pom.xml dependency:go-offline -B
COPY message-producer/src message-producer/src
RUN mvn -f message-producer/pom.xml clean package -DskipTests

# Stage 2: Run
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/message-producer/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]

# commonDto is a SHARED LIBRARY (plain JAR), not a runnable service.
# It has no Spring Boot main class, so it is never started as a container.
# It is compiled and installed into the local Maven repo INSIDE the
# message-producer and message-consumer image builds (see their Dockerfiles).
#
# This Dockerfile exists only to let you build/verify the library on its own:
#   docker build -t commondto ./commonDto
# The resulting image simply holds the installed artifact; do not `run` it.

FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean install -DskipTests -B

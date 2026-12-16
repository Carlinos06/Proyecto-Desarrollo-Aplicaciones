# syntax=docker/dockerfile:1

# Build multi-modulo. El modulo a empaquetar se pasa como argumento de build.
FROM maven:3.9.9-eclipse-temurin-21 AS build
ARG MODULE
WORKDIR /workspace
COPY . .
RUN mvn -B -DskipTests -pl "${MODULE}" -am package

FROM eclipse-temurin:21-jre-alpine
ARG MODULE
ARG PORT=8080
WORKDIR /app
RUN addgroup -S corp && adduser -S corp -G corp
COPY --from=build /workspace/${MODULE}/target/${MODULE}-1.0.0.jar /app/app.jar
RUN chown -R corp:corp /app
USER corp
EXPOSE ${PORT}
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]

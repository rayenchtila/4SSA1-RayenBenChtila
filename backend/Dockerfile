# Image runtime only: the JAR is built by Maven (Jenkins stage "Génération du JAR")
FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="Rayen Ben Chtila - 4SSA1"

WORKDIR /app

# Run as a non-root user
RUN addgroup -S spring && adduser -S spring -G spring

COPY target/*.jar app.jar
RUN chown spring:spring app.jar
USER spring

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]

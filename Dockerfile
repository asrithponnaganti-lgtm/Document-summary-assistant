# Multi-stage Dockerfile for Document Summary Assistant

# Stage 1: Build stage with Maven & Eclipse Temurin JDK 21
FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /workspace

# Copy pom.xml and download dependencies
COPY pom.xml .
# If maven wrapper exists or install maven
RUN apt-get update && apt-get install -y maven && mvn dependency:go-offline -B || true

# Copy source code and package application
COPY src src
RUN mvn clean package -DskipTests

# Stage 2: Minimal Production JRE Image
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Add non-root application user for container security
RUN groupadd -r appgroup && useradd -r -g appgroup appuser

# Copy executable jar from build stage
COPY --from=build /workspace/target/*.jar app.jar

# Configuration environment variables
ENV SERVER_PORT=8080
ENV SPRING_PROFILES_ACTIVE=prod
ENV GEMINI_MODEL=gemini-2.5-flash

EXPOSE 8080
USER appuser

ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]

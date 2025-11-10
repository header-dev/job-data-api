# Multi-stage build
FROM gradle:8.11-jdk17 AS build

WORKDIR /app

# Copy gradle files
COPY build.gradle settings.gradle ./
COPY gradle ./gradle

# Copy source code
COPY src ./src

# Build application
RUN gradle clean build -x test --no-daemon

# Runtime stage
FROM openjdk:17-jdk-slim

WORKDIR /app

# Copy built artifact from build stage
COPY --from=build /app/build/libs/*.jar app.jar

# Copy data file
COPY src/main/resources/salary_survey.json /app/salary_survey.json

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]

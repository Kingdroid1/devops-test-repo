# Use official Gradle image to build the app
FROM gradle:8.5-jdk17 AS builder

# Set working directory
WORKDIR /app

# Copy everything
COPY . .

# Build the application (skip tests for faster builds)
RUN gradle build -x test

# Use lightweight JRE image for runtime
FROM eclipse-temurin:17-jre

WORKDIR /app

# Copy built JAR from builder stage
COPY --from=builder /app/build/libs/*.jar app.jar

# Expose port (Spring Boot default)
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
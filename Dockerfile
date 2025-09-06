# Multi-stage build for SynergySphere
FROM openjdk:21-jdk-slim as backend-builder

# Set working directory
WORKDIR /app

# Copy Maven files
COPY pom.xml .
COPY synergysphere-domain/pom.xml synergysphere-domain/
COPY synergysphere-application/pom.xml synergysphere-application/
COPY synergysphere-infrastructure/pom.xml synergysphere-infrastructure/
COPY synergysphere-interface/pom.xml synergysphere-interface/
COPY synergysphere-main/pom.xml synergysphere-main/

# Download dependencies
RUN apt-get update && apt-get install -y maven
RUN mvn dependency:go-offline -B

# Copy source code
COPY synergysphere-domain/src synergysphere-domain/src
COPY synergysphere-application/src synergysphere-application/src
COPY synergysphere-infrastructure/src synergysphere-infrastructure/src
COPY synergysphere-interface/src synergysphere-interface/src
COPY synergysphere-main/src synergysphere-main/src

# Build the application
RUN mvn clean package -DskipTests

# Frontend build stage
FROM node:18-alpine as frontend-builder

WORKDIR /app/frontend

# Copy package files
COPY frontend/package*.json ./

# Install dependencies
RUN npm ci

# Copy frontend source
COPY frontend/ .

# Build frontend
RUN npm run build

# Production stage
FROM openjdk:21-jdk-slim

# Install curl for health checks
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

# Create app user
RUN groupadd -r appuser && useradd -r -g appuser appuser

# Set working directory
WORKDIR /app

# Copy JAR from backend builder
COPY --from=backend-builder /app/synergysphere-main/target/synergysphere-main-*.jar app.jar

# Copy frontend build from frontend builder
COPY --from=frontend-builder /app/frontend/dist /app/static

# Change ownership
RUN chown -R appuser:appuser /app

# Switch to non-root user
USER appuser

# Expose port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
  CMD curl -f http://localhost:8080/api/health || exit 1

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]

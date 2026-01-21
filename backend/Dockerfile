# Multi-stage Dockerfile for Multi-Context File Upload API
# Stage 1: Build stage
FROM openjdk:17-jdk-slim AS builder

# Set working directory
WORKDIR /app

# Copy Maven wrapper and pom.xml
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# Make Maven wrapper executable
RUN chmod +x ./mvnw

# Download dependencies (this layer will be cached if pom.xml doesn't change)
RUN ./mvnw dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the application
RUN ./mvnw clean package -DskipTests

# Stage 2: Runtime stage
FROM openjdk:17-jre-slim AS runtime

# Install additional packages for security and monitoring
RUN apt-get update && apt-get install -y \
    curl \
    netcat-openbsd \
    && rm -rf /var/lib/apt/lists/*

# Create application user for security
RUN groupadd -r appuser && useradd -r -g appuser appuser

# Set working directory
WORKDIR /app

# Create directories for file storage with proper permissions
RUN mkdir -p /var/lib/fileupload/payments \
    && mkdir -p /var/lib/fileupload/beneficiaries \
    && mkdir -p /var/lib/fileupload/temp \
    && mkdir -p /var/lib/fileupload/quarantine \
    && mkdir -p /var/log/fileupload \
    && chown -R appuser:appuser /var/lib/fileupload \
    && chown -R appuser:appuser /var/log/fileupload

# Copy the built JAR from builder stage
COPY --from=builder /app/target/*.jar app.jar

# Copy health check script
COPY docker/healthcheck.sh /usr/local/bin/healthcheck.sh
RUN chmod +x /usr/local/bin/healthcheck.sh

# Change ownership of application files
RUN chown -R appuser:appuser /app

# Switch to non-root user
USER appuser

# Expose port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD /usr/local/bin/healthcheck.sh

# JVM options for production
ENV JAVA_OPTS="-Xms512m -Xmx1024m -XX:+UseG1GC -XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -Djava.security.egd=file:/dev/./urandom"

# Run the application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

# Labels for metadata
LABEL maintainer="File Upload Team <fileupload-team@bank.com>" \
      version="1.0.0" \
      description="Multi-Context File Upload API for Banking Platform" \
      org.opencontainers.image.source="https://github.com/bank/file-upload-api" \
      org.opencontainers.image.documentation="https://github.com/bank/file-upload-api/blob/main/README.md" \
      org.opencontainers.image.licenses="Proprietary"
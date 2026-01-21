# Multi-Context File Upload API

A secure, scalable file upload API for banking platforms that supports context-specific document workflows for payments and beneficiaries. Built with Spring Boot, PostgreSQL, and comprehensive security features.

## 🚀 Features

- **Context-Specific Upload Handling**: Separate validation rules and processing workflows for payment and beneficiary documents
- **Comprehensive Security**: JWT authentication, role-based authorization, virus scanning, and audit logging
- **File Management**: Upload, download, delete operations with metadata tracking
- **Processing Pipeline**: Asynchronous virus scanning and document verification workflows
- **Audit Trail**: Complete audit logging for compliance and monitoring
- **RESTful API**: OpenAPI 3.0 specification with Swagger UI documentation
- **Production Ready**: Health checks, metrics, monitoring, and containerization support

## 📋 Table of Contents

- [Quick Start](#quick-start)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Configuration](#configuration)
- [Running the Application](#running-the-application)
- [API Documentation](#api-documentation)
- [Testing](#testing)
- [Docker Deployment](#docker-deployment)
- [Monitoring](#monitoring)
- [Security](#security)
- [Troubleshooting](#troubleshooting)
- [Contributing](#contributing)

## 🚀 Quick Start

### Using Docker Compose (Recommended)

```bash
# Clone the repository
git clone <repository-url>
cd backend

# Start all services
docker-compose up -d

# Check service status
docker-compose ps

# View logs
docker-compose logs -f fileupload-api
```

The API will be available at `http://localhost:8080/api/v1`

### Local Development

```bash
# Start PostgreSQL database
docker run -d --name postgres \
  -e POSTGRES_DB=fileupload \
  -e POSTGRES_USER=fileupload \
  -e POSTGRES_PASSWORD=fileupload \
  -p 5432:5432 postgres:15

# Run the application
./mvnw spring-boot:run
```

## 📦 Prerequisites

- **Java 17+** (OpenJDK recommended)
- **Maven 3.8+**
- **PostgreSQL 12+**
- **Docker & Docker Compose** (for containerized deployment)
- **Git**

### System Requirements

- **Memory**: Minimum 2GB RAM (4GB recommended)
- **Storage**: 10GB free space for file uploads
- **Network**: Outbound internet access for dependencies

## 🛠 Installation

### 1. Clone Repository

```bash
git clone <repository-url>
cd backend
```

### 2. Database Setup

#### Option A: Using Docker

```bash
docker run -d --name fileupload-postgres \
  -e POSTGRES_DB=fileupload \
  -e POSTGRES_USER=fileupload \
  -e POSTGRES_PASSWORD=fileupload \
  -p 5432:5432 \
  postgres:15
```

#### Option B: Local PostgreSQL

```sql
CREATE DATABASE fileupload;
CREATE USER fileupload WITH PASSWORD 'fileupload';
GRANT ALL PRIVILEGES ON DATABASE fileupload TO fileupload;
```

### 3. Build Application

```bash
# Clean and build
./mvnw clean package

# Skip tests for faster build
./mvnw clean package -DskipTests
```

## ⚙️ Configuration

### Environment Variables

Copy the example environment file and customize:

```bash
cp .env.example .env
```

Key configuration options:

```bash
# Database
DATABASE_URL=jdbc:postgresql://localhost:5432/fileupload
DATABASE_USERNAME=fileupload
DATABASE_PASSWORD=fileupload

# File Storage
FILE_STORAGE_PATH=/var/lib/fileupload
PAYMENT_MAX_FILE_SIZE=25MB
BENEFICIARY_MAX_FILE_SIZE=10MB

# Security
JWT_SECRET=your-secret-key-here
CORS_ALLOWED_ORIGINS=http://localhost:3000

# Features
VIRUS_SCAN_ENABLED=true
AUDIT_ENABLED=true
```

### Application Profiles

- **dev**: Development profile with debug logging
- **test**: Testing profile with H2 in-memory database
- **prod**: Production profile with optimized settings

```bash
# Set active profile
export SPRING_PROFILES_ACTIVE=dev
```

## 🏃 Running the Application

### Development Mode

```bash
# Run with Maven
./mvnw spring-boot:run

# Run with specific profile
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# Run with custom JVM options
JAVA_OPTS="-Xmx1024m" ./mvnw spring-boot:run
```

### Production Mode

```bash
# Build JAR
./mvnw clean package

# Run JAR
java -jar target/multi-context-file-upload-1.0.0.jar

# Run with production profile
java -jar -Dspring.profiles.active=prod target/multi-context-file-upload-1.0.0.jar
```

### Health Check

Verify the application is running:

```bash
# Health endpoint
curl http://localhost:8080/actuator/health

# Application info
curl http://localhost:8080/actuator/info
```

## 📚 API Documentation

### Swagger UI

Access interactive API documentation:

```
http://localhost:8080/swagger-ui.html
```

### OpenAPI Specification

Download the OpenAPI spec:

```bash
curl http://localhost:8080/api-docs > openapi.json
```

### Authentication

The API uses JWT Bearer token authentication:

```bash
# Example request with authentication
curl -H "Authorization: Bearer <your-jwt-token>" \
     http://localhost:8080/api/v1/uploads/config/payment
```

### Example Requests

#### Upload Payment Document

```bash
curl -X POST \
  http://localhost:8080/api/v1/uploads/payment/123e4567-e89b-12d3-a456-426614174000/documents \
  -H "Authorization: Bearer <token>" \
  -F "file=@invoice.pdf" \
  -F "documentType=invoice" \
  -F "description=Monthly invoice"
```

#### Get Upload Configuration

```bash
curl -H "Authorization: Bearer <token>" \
     http://localhost:8080/api/v1/uploads/config/payment
```

#### Download Document

```bash
curl -H "Authorization: Bearer <token>" \
     http://localhost:8080/api/v1/uploads/123e4567-e89b-12d3-a456-426614174000 \
     -o downloaded-file.pdf
```

## 🧪 Testing

### Unit Tests

```bash
# Run all tests
./mvnw test

# Run specific test class
./mvnw test -Dtest=FileUploadServiceTest

# Run tests with coverage
./mvnw test jacoco:report
```

### Integration Tests

```bash
# Run integration tests
./mvnw verify

# Run with test profile
./mvnw verify -Dspring.profiles.active=test
```

### Test Coverage

View coverage report:

```bash
open target/site/jacoco/index.html
```

### API Testing

Use the provided Postman collection:

```bash
# Import collection
postman import api-tests/Multi-Context-File-Upload.postman_collection.json
```

## 🐳 Docker Deployment

### Build Docker Image

```bash
# Build image
docker build -t multi-context-file-upload:latest .

# Build with specific tag
docker build -t multi-context-file-upload:1.0.0 .
```

### Run with Docker Compose

```bash
# Start all services
docker-compose up -d

# Start with monitoring stack
docker-compose --profile monitoring up -d

# Start with reverse proxy
docker-compose --profile proxy up -d

# View logs
docker-compose logs -f fileupload-api

# Stop services
docker-compose down
```

### Production Deployment

```bash
# Production compose file
docker-compose -f docker-compose.prod.yml up -d

# Scale application
docker-compose up -d --scale fileupload-api=3
```

### Environment-Specific Deployment

```bash
# Staging environment
docker-compose -f docker-compose.yml -f docker-compose.staging.yml up -d

# Production environment
docker-compose -f docker-compose.yml -f docker-compose.prod.yml up -d
```

## 📊 Monitoring

### Health Checks

```bash
# Application health
curl http://localhost:8080/actuator/health

# Detailed health (requires authentication)
curl -H "Authorization: Bearer <token>" \
     http://localhost:8080/actuator/health
```

### Metrics

```bash
# Prometheus metrics
curl http://localhost:8080/actuator/prometheus

# Application metrics
curl http://localhost:8080/actuator/metrics
```

### Logging

```bash
# View application logs
tail -f /var/log/fileupload/application.log

# Docker logs
docker-compose logs -f fileupload-api

# Change log level at runtime
curl -X POST \
  http://localhost:8080/actuator/loggers/com.bank.fileupload \
  -H "Content-Type: application/json" \
  -d '{"configuredLevel": "DEBUG"}'
```

### Grafana Dashboard

Access monitoring dashboard (when using monitoring profile):

```
http://localhost:3000
Username: admin
Password: admin
```

## 🔒 Security

### Authentication

The API uses JWT Bearer tokens. Default users for development:

- **admin/admin123** (ADMIN, USER roles)
- **user/user123** (USER role)
- **auditor/auditor123** (AUDITOR role)

### File Security

- **Virus Scanning**: Configurable virus scanning for uploaded files
- **File Type Validation**: MIME type and extension validation
- **Size Limits**: Context-specific file size restrictions
- **Encryption**: Optional file encryption at rest

### Network Security

- **CORS**: Configurable CORS policies
- **HTTPS**: SSL/TLS support (configure certificates)
- **Rate Limiting**: Built-in rate limiting capabilities

### Audit Logging

All file operations are logged for compliance:

```bash
# View audit logs
curl -H "Authorization: Bearer <admin-token>" \
     "http://localhost:8080/api/v1/uploads/audit?page=0&size=20"
```

## 🔧 Troubleshooting

### Common Issues

#### Database Connection Issues

```bash
# Check database connectivity
psql -h localhost -U fileupload -d fileupload

# Verify database configuration
echo $DATABASE_URL
```

#### File Upload Issues

```bash
# Check file permissions
ls -la /var/lib/fileupload/

# Check disk space
df -h /var/lib/fileupload/

# Check file size limits
curl http://localhost:8080/api/v1/uploads/config/payment
```

#### Memory Issues

```bash
# Check JVM memory usage
jps -v

# Monitor heap usage
jstat -gc <pid>

# Generate heap dump
jmap -dump:format=b,file=heapdump.hprof <pid>
```

### Debug Mode

```bash
# Enable debug logging
export LOG_LEVEL=DEBUG

# Run with debug profile
./mvnw spring-boot:run -Dspring-boot.run.profiles=debug
```

### Log Analysis

```bash
# Search for errors
grep -i error /var/log/fileupload/application.log

# Monitor real-time logs
tail -f /var/log/fileupload/application.log | grep -i upload
```

## 📈 Performance Tuning

### JVM Tuning

```bash
# Production JVM options
JAVA_OPTS="-Xms1024m -Xmx2048m -XX:+UseG1GC -XX:+UseContainerSupport"
```

### Database Tuning

```bash
# Connection pool settings
DB_POOL_SIZE=20
DB_POOL_MIN_IDLE=5
DB_CONNECTION_TIMEOUT=30000
```

### File Storage Optimization

```bash
# Enable file compression
FEATURE_FILE_COMPRESSION=true

# Configure cleanup schedule
FILE_CLEANUP_SCHEDULE=0 2 * * *
```

## 🚀 Deployment Guide

### Pre-deployment Checklist

- [ ] Database migrations applied
- [ ] Environment variables configured
- [ ] SSL certificates installed
- [ ] File storage directories created
- [ ] Monitoring configured
- [ ] Backup strategy implemented
- [ ] Security scanning completed

### Rolling Deployment

```bash
# Blue-green deployment
docker-compose -f docker-compose.blue.yml up -d
# Test blue environment
docker-compose -f docker-compose.green.yml up -d
# Switch traffic to green
```

### Rollback Procedure

```bash
# Rollback to previous version
docker-compose down
docker-compose up -d --scale fileupload-api=0
docker tag multi-context-file-upload:previous multi-context-file-upload:latest
docker-compose up -d
```

## 🤝 Contributing

### Development Setup

1. Fork the repository
2. Create a feature branch
3. Make changes with tests
4. Run quality checks
5. Submit pull request

### Code Quality

```bash
# Run checkstyle
./mvnw checkstyle:check

# Run spotbugs
./mvnw spotbugs:check

# Run all quality checks
./mvnw verify
```

### Commit Guidelines

- Use conventional commit format
- Include tests for new features
- Update documentation
- Follow code style guidelines

## 📄 License

This project is proprietary software. All rights reserved.

## 📞 Support

For support and questions:

- **Email**: fileupload-team@bank.com
- **Documentation**: [Internal Wiki](wiki-url)
- **Issue Tracker**: [Internal JIRA](jira-url)

---

**Version**: 1.0.0  
**Last Updated**: January 2024  
**Maintainer**: File Upload Team
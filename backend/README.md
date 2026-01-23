# Banking System API - Standardized Message Communication

A comprehensive Spring Boot banking API that implements standardized JSON-based data exchange with consistent message structures for authentication, user management, and financial operations.

## Features

- **Standardized Message Responses**: Consistent JSON response format across all API endpoints
- **Multiple Operation Type Support**: Authentication, authorization, validation, operation confirmations, and entity state messages
- **JWT Authentication**: Secure token-based authentication with refresh token support
- **User Management**: Complete CRUD operations for user management with role-based access control
- **PostgreSQL Integration**: Robust database layer with JPA/Hibernate
- **Comprehensive Error Handling**: Global exception handling with standardized error responses
- **API Documentation**: OpenAPI/Swagger documentation with interactive UI
- **Health Monitoring**: Actuator endpoints for health checks and metrics
- **Docker Support**: Containerized deployment with Docker Compose
- **Security**: CORS configuration, input validation, and SQL injection protection

## Technology Stack

- **Language**: Java 17
- **Framework**: Spring Boot 3.2.0
- **Database**: PostgreSQL 15
- **Security**: Spring Security with JWT
- **Documentation**: OpenAPI 3 (Swagger)
- **Build Tool**: Maven
- **Containerization**: Docker & Docker Compose
- **Testing**: JUnit 5, Testcontainers

## Quick Start

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- Docker and Docker Compose
- PostgreSQL 15+ (if running locally)

### Running with Docker Compose (Recommended)

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd backend
   ```

2. **Start the application**
   ```bash
   docker-compose up -d
   ```

3. **Verify the application is running**
   ```bash
   curl http://localhost:8080/api/v1/actuator/health
   ```

4. **Access the API documentation**
   - Swagger UI: http://localhost:8080/api/v1/swagger-ui.html
   - OpenAPI JSON: http://localhost:8080/api/v1/api-docs

### Running Locally

1. **Set up PostgreSQL database**
   ```sql
   CREATE DATABASE banking_db;
   CREATE USER banking_user WITH PASSWORD 'banking_password';
   GRANT ALL PRIVILEGES ON DATABASE banking_db TO banking_user;
   ```

2. **Configure environment variables**
   ```bash
   cp .env.example .env
   # Edit .env with your database configuration
   ```

3. **Run the application**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

## API Endpoints

### Authentication

- `POST /api/v1/auth/login` - User login
- `POST /api/v1/auth/logout` - User logout
- `POST /api/v1/auth/refresh` - Refresh JWT token

### User Management

- `GET /api/v1/users` - Get all users (paginated)
- `POST /api/v1/users` - Create new user
- `GET /api/v1/users/{userId}` - Get user by ID
- `PUT /api/v1/users/{userId}` - Update user
- `DELETE /api/v1/users/{userId}` - Delete user
- `GET /api/v1/users/search` - Search users

### Health & Monitoring

- `GET /api/v1/actuator/health` - Application health status
- `GET /api/v1/actuator/info` - Application information
- `GET /api/v1/actuator/metrics` - Application metrics
- `GET /api/v1/actuator/prometheus` - Prometheus metrics

## Message Response Structure

All API responses follow a standardized message structure:

```json
{
  "messageType": "AUTHENTICATION|AUTHORIZATION|VALIDATION|OPERATION_SUCCESS|ENTITY_STATE|SYSTEM_ERROR",
  "code": "SPECIFIC_CODE",
  "message": "Human-readable message",
  "timestamp": "2024-01-15T10:30:00.000Z",
  "traceId": "uuid-trace-id",
  "data": {},
  "details": {}
}
```

## Authentication

### Login Request
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

### Using JWT Token
```bash
curl -X GET http://localhost:8080/api/v1/users \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## Default Users

| Username | Password | Role  | Email |
|----------|----------|-------|-------|
| admin    | admin123 | ADMIN | admin@banking.com |
| testuser | user123  | USER  | test@banking.com |

## Testing

### Run Unit Tests
```bash
mvn test
```

### Run Integration Tests
```bash
mvn verify
```

### Run Specific Test Class
```bash
mvn test -Dtest=MessageTest
```

## Database Schema

The application uses PostgreSQL with the following main tables:

- `users` - User accounts and profile information
- `user_roles` - User role assignments

Migration scripts are located in `src/main/resources/db/migration/`.

## Configuration

### Environment Variables

Key configuration options (see `.env.example` for complete list):

- `DB_HOST`, `DB_PORT`, `DB_NAME` - Database connection
- `JWT_SECRET` - JWT signing secret (generate secure key for production)
- `JWT_EXPIRATION` - Token expiration time in milliseconds
- `CORS_ALLOWED_ORIGINS` - Allowed CORS origins
- `RATE_LIMIT_RPM` - Rate limiting requests per minute

### Application Properties

Main configuration is in `src/main/resources/application.properties`.

## Monitoring

### Health Checks
```bash
# Application health
curl http://localhost:8080/api/v1/actuator/health

# Database connectivity
curl http://localhost:8080/api/v1/actuator/health/db
```

### Metrics
```bash
# Application metrics
curl http://localhost:8080/api/v1/actuator/metrics

# Prometheus format
curl http://localhost:8080/api/v1/actuator/prometheus
```

### Grafana Dashboard

If using Docker Compose, Grafana is available at:
- URL: http://localhost:3000
- Username: admin
- Password: admin

## Security

### Authentication & Authorization

- JWT-based authentication
- Role-based access control (RBAC)
- Method-level security annotations
- Secure password encoding with BCrypt

### Input Validation

- Bean validation annotations
- Custom validation logic
- SQL injection prevention
- XSS protection

### CORS Configuration

- Configurable allowed origins
- Secure defaults for production
- Preflight request handling

## Development

### Code Structure

```
src/main/java/com/banking/
├── controllers/          # REST controllers
├── services/            # Business logic
├── repositories/        # Data access layer
├── entities/           # JPA entities
├── models/             # DTOs and models
├── security/           # Security configuration
├── config/             # Application configuration
└── exceptions/         # Exception handling
```

### Adding New Features

1. **Create Entity** (if needed)
2. **Create Repository** interface
3. **Implement Service** with business logic
4. **Create Controller** with endpoints
5. **Add Tests** for all layers
6. **Update Documentation**

### Code Style

- Follow Java naming conventions
- Use meaningful variable and method names
- Add JavaDoc comments for public APIs
- Keep methods focused and small
- Use dependency injection

## Deployment

### Production Deployment

1. **Build production image**
   ```bash
   docker build -t banking-api:latest .
   ```

2. **Run with production configuration**
   ```bash
   docker run -d \
     --name banking-api \
     -p 8080:8080 \
     -e DB_HOST=your-db-host \
     -e JWT_SECRET=your-secure-secret \
     banking-api:latest
   ```

### Environment-Specific Configuration

- **Development**: Use `application-dev.properties`
- **Staging**: Use `application-staging.properties`
- **Production**: Use `application-prod.properties`

## Troubleshooting

### Common Issues

1. **Database Connection Failed**
   - Check database is running
   - Verify connection parameters
   - Check network connectivity

2. **JWT Token Invalid**
   - Check token expiration
   - Verify JWT secret configuration
   - Ensure proper Authorization header format

3. **Permission Denied**
   - Check user roles and permissions
   - Verify authentication token
   - Review security configuration

### Logs

```bash
# View application logs
docker-compose logs -f banking-api

# View database logs
docker-compose logs -f postgres
```

### Debug Mode

Run with debug logging:
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--logging.level.com.banking=DEBUG"
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make changes with tests
4. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For support and questions:
- Email: api-support@banking.com
- Documentation: [API Documentation](http://localhost:8080/api/v1/swagger-ui.html)
- Issues: Create an issue in the repository
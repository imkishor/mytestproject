# Banking API Runbook

This runbook provides operational procedures for deploying, monitoring, and troubleshooting the Banking System API.

## Deployment Checklist

### Pre-Deployment

- [ ] **Environment Variables Configured**
  - Database connection parameters
  - JWT secrets (use secure random keys in production)
  - CORS allowed origins
  - Rate limiting settings

- [ ] **Database Ready**
  - PostgreSQL instance running and accessible
  - Database created with proper permissions
  - Migration scripts executed
  - Connection pool configured

- [ ] **Security Configuration**
  - JWT secret keys generated and secured
  - HTTPS enabled (production)
  - CORS properly configured
  - Rate limiting enabled

- [ ] **Monitoring Setup**
  - Health check endpoints accessible
  - Metrics collection configured
  - Log aggregation setup
  - Alerting rules defined

### Deployment Steps

1. **Build and Test**
   ```bash
   cd backend
   mvn clean test
   mvn package -DskipTests
   ```

2. **Database Migration**
   ```bash
   # Run migration scripts if not using auto-migration
   psql -h $DB_HOST -U $DB_USERNAME -d $DB_NAME -f src/main/resources/db/migration/V1__Create_users_table.sql
   ```

3. **Deploy Application**
   ```bash
   # Using Docker
   docker build -t banking-api:latest .
   docker run -d --name banking-api \
     -p 8080:8080 \
     -e DB_HOST=your-db-host \
     -e JWT_SECRET=your-secure-secret \
     banking-api:latest
   
   # Or using Docker Compose
   docker-compose up -d
   ```

4. **Verify Deployment**
   ```bash
   # Health check
   curl http://localhost:8080/api/v1/actuator/health
   
   # Test authentication
   curl -X POST http://localhost:8080/api/v1/auth/login \
     -H "Content-Type: application/json" \
     -d '{"username":"admin","password":"admin123"}'
   ```

### Post-Deployment

- [ ] **Health Checks Passing**
  - Application health endpoint returns 200
  - Database connectivity confirmed
  - All dependencies accessible

- [ ] **Functional Testing**
  - Authentication endpoints working
  - User management operations functional
  - Error handling returning proper messages

- [ ] **Performance Verification**
  - Response times within acceptable limits
  - Memory usage stable
  - No resource leaks detected

- [ ] **Monitoring Active**
  - Metrics being collected
  - Logs flowing to aggregation system
  - Alerts configured and tested

## Rollback Procedures

### Quick Rollback

1. **Stop Current Version**
   ```bash
   docker stop banking-api
   # or
   docker-compose down
   ```

2. **Deploy Previous Version**
   ```bash
   docker run -d --name banking-api \
     -p 8080:8080 \
     -e DB_HOST=your-db-host \
     -e JWT_SECRET=your-secure-secret \
     banking-api:previous-version
   ```

3. **Verify Rollback**
   ```bash
   curl http://localhost:8080/api/v1/actuator/health
   ```

### Database Rollback

If database changes need to be reverted:

1. **Create Backup** (if not already done)
   ```bash
   pg_dump -h $DB_HOST -U $DB_USERNAME $DB_NAME > backup_$(date +%Y%m%d_%H%M%S).sql
   ```

2. **Apply Rollback Scripts**
   ```bash
   psql -h $DB_HOST -U $DB_USERNAME -d $DB_NAME -f rollback_scripts/rollback_v1.sql
   ```

## Monitoring and Alerting

### Key Metrics to Monitor

1. **Application Health**
   - HTTP response codes (4xx, 5xx rates)
   - Response time percentiles (p50, p95, p99)
   - Request throughput (requests/second)
   - Active connections

2. **System Resources**
   - CPU utilization
   - Memory usage and GC metrics
   - Disk space
   - Network I/O

3. **Database Metrics**
   - Connection pool usage
   - Query execution times
   - Deadlocks and errors
   - Database connections

4. **Business Metrics**
   - Authentication success/failure rates
   - User creation rates
   - API endpoint usage patterns

### Alert Thresholds

| Metric | Warning | Critical |
|--------|---------|----------|
| Response Time (p95) | > 1s | > 3s |
| Error Rate | > 1% | > 5% |
| CPU Usage | > 70% | > 90% |
| Memory Usage | > 80% | > 95% |
| Disk Space | > 80% | > 95% |
| DB Connections | > 80% of pool | > 95% of pool |

### Monitoring Endpoints

```bash
# Health check
GET /api/v1/actuator/health

# Application info
GET /api/v1/actuator/info

# Metrics
GET /api/v1/actuator/metrics

# Prometheus metrics
GET /api/v1/actuator/prometheus
```

## Troubleshooting Guide

### Common Issues

#### 1. Application Won't Start

**Symptoms:**
- Container exits immediately
- "Connection refused" errors
- Application logs show startup failures

**Diagnosis:**
```bash
# Check application logs
docker logs banking-api

# Check environment variables
docker exec banking-api env | grep -E "DB_|JWT_"

# Test database connectivity
psql -h $DB_HOST -U $DB_USERNAME -d $DB_NAME -c "SELECT 1;"
```

**Solutions:**
- Verify database is running and accessible
- Check environment variables are set correctly
- Ensure JWT secret is properly configured
- Verify network connectivity

#### 2. Database Connection Issues

**Symptoms:**
- "Connection refused" to database
- "Too many connections" errors
- Slow query performance

**Diagnosis:**
```bash
# Check database status
psql -h $DB_HOST -U $DB_USERNAME -d $DB_NAME -c "SELECT version();"

# Check active connections
psql -h $DB_HOST -U $DB_USERNAME -d $DB_NAME -c "SELECT count(*) FROM pg_stat_activity;"

# Check connection pool metrics
curl http://localhost:8080/api/v1/actuator/metrics/hikaricp.connections.active
```

**Solutions:**
- Increase connection pool size if needed
- Check for connection leaks in application code
- Optimize slow queries
- Restart database if necessary

#### 3. Authentication Issues

**Symptoms:**
- "Invalid token" errors
- Users unable to login
- Token expiration issues

**Diagnosis:**
```bash
# Test login endpoint
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# Check JWT configuration
echo $JWT_SECRET | wc -c  # Should be at least 32 characters
```

**Solutions:**
- Verify JWT secret is consistent across instances
- Check token expiration settings
- Validate user credentials in database
- Review security configuration

#### 4. High Memory Usage

**Symptoms:**
- OutOfMemoryError in logs
- Slow response times
- Application restarts

**Diagnosis:**
```bash
# Check memory metrics
curl http://localhost:8080/api/v1/actuator/metrics/jvm.memory.used

# Check GC metrics
curl http://localhost:8080/api/v1/actuator/metrics/jvm.gc.pause

# Generate heap dump
jcmd <pid> GC.run_finalization
jcmd <pid> VM.gc
```

**Solutions:**
- Increase heap size: `-Xmx1g`
- Optimize GC settings
- Check for memory leaks
- Review caching strategies

#### 5. High Response Times

**Symptoms:**
- Slow API responses
- Timeout errors
- Poor user experience

**Diagnosis:**
```bash
# Check response time metrics
curl http://localhost:8080/api/v1/actuator/metrics/http.server.requests

# Check database query times
# Enable slow query logging in PostgreSQL

# Check thread pool metrics
curl http://localhost:8080/api/v1/actuator/metrics/executor.active
```

**Solutions:**
- Add database indexes for slow queries
- Implement caching for frequently accessed data
- Optimize business logic
- Scale horizontally if needed

### Log Analysis

#### Important Log Patterns

```bash
# Authentication failures
grep "Authentication error" /var/log/banking-api/application.log

# Database errors
grep "SQLException" /var/log/banking-api/application.log

# Validation errors
grep "Validation error" /var/log/banking-api/application.log

# System errors
grep "ERROR" /var/log/banking-api/application.log
```

#### Log Levels

- **ERROR**: System errors, exceptions
- **WARN**: Authentication failures, validation errors
- **INFO**: Normal operations, user actions
- **DEBUG**: Detailed execution flow (development only)

## Performance Tuning

### JVM Tuning

```bash
# Production JVM settings
JAVA_OPTS="-Xms512m -Xmx1g \
  -XX:+UseG1GC \
  -XX:MaxGCPauseMillis=200 \
  -XX:+UseContainerSupport \
  -XX:MaxRAMPercentage=75.0 \
  -Djava.security.egd=file:/dev/./urandom"
```

### Database Tuning

```sql
-- PostgreSQL configuration
-- postgresql.conf
max_connections = 200
shared_buffers = 256MB
effective_cache_size = 1GB
work_mem = 4MB
maintenance_work_mem = 64MB

-- Create indexes for common queries
CREATE INDEX CONCURRENTLY idx_users_username_lower ON users (LOWER(username));
CREATE INDEX CONCURRENTLY idx_users_email_lower ON users (LOWER(email));
CREATE INDEX CONCURRENTLY idx_users_created_at ON users (created_at);
```

### Connection Pool Tuning

```properties
# application.properties
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=20000
spring.datasource.hikari.idle-timeout=300000
spring.datasource.hikari.max-lifetime=1200000
spring.datasource.hikari.leak-detection-threshold=60000
```

## Security Checklist

### Production Security

- [ ] **HTTPS Enabled**
  - SSL/TLS certificates configured
  - HTTP redirects to HTTPS
  - HSTS headers enabled

- [ ] **Authentication Security**
  - Strong JWT secrets (256-bit minimum)
  - Appropriate token expiration times
  - Refresh token rotation

- [ ] **Input Validation**
  - All inputs validated
  - SQL injection protection
  - XSS protection enabled

- [ ] **CORS Configuration**
  - Specific allowed origins (not wildcard)
  - Appropriate allowed methods
  - Credentials handling secure

- [ ] **Rate Limiting**
  - API rate limits configured
  - DDoS protection enabled
  - Monitoring for abuse

### Security Monitoring

```bash
# Monitor failed authentication attempts
grep "AUTH_INVALID_CREDENTIALS" /var/log/banking-api/application.log | wc -l

# Monitor rate limiting triggers
grep "Rate limit exceeded" /var/log/banking-api/application.log

# Monitor suspicious activities
grep -E "(SQL injection|XSS|CSRF)" /var/log/banking-api/application.log
```

## Backup and Recovery

### Database Backup

```bash
# Daily backup script
#!/bin/bash
BACKUP_DIR="/backups/banking-api"
DATE=$(date +%Y%m%d_%H%M%S)
BACKUP_FILE="$BACKUP_DIR/banking_db_$DATE.sql"

# Create backup
pg_dump -h $DB_HOST -U $DB_USERNAME -d $DB_NAME > $BACKUP_FILE

# Compress backup
gzip $BACKUP_FILE

# Remove backups older than 30 days
find $BACKUP_DIR -name "*.sql.gz" -mtime +30 -delete
```

### Application State Backup

```bash
# Backup configuration and logs
tar -czf banking-api-config-$(date +%Y%m%d).tar.gz \
  /etc/banking-api/ \
  /var/log/banking-api/ \
  /opt/banking-api/config/
```

### Recovery Procedures

1. **Database Recovery**
   ```bash
   # Restore from backup
   gunzip banking_db_20240115_120000.sql.gz
   psql -h $DB_HOST -U $DB_USERNAME -d $DB_NAME < banking_db_20240115_120000.sql
   ```

2. **Application Recovery**
   ```bash
   # Restore configuration
   tar -xzf banking-api-config-20240115.tar.gz -C /
   
   # Restart application
   docker-compose restart banking-api
   ```

## Contact Information

### Escalation Contacts

- **Level 1 Support**: api-support@banking.com
- **Level 2 Support**: devops-team@banking.com
- **Level 3 Support**: engineering-lead@banking.com
- **Emergency**: +1-555-BANKING (24/7)

### Useful Links

- **API Documentation**: http://localhost:8080/api/v1/swagger-ui.html
- **Monitoring Dashboard**: http://localhost:3000 (Grafana)
- **Metrics**: http://localhost:9090 (Prometheus)
- **Repository**: https://github.com/banking/api
- **Issue Tracker**: https://github.com/banking/api/issues

---

**Last Updated**: January 2024  
**Version**: 1.0.0  
**Maintained by**: Banking API Team
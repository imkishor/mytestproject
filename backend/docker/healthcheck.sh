#!/bin/bash

# Health check script for Multi-Context File Upload API
# This script checks if the application is healthy and ready to serve requests

set -e

# Configuration
HEALTH_URL="http://localhost:8080/actuator/health"
TIMEOUT=10

# Function to log messages
log() {
    echo "[$(date '+%Y-%m-%d %H:%M:%S')] HEALTHCHECK: $1"
}

# Function to check HTTP endpoint
check_http() {
    local url=$1
    local expected_status=${2:-200}
    
    log "Checking HTTP endpoint: $url"
    
    if command -v curl >/dev/null 2>&1; then
        response=$(curl -s -o /dev/null -w "%{http_code}" --max-time $TIMEOUT "$url" 2>/dev/null || echo "000")
    else
        log "curl not available, using nc to check port"
        if nc -z localhost 8080; then
            response="200"
        else
            response="000"
        fi
    fi
    
    if [ "$response" = "$expected_status" ]; then
        log "HTTP check passed (status: $response)"
        return 0
    else
        log "HTTP check failed (status: $response, expected: $expected_status)"
        return 1
    fi
}

# Function to check if application port is listening
check_port() {
    local port=${1:-8080}
    
    log "Checking if port $port is listening"
    
    if nc -z localhost $port; then
        log "Port check passed"
        return 0
    else
        log "Port check failed - port $port is not listening"
        return 1
    fi
}

# Function to check file system permissions
check_filesystem() {
    log "Checking file system permissions"
    
    # Check if storage directories are writable
    local storage_dirs=(
        "/var/lib/fileupload/payments"
        "/var/lib/fileupload/beneficiaries"
        "/var/lib/fileupload/temp"
        "/var/log/fileupload"
    )
    
    for dir in "${storage_dirs[@]}"; do
        if [ -d "$dir" ] && [ -w "$dir" ]; then
            log "Directory $dir is writable"
        else
            log "Directory $dir is not writable or does not exist"
            return 1
        fi
    done
    
    log "File system check passed"
    return 0
}

# Function to check memory usage
check_memory() {
    log "Checking memory usage"
    
    # Get memory usage percentage
    if command -v free >/dev/null 2>&1; then
        memory_usage=$(free | awk 'NR==2{printf "%.0f", $3*100/$2}')
        log "Memory usage: ${memory_usage}%"
        
        # Alert if memory usage is above 90%
        if [ "$memory_usage" -gt 90 ]; then
            log "WARNING: High memory usage detected (${memory_usage}%)"
        fi
    else
        log "free command not available, skipping memory check"
    fi
    
    return 0
}

# Main health check function
health_check() {
    log "Starting health check"
    
    # Check if port is listening first (quick check)
    if ! check_port 8080; then
        log "Health check failed: Application port not listening"
        exit 1
    fi
    
    # Check HTTP health endpoint
    if ! check_http "$HEALTH_URL"; then
        log "Health check failed: HTTP health endpoint not responding"
        exit 1
    fi
    
    # Check file system permissions
    if ! check_filesystem; then
        log "Health check failed: File system check failed"
        exit 1
    fi
    
    # Check memory usage (warning only, doesn't fail health check)
    check_memory
    
    log "Health check passed - application is healthy"
    exit 0
}

# Run health check with timeout
timeout $TIMEOUT bash -c health_check

# If we reach here, the timeout was exceeded
log "Health check failed: Timeout exceeded"
exit 1
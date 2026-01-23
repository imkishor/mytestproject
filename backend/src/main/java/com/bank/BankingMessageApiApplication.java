package com.bank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Main application class for Banking Message API.
 * 
 * This Spring Boot application provides standardized JSON-based API communication
 * patterns for banking application message handling and data exchange.
 * 
 * Features:
 * - RESTful API endpoints for message management
 * - JWT-based authentication and authorization
 * - PostgreSQL database with JPA/Hibernate
 * - Redis caching for improved performance
 * - Comprehensive logging and monitoring
 * - OpenAPI/Swagger documentation
 * 
 * @author Banking API Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableCaching
@EnableJpaAuditing
@EnableTransactionManagement
public class BankingMessageApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(BankingMessageApiApplication.class, args);
    }
}
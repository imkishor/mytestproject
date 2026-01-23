package com.banking;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Main Spring Boot application class for Banking API
 * Implements standardized message communication for banking operations
 */
@SpringBootApplication
@EnableTransactionManagement
@OpenAPIDefinition(
    info = @Info(
        title = "Banking System API - Standardized Message Communication",
        description = "API specification for standardized JSON-based data exchange between client applications and banking system with consistent message structures for authentication, user management, and financial operations.",
        version = "1.0.0",
        contact = @Contact(
            name = "Banking API Team",
            email = "api-support@banking.com"
        )
    ),
    servers = {
        @Server(url = "http://localhost:8080/api/v1", description = "Local development server"),
        @Server(url = "https://api.banking.com/v1", description = "Production server"),
        @Server(url = "https://staging-api.banking.com/v1", description = "Staging server")
    }
)
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT"
)
public class BankingApiApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(BankingApiApplication.class, args);
    }
}
package com.bank.fileupload;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Main application class for Multi-Context File Upload API.
 * 
 * This Spring Boot application provides secure file upload capabilities
 * for banking platform supporting both payment and beneficiary document workflows.
 * 
 * Features:
 * - Context-specific file upload validation
 * - JWT-based authentication and authorization
 * - Virus scanning and security checks
 * - Audit logging for compliance
 * - RESTful API with OpenAPI documentation
 * 
 * @author File Upload Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableJpaAuditing
@EnableCaching
@EnableAsync
@EnableTransactionManagement
@ConfigurationPropertiesScan("com.bank.fileupload.config")
public class MultiContextFileUploadApplication {

    public static void main(String[] args) {
        SpringApplication.run(MultiContextFileUploadApplication.class, args);
    }
}
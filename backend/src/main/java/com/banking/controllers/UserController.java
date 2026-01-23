package com.banking.controllers;

import com.banking.entities.User;
import com.banking.models.Message;
import com.banking.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

/**
 * User management controller implementing CRUD operations
 * Uses standardized Message responses for all operations
 */
@RestController
@RequestMapping("/users")
@Tag(name = "User Management", description = "User CRUD operations")
@SecurityRequirement(name = "bearerAuth")
public class UserController {
    
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    
    @Autowired
    private UserService userService;
    
    @Value("${pagination.default-page-size:20}")
    private int defaultPageSize;
    
    @Value("${pagination.max-page-size:100}")
    private int maxPageSize;
    
    /**
     * Create new user
     */
    @PostMapping
    @Operation(summary = "Create new user", 
               description = "Creates a new user with standardized message response")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "User created successfully",
                    content = @Content(schema = @Schema(implementation = Message.class))),
        @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(schema = @Schema(implementation = Message.class))),
        @ApiResponse(responseCode = "403", description = "Insufficient permissions",
                    content = @Content(schema = @Schema(implementation = Message.class))),
        @ApiResponse(responseCode = "409", description = "User already exists",
                    content = @Content(schema = @Schema(implementation = Message.class)))
    })
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Message> createUser(@Valid @RequestBody CreateUserRequest request) {
        try {
            logger.info("Creating user with username: {}", request.getUsername());
            
            // Create user entity
            User user = new User();
            user.setUsername(request.getUsername());
            user.setEmail(request.getEmail());
            user.setPassword(request.getPassword());
            user.setFirstName(request.getFirstName());
            user.setLastName(request.getLastName());
            
            Message response = userService.createUser(user);
            
            // Determine HTTP status based on message code
            HttpStatus status = switch (response.getCode()) {
                case "ENTITY_CREATED" -> HttpStatus.CREATED;
                case "ENTITY_ALREADY_EXISTS" -> HttpStatus.CONFLICT;
                default -> HttpStatus.INTERNAL_SERVER_ERROR;
            };
            
            return ResponseEntity.status(status).body(response);
            
        } catch (Exception e) {
            logger.error("Error in createUser endpoint", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Message.systemError("INTERNAL_SERVER_ERROR", "Failed to process create user request"));
        }
    }
    
    /**
     * Get all users with pagination
     */
    @GetMapping
    @Operation(summary = "Get all users", 
               description = "Retrieves all users with pagination support")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Users retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Message.class))),
        @ApiResponse(responseCode = "403", description = "Insufficient permissions",
                    content = @Content(schema = @Schema(implementation = Message.class)))
    })
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Message> getAllUsers(
            @Parameter(description = "Page number") 
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field")
            @RequestParam(defaultValue = "username") String sortBy,
            @Parameter(description = "Sort direction")
            @RequestParam(defaultValue = "asc") String sortDir) {
        
        try {
            // Validate and adjust page size
            if (size > maxPageSize) {
                size = maxPageSize;
            }
            if (size <= 0) {
                size = defaultPageSize;
            }
            
            Message response = userService.getAllUsers(page, size, sortBy, sortDir);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error in getAllUsers endpoint", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Message.systemError("INTERNAL_SERVER_ERROR", "Failed to retrieve users"));
        }
    }
    
    /**
     * Get user by ID
     */
    @GetMapping("/{userId}")
    @Operation(summary = "Get user by ID", 
               description = "Retrieves a specific user by ID with standardized message response")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "User found",
                    content = @Content(schema = @Schema(implementation = Message.class))),
        @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = Message.class))),
        @ApiResponse(responseCode = "403", description = "Insufficient permissions",
                    content = @Content(schema = @Schema(implementation = Message.class)))
    })
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or #userId == authentication.principal.id")
    public ResponseEntity<Message> getUserById(
            @Parameter(description = "User ID") 
            @PathVariable UUID userId) {
        
        try {
            Message response = userService.getUserById(userId);
            
            HttpStatus status = response.getCode().equals("ENTITY_NOT_FOUND") ? 
                               HttpStatus.NOT_FOUND : HttpStatus.OK;
            
            return ResponseEntity.status(status).body(response);
            
        } catch (Exception e) {
            logger.error("Error in getUserById endpoint", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Message.systemError("INTERNAL_SERVER_ERROR", "Failed to retrieve user"));
        }
    }
    
    /**
     * Update user
     */
    @PutMapping("/{userId}")
    @Operation(summary = "Update user", 
               description = "Updates an existing user with standardized message response")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "User updated successfully",
                    content = @Content(schema = @Schema(implementation = Message.class))),
        @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = Message.class))),
        @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(schema = @Schema(implementation = Message.class))),
        @ApiResponse(responseCode = "403", description = "Insufficient permissions",
                    content = @Content(schema = @Schema(implementation = Message.class)))
    })
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or #userId == authentication.principal.id")
    public ResponseEntity<Message> updateUser(
            @Parameter(description = "User ID") 
            @PathVariable UUID userId,
            @Valid @RequestBody UpdateUserRequest request) {
        
        try {
            Map<String, Object> updateData = Map.of(
                "email", request.getEmail() != null ? request.getEmail() : "",
                "firstName", request.getFirstName() != null ? request.getFirstName() : "",
                "lastName", request.getLastName() != null ? request.getLastName() : ""
            );
            
            Message response = userService.updateUser(userId, updateData);
            
            HttpStatus status = switch (response.getCode()) {
                case "ENTITY_NOT_FOUND" -> HttpStatus.NOT_FOUND;
                case "ENTITY_ALREADY_EXISTS" -> HttpStatus.CONFLICT;
                case "ENTITY_UPDATED" -> HttpStatus.OK;
                default -> HttpStatus.INTERNAL_SERVER_ERROR;
            };
            
            return ResponseEntity.status(status).body(response);
            
        } catch (Exception e) {
            logger.error("Error in updateUser endpoint", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Message.systemError("INTERNAL_SERVER_ERROR", "Failed to update user"));
        }
    }
    
    /**
     * Delete user
     */
    @DeleteMapping("/{userId}")
    @Operation(summary = "Delete user", 
               description = "Deletes a user with standardized message response")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "User deleted successfully",
                    content = @Content(schema = @Schema(implementation = Message.class))),
        @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = Message.class))),
        @ApiResponse(responseCode = "403", description = "Insufficient permissions",
                    content = @Content(schema = @Schema(implementation = Message.class)))
    })
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Message> deleteUser(
            @Parameter(description = "User ID") 
            @PathVariable UUID userId) {
        
        try {
            Message response = userService.deleteUser(userId);
            
            HttpStatus status = response.getCode().equals("ENTITY_NOT_FOUND") ? 
                               HttpStatus.NOT_FOUND : HttpStatus.OK;
            
            return ResponseEntity.status(status).body(response);
            
        } catch (Exception e) {
            logger.error("Error in deleteUser endpoint", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Message.systemError("INTERNAL_SERVER_ERROR", "Failed to delete user"));
        }
    }
    
    /**
     * Search users
     */
    @GetMapping("/search")
    @Operation(summary = "Search users", 
               description = "Search users by username, email, or name")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Message> searchUsers(
            @Parameter(description = "Search term") 
            @RequestParam String q,
            @Parameter(description = "Page number") 
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "20") int size) {
        
        try {
            if (size > maxPageSize) {
                size = maxPageSize;
            }
            
            Message response = userService.searchUsers(q, page, size);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error in searchUsers endpoint", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Message.systemError("INTERNAL_SERVER_ERROR", "Failed to search users"));
        }
    }
    
    /**
     * Create user request DTO
     */
    public static class CreateUserRequest {
        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
        private String username;
        
        @NotBlank(message = "Email is required")
        @Email(message = "Email should be valid")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        private String email;
        
        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
        private String password;
        
        @Size(max = 50, message = "First name must not exceed 50 characters")
        private String firstName;
        
        @Size(max = 50, message = "Last name must not exceed 50 characters")
        private String lastName;
        
        // Getters and setters
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
    }
    
    /**
     * Update user request DTO
     */
    public static class UpdateUserRequest {
        @Email(message = "Email should be valid")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        private String email;
        
        @Size(max = 50, message = "First name must not exceed 50 characters")
        private String firstName;
        
        @Size(max = 50, message = "Last name must not exceed 50 characters")
        private String lastName;
        
        // Getters and setters
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
    }
}
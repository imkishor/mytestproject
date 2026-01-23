package com.banking.controllers;

import com.banking.entities.User;
import com.banking.models.Message;
import com.banking.security.JwtUtil;
import com.banking.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

/**
 * Authentication controller handling login and logout operations
 * Implements standardized Message responses for authentication scenarios
 */
@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "Authentication related operations")
public class AuthController {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UserDetailsService userDetailsService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private UserService userService;
    
    /**
     * User login endpoint
     * Authenticates user credentials and returns standardized message response
     */
    @PostMapping("/login")
    @Operation(summary = "User authentication endpoint", 
               description = "Authenticates user credentials and returns standardized message response")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Authentication successful",
                    content = @Content(schema = @Schema(implementation = Message.class))),
        @ApiResponse(responseCode = "401", description = "Authentication failed",
                    content = @Content(schema = @Schema(implementation = Message.class))),
        @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(schema = @Schema(implementation = Message.class)))
    })
    public ResponseEntity<Message> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            logger.info("Login attempt for username: {}", loginRequest.getUsername());
            
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getUsername(), 
                    loginRequest.getPassword()
                )
            );
            
            // Load user details
            UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getUsername());
            
            // Generate JWT token
            String token = jwtUtil.generateToken(userDetails);
            String refreshToken = jwtUtil.generateRefreshToken(userDetails);
            
            // Get user information
            Optional<User> userOpt = userService.findByUsername(loginRequest.getUsername());
            if (userOpt.isEmpty()) {
                logger.error("User not found after successful authentication: {}", loginRequest.getUsername());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Message.systemError("INTERNAL_SERVER_ERROR", "Authentication system error"));
            }
            
            User user = userOpt.get();
            
            // Create response data
            Map<String, Object> authData = Map.of(
                "token", token,
                "refreshToken", refreshToken,
                "expiresIn", jwtUtil.getExpirationTime(),
                "user", Map.of(
                    "id", user.getId(),
                    "username", user.getUsername(),
                    "email", user.getEmail(),
                    "roles", user.getRoles()
                )
            );
            
            logger.info("User authenticated successfully: {}", loginRequest.getUsername());
            return ResponseEntity.ok(
                Message.authenticationSuccess("Authentication successful", authData)
            );
            
        } catch (BadCredentialsException e) {
            logger.warn("Invalid credentials for username: {}", loginRequest.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Message.authenticationFailure("AUTH_INVALID_CREDENTIALS", "Invalid username or password"));
                
        } catch (DisabledException e) {
            logger.warn("Account disabled for username: {}", loginRequest.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Message.authenticationFailure("AUTH_ACCOUNT_DISABLED", "Account is disabled"));
                
        } catch (Exception e) {
            logger.error("Authentication error for username: {}", loginRequest.getUsername(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Message.systemError("INTERNAL_SERVER_ERROR", "Authentication failed due to system error"));
        }
    }
    
    /**
     * User logout endpoint
     * Logs out user and invalidates session with standardized message response
     */
    @PostMapping("/logout")
    @Operation(summary = "User logout endpoint",
               description = "Logs out user and invalidates session with standardized message response")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Logout successful",
                    content = @Content(schema = @Schema(implementation = Message.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized - invalid or expired token",
                    content = @Content(schema = @Schema(implementation = Message.class)))
    })
    public ResponseEntity<Message> logout() {
        try {
            // Clear security context
            SecurityContextHolder.clearContext();
            
            logger.info("User logged out successfully");
            return ResponseEntity.ok(
                Message.operationSuccess("LOGOUT_SUCCESS", "Logout successful")
            );
            
        } catch (Exception e) {
            logger.error("Error during logout", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Message.systemError("INTERNAL_SERVER_ERROR", "Logout failed due to system error"));
        }
    }
    
    /**
     * Refresh token endpoint
     */
    @PostMapping("/refresh")
    @Operation(summary = "Refresh JWT token",
               description = "Refreshes JWT token using refresh token")
    public ResponseEntity<Message> refreshToken(@RequestBody RefreshTokenRequest refreshRequest) {
        try {
            String refreshToken = refreshRequest.getRefreshToken();
            
            if (!jwtUtil.validateToken(refreshToken)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Message.authenticationFailure("AUTH_TOKEN_INVALID", "Invalid refresh token"));
            }
            
            String username = jwtUtil.extractUsername(refreshToken);
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            
            String newToken = jwtUtil.generateToken(userDetails);
            String newRefreshToken = jwtUtil.generateRefreshToken(userDetails);
            
            Map<String, Object> tokenData = Map.of(
                "token", newToken,
                "refreshToken", newRefreshToken,
                "expiresIn", jwtUtil.getExpirationTime()
            );
            
            return ResponseEntity.ok(
                Message.authenticationSuccess("Token refreshed successfully", tokenData)
            );
            
        } catch (Exception e) {
            logger.error("Error refreshing token", e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Message.authenticationFailure("AUTH_TOKEN_REFRESH_FAILED", "Failed to refresh token"));
        }
    }
    
    /**
     * Login request DTO
     */
    public static class LoginRequest {
        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
        private String username;
        
        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
        private String password;
        
        // Getters and setters
        public String getUsername() {
            return username;
        }
        
        public void setUsername(String username) {
            this.username = username;
        }
        
        public String getPassword() {
            return password;
        }
        
        public void setPassword(String password) {
            this.password = password;
        }
    }
    
    /**
     * Refresh token request DTO
     */
    public static class RefreshTokenRequest {
        @NotBlank(message = "Refresh token is required")
        private String refreshToken;
        
        public String getRefreshToken() {
            return refreshToken;
        }
        
        public void setRefreshToken(String refreshToken) {
            this.refreshToken = refreshToken;
        }
    }
}
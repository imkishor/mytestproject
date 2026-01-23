package com.banking.services;

import com.banking.entities.User;
import com.banking.models.Message;
import com.banking.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Service class for user management operations
 * Implements business logic for user CRUD operations with standardized message handling
 */
@Service
@Transactional
public class UserService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    /**
     * Create a new user
     * @param user user to create
     * @return standardized message response
     */
    public Message createUser(User user) {
        try {
            logger.info("Creating new user with username: {}", user.getUsername());
            
            // Check if username already exists
            if (userRepository.existsByUsername(user.getUsername())) {
                logger.warn("Username already exists: {}", user.getUsername());
                return Message.entityConflict("User", "Username already exists");
            }
            
            // Check if email already exists
            if (userRepository.existsByEmail(user.getEmail())) {
                logger.warn("Email already exists: {}", user.getEmail());
                return Message.entityConflict("User", "Email already exists");
            }
            
            // Encode password
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            
            // Set default role if not provided
            if (user.getRoles() == null || user.getRoles().isEmpty()) {
                user.setRoles(Set.of(User.Role.USER));
            }
            
            // Save user
            User savedUser = userRepository.save(user);
            logger.info("User created successfully with ID: {}", savedUser.getId());
            
            return Message.entityCreated("User", savedUser.getId());
            
        } catch (Exception e) {
            logger.error("Error creating user: {}", e.getMessage(), e);
            return Message.systemError("INTERNAL_SERVER_ERROR", "Failed to create user");
        }
    }
    
    /**
     * Get user by ID
     * @param userId user ID
     * @return standardized message response
     */
    public Message getUserById(UUID userId) {
        try {
            logger.info("Retrieving user with ID: {}", userId);
            
            Optional<User> userOpt = userRepository.findById(userId);
            if (userOpt.isEmpty()) {
                logger.warn("User not found with ID: {}", userId);
                return Message.entityNotFound("User");
            }
            
            User user = userOpt.get();
            Map<String, Object> userData = createUserResponseData(user);
            
            logger.info("User retrieved successfully: {}", userId);
            return Message.entityFound("User", userData);
            
        } catch (Exception e) {
            logger.error("Error retrieving user: {}", e.getMessage(), e);
            return Message.systemError("INTERNAL_SERVER_ERROR", "Failed to retrieve user");
        }
    }
    
    /**
     * Get all users with pagination
     * @param page page number
     * @param size page size
     * @param sortBy sort field
     * @param sortDir sort direction
     * @return standardized message response
     */
    public Message getAllUsers(int page, int size, String sortBy, String sortDir) {
        try {
            logger.info("Retrieving users - page: {}, size: {}, sortBy: {}, sortDir: {}", 
                       page, size, sortBy, sortDir);
            
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                       Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<User> userPage = userRepository.findAll(pageable);
            
            List<Map<String, Object>> userList = userPage.getContent().stream()
                    .map(this::createUserResponseData)
                    .toList();
            
            Map<String, Object> responseData = Map.of(
                "content", userList,
                "totalElements", userPage.getTotalElements(),
                "totalPages", userPage.getTotalPages(),
                "currentPage", userPage.getNumber(),
                "pageSize", userPage.getSize()
            );
            
            logger.info("Retrieved {} users successfully", userList.size());
            return Message.entitiesList(responseData);
            
        } catch (Exception e) {
            logger.error("Error retrieving users: {}", e.getMessage(), e);
            return Message.systemError("INTERNAL_SERVER_ERROR", "Failed to retrieve users");
        }
    }
    
    /**
     * Update user
     * @param userId user ID
     * @param updateData update data
     * @return standardized message response
     */
    public Message updateUser(UUID userId, Map<String, Object> updateData) {
        try {
            logger.info("Updating user with ID: {}", userId);
            
            Optional<User> userOpt = userRepository.findById(userId);
            if (userOpt.isEmpty()) {
                logger.warn("User not found for update with ID: {}", userId);
                return Message.entityNotFound("User");
            }
            
            User user = userOpt.get();
            
            // Update fields if provided
            if (updateData.containsKey("email")) {
                String newEmail = (String) updateData.get("email");
                if (!user.getEmail().equals(newEmail) && userRepository.existsByEmail(newEmail)) {
                    return Message.entityConflict("User", "Email already exists");
                }
                user.setEmail(newEmail);
            }
            
            if (updateData.containsKey("firstName")) {
                user.setFirstName((String) updateData.get("firstName"));
            }
            
            if (updateData.containsKey("lastName")) {
                user.setLastName((String) updateData.get("lastName"));
            }
            
            userRepository.save(user);
            logger.info("User updated successfully: {}", userId);
            
            return Message.entityUpdated("User");
            
        } catch (Exception e) {
            logger.error("Error updating user: {}", e.getMessage(), e);
            return Message.systemError("INTERNAL_SERVER_ERROR", "Failed to update user");
        }
    }
    
    /**
     * Delete user
     * @param userId user ID
     * @return standardized message response
     */
    public Message deleteUser(UUID userId) {
        try {
            logger.info("Deleting user with ID: {}", userId);
            
            if (!userRepository.existsById(userId)) {
                logger.warn("User not found for deletion with ID: {}", userId);
                return Message.entityNotFound("User");
            }
            
            userRepository.deleteById(userId);
            logger.info("User deleted successfully: {}", userId);
            
            return Message.entityDeleted("User");
            
        } catch (Exception e) {
            logger.error("Error deleting user: {}", e.getMessage(), e);
            return Message.systemError("INTERNAL_SERVER_ERROR", "Failed to delete user");
        }
    }
    
    /**
     * Search users
     * @param searchTerm search term
     * @param page page number
     * @param size page size
     * @return standardized message response
     */
    public Message searchUsers(String searchTerm, int page, int size) {
        try {
            logger.info("Searching users with term: {}", searchTerm);
            
            Pageable pageable = PageRequest.of(page, size);
            Page<User> userPage = userRepository.searchUsers(searchTerm, pageable);
            
            List<Map<String, Object>> userList = userPage.getContent().stream()
                    .map(this::createUserResponseData)
                    .toList();
            
            Map<String, Object> responseData = Map.of(
                "content", userList,
                "totalElements", userPage.getTotalElements(),
                "totalPages", userPage.getTotalPages(),
                "currentPage", userPage.getNumber(),
                "pageSize", userPage.getSize(),
                "searchTerm", searchTerm
            );
            
            logger.info("Found {} users matching search term: {}", userList.size(), searchTerm);
            return Message.entitiesList(responseData);
            
        } catch (Exception e) {
            logger.error("Error searching users: {}", e.getMessage(), e);
            return Message.systemError("INTERNAL_SERVER_ERROR", "Failed to search users");
        }
    }
    
    /**
     * Get user by username
     * @param username username
     * @return user if found
     */
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    /**
     * Create user response data without sensitive information
     * @param user user entity
     * @return user data map
     */
    private Map<String, Object> createUserResponseData(User user) {
        return Map.of(
            "id", user.getId(),
            "username", user.getUsername(),
            "email", user.getEmail(),
            "firstName", user.getFirstName() != null ? user.getFirstName() : "",
            "lastName", user.getLastName() != null ? user.getLastName() : "",
            "roles", user.getRoles(),
            "enabled", user.getEnabled(),
            "locked", user.getLocked(),
            "createdAt", user.getCreatedAt(),
            "updatedAt", user.getUpdatedAt()
        );
    }
}
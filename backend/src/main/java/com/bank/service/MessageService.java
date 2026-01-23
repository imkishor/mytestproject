package com.bank.service;

import com.bank.dto.request.CreateMessageRequest;
import com.bank.dto.response.MessageListResponse;
import com.bank.dto.response.MessageResponse;
import com.bank.exception.MessageNotFoundException;
import com.bank.mapper.MessageMapper;
import com.bank.model.Message;
import com.bank.model.enums.MessageStatus;
import com.bank.model.enums.MessageType;
import com.bank.model.enums.OperationType;
import com.bank.model.enums.SeverityLevel;
import com.bank.repository.MessageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service class for managing messages in the banking system.
 * 
 * This service provides business logic for creating, retrieving, updating,
 * and managing messages across various operational scenarios including
 * authentication, authorization, validation, and operation confirmations.
 */
@Service
@Transactional
public class MessageService {

    private static final Logger logger = LoggerFactory.getLogger(MessageService.class);

    private final MessageRepository messageRepository;
    private final MessageMapper messageMapper;

    @Value("${app.message.default-page-size:20}")
    private int defaultPageSize;

    @Value("${app.message.max-page-size:100}")
    private int maxPageSize;

    @Value("${app.message.cache-ttl:300}")
    private int cacheTtl;

    @Autowired
    public MessageService(MessageRepository messageRepository, MessageMapper messageMapper) {
        this.messageRepository = messageRepository;
        this.messageMapper = messageMapper;
    }

    /**
     * Creates a new message.
     * 
     * @param request the message creation request
     * @return the created message response
     */
    @CacheEvict(value = "messages", allEntries = true)
    public MessageResponse createMessage(CreateMessageRequest request) {
        logger.info("Creating new message: type={}, severity={}, operation={}", 
                   request.getType(), request.getSeverity(), request.getOperation());
        
        Message message = messageMapper.toEntity(request);
        message.setTimestamp(LocalDateTime.now());
        
        // Generate correlation ID if not provided
        if (message.getCorrelationId() == null) {
            message.setCorrelationId(UUID.randomUUID());
        }
        
        Message savedMessage = messageRepository.save(message);
        
        logger.info("Message created successfully with ID: {}", savedMessage.getId());
        return messageMapper.toResponse(savedMessage);
    }

    /**
     * Retrieves a message by its ID.
     * 
     * @param messageId the message ID
     * @return the message response
     * @throws MessageNotFoundException if message not found
     */
    @Cacheable(value = "messages", key = "#messageId")
    @Transactional(readOnly = true)
    public MessageResponse getMessageById(UUID messageId) {
        logger.debug("Retrieving message by ID: {}", messageId);
        
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new MessageNotFoundException("Message not found with ID: " + messageId));
        
        return messageMapper.toResponse(message);
    }

    /**
     * Retrieves messages with optional filtering and pagination.
     * 
     * @param type the message type filter (optional)
     * @param severity the severity level filter (optional)
     * @param operation the operation type filter (optional)
     * @param page the page number (0-based)
     * @param size the page size
     * @return the paginated message list response
     */
    @Cacheable(value = "messageList", key = "#type + '_' + #severity + '_' + #operation + '_' + #page + '_' + #size")
    @Transactional(readOnly = true)
    public MessageListResponse getMessages(MessageType type, SeverityLevel severity, OperationType operation,
                                          int page, int size) {
        logger.debug("Retrieving messages: type={}, severity={}, operation={}, page={}, size={}", 
                    type, severity, operation, page, size);
        
        // Validate and adjust page size
        if (size <= 0) {
            size = defaultPageSize;
        } else if (size > maxPageSize) {
            size = maxPageSize;
        }
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp"));
        
        Page<Message> messagePage;
        
        if (type != null || severity != null || operation != null) {
            messagePage = messageRepository.findByCriteria(type, severity, operation, null, null, pageable);
        } else {
            messagePage = messageRepository.findAll(pageable);
        }
        
        List<MessageResponse> messageResponses = messagePage.getContent().stream()
                .map(messageMapper::toResponse)
                .collect(Collectors.toList());
        
        return new MessageListResponse(
                messageResponses,
                messagePage.getTotalElements(),
                messagePage.getTotalPages(),
                messagePage.getNumber(),
                messagePage.getSize()
        );
    }

    /**
     * Retrieves active messages for a specific user.
     * 
     * @param userId the user ID
     * @param page the page number
     * @param size the page size
     * @return the paginated message list response
     */
    @Cacheable(value = "userMessages", key = "#userId + '_' + #page + '_' + #size")
    @Transactional(readOnly = true)
    public MessageListResponse getActiveMessagesByUserId(UUID userId, int page, int size) {
        logger.debug("Retrieving active messages for user: {}", userId);
        
        if (size <= 0) {
            size = defaultPageSize;
        } else if (size > maxPageSize) {
            size = maxPageSize;
        }
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp"));
        
        Page<Message> messagePage = messageRepository.findByCriteria(
                null, null, null, MessageStatus.ACTIVE, userId, pageable);
        
        List<MessageResponse> messageResponses = messagePage.getContent().stream()
                .filter(message -> !message.isExpired()) // Additional check for expired messages
                .map(messageMapper::toResponse)
                .collect(Collectors.toList());
        
        return new MessageListResponse(
                messageResponses,
                messagePage.getTotalElements(),
                messagePage.getTotalPages(),
                messagePage.getNumber(),
                messagePage.getSize()
        );
    }

    /**
     * Updates the status of a message.
     * 
     * @param messageId the message ID
     * @param status the new status
     * @return the updated message response
     * @throws MessageNotFoundException if message not found
     */
    @CacheEvict(value = {"messages", "messageList", "userMessages"}, allEntries = true)
    public MessageResponse updateMessageStatus(UUID messageId, MessageStatus status) {
        logger.info("Updating message status: messageId={}, status={}", messageId, status);
        
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new MessageNotFoundException("Message not found with ID: " + messageId));
        
        message.setStatus(status);
        message.setLastModified(LocalDateTime.now());
        
        Message updatedMessage = messageRepository.save(message);
        
        logger.info("Message status updated successfully: messageId={}, newStatus={}", messageId, status);
        return messageMapper.toResponse(updatedMessage);
    }

    /**
     * Acknowledges a message (sets status to ACKNOWLEDGED).
     * 
     * @param messageId the message ID
     * @return the updated message response
     */
    @CacheEvict(value = {"messages", "messageList", "userMessages"}, allEntries = true)
    public MessageResponse acknowledgeMessage(UUID messageId) {
        return updateMessageStatus(messageId, MessageStatus.ACKNOWLEDGED);
    }

    /**
     * Dismisses a message (sets status to DISMISSED).
     * 
     * @param messageId the message ID
     * @return the updated message response
     */
    @CacheEvict(value = {"messages", "messageList", "userMessages"}, allEntries = true)
    public MessageResponse dismissMessage(UUID messageId) {
        return updateMessageStatus(messageId, MessageStatus.DISMISSED);
    }

    /**
     * Retrieves messages by correlation ID.
     * 
     * @param correlationId the correlation ID
     * @return list of related messages
     */
    @Cacheable(value = "correlatedMessages", key = "#correlationId")
    @Transactional(readOnly = true)
    public List<MessageResponse> getMessagesByCorrelationId(UUID correlationId) {
        logger.debug("Retrieving messages by correlation ID: {}", correlationId);
        
        List<Message> messages = messageRepository.findByCorrelationId(correlationId);
        
        return messages.stream()
                .map(messageMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Counts active messages for a user.
     * 
     * @param userId the user ID
     * @return the count of active messages
     */
    @Cacheable(value = "messageCount", key = "#userId")
    @Transactional(readOnly = true)
    public long countActiveMessagesByUserId(UUID userId) {
        return messageRepository.countActiveMessagesByUserId(userId, LocalDateTime.now());
    }

    /**
     * Marks expired messages as EXPIRED status.
     * This method should be called periodically by a scheduled task.
     * 
     * @return the number of messages marked as expired
     */
    @CacheEvict(value = {"messages", "messageList", "userMessages", "messageCount"}, allEntries = true)
    public int markExpiredMessages() {
        logger.info("Marking expired messages");
        
        int updatedCount = messageRepository.markExpiredMessages(LocalDateTime.now());
        
        logger.info("Marked {} messages as expired", updatedCount);
        return updatedCount;
    }

    /**
     * Deletes old messages based on a cutoff date.
     * This method should be called periodically for cleanup.
     * 
     * @param cutoffDate the cutoff date for deletion
     * @return the number of deleted messages
     */
    @CacheEvict(value = {"messages", "messageList", "userMessages", "messageCount"}, allEntries = true)
    public int deleteOldMessages(LocalDateTime cutoffDate) {
        logger.info("Deleting messages older than: {}", cutoffDate);
        
        int deletedCount = messageRepository.deleteMessagesOlderThan(cutoffDate);
        
        logger.info("Deleted {} old messages", deletedCount);
        return deletedCount;
    }

    /**
     * Searches messages by title or content.
     * 
     * @param searchText the search text
     * @param page the page number
     * @param size the page size
     * @return the paginated search results
     */
    @Cacheable(value = "messageSearch", key = "#searchText + '_' + #page + '_' + #size")
    @Transactional(readOnly = true)
    public MessageListResponse searchMessages(String searchText, int page, int size) {
        logger.debug("Searching messages with text: {}", searchText);
        
        if (size <= 0) {
            size = defaultPageSize;
        } else if (size > maxPageSize) {
            size = maxPageSize;
        }
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp"));
        
        Page<Message> messagePage = messageRepository.findByTitleContainingIgnoreCase(searchText, pageable);
        
        List<MessageResponse> messageResponses = messagePage.getContent().stream()
                .map(messageMapper::toResponse)
                .collect(Collectors.toList());
        
        return new MessageListResponse(
                messageResponses,
                messagePage.getTotalElements(),
                messagePage.getTotalPages(),
                messagePage.getNumber(),
                messagePage.getSize()
        );
    }
}
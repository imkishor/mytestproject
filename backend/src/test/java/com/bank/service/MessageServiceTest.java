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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for MessageService.
 * 
 * This test class covers the core business logic of the MessageService,
 * including message creation, retrieval, filtering, and status updates.
 */
@ExtendWith(MockitoExtension.class)
class MessageServiceTest {

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private MessageMapper messageMapper;

    @InjectMocks
    private MessageService messageService;

    private CreateMessageRequest createMessageRequest;
    private Message message;
    private MessageResponse messageResponse;
    private UUID messageId;
    private UUID userId;

    @BeforeEach
    void setUp() {
        // Set default values for configuration
        ReflectionTestUtils.setField(messageService, "defaultPageSize", 20);
        ReflectionTestUtils.setField(messageService, "maxPageSize", 100);
        ReflectionTestUtils.setField(messageService, "cacheTtl", 300);

        messageId = UUID.randomUUID();
        userId = UUID.randomUUID();

        createMessageRequest = new CreateMessageRequest(
                MessageType.AUTHENTICATION,
                SeverityLevel.SUCCESS,
                OperationType.LOGIN,
                "Login Successful",
                "User has been successfully authenticated."
        );
        createMessageRequest.setUserId(userId);

        message = new Message(
                MessageType.AUTHENTICATION,
                SeverityLevel.SUCCESS,
                OperationType.LOGIN,
                "Login Successful",
                "User has been successfully authenticated."
        );
        message.setId(messageId);
        message.setUserId(userId);
        message.setTimestamp(LocalDateTime.now());
        message.setStatus(MessageStatus.ACTIVE);

        messageResponse = new MessageResponse(
                messageId,
                MessageType.AUTHENTICATION,
                SeverityLevel.SUCCESS,
                OperationType.LOGIN,
                "Login Successful",
                "User has been successfully authenticated.",
                LocalDateTime.now(),
                MessageStatus.ACTIVE
        );
        messageResponse.setUserId(userId);
    }

    @Test
    void createMessage_ShouldReturnMessageResponse_WhenValidRequest() {
        // Arrange
        when(messageMapper.toEntity(createMessageRequest)).thenReturn(message);
        when(messageRepository.save(any(Message.class))).thenReturn(message);
        when(messageMapper.toResponse(message)).thenReturn(messageResponse);

        // Act
        MessageResponse result = messageService.createMessage(createMessageRequest);

        // Assert
        assertNotNull(result);
        assertEquals(messageResponse.getId(), result.getId());
        assertEquals(messageResponse.getType(), result.getType());
        assertEquals(messageResponse.getSeverity(), result.getSeverity());
        assertEquals(messageResponse.getTitle(), result.getTitle());
        
        verify(messageMapper).toEntity(createMessageRequest);
        verify(messageRepository).save(any(Message.class));
        verify(messageMapper).toResponse(message);
    }

    @Test
    void createMessage_ShouldGenerateCorrelationId_WhenNotProvided() {
        // Arrange
        createMessageRequest.setCorrelationId(null);
        when(messageMapper.toEntity(createMessageRequest)).thenReturn(message);
        when(messageRepository.save(any(Message.class))).thenReturn(message);
        when(messageMapper.toResponse(message)).thenReturn(messageResponse);

        // Act
        MessageResponse result = messageService.createMessage(createMessageRequest);

        // Assert
        assertNotNull(result);
        verify(messageRepository).save(argThat(msg -> msg.getCorrelationId() != null));
    }

    @Test
    void getMessageById_ShouldReturnMessageResponse_WhenMessageExists() {
        // Arrange
        when(messageRepository.findById(messageId)).thenReturn(Optional.of(message));
        when(messageMapper.toResponse(message)).thenReturn(messageResponse);

        // Act
        MessageResponse result = messageService.getMessageById(messageId);

        // Assert
        assertNotNull(result);
        assertEquals(messageResponse.getId(), result.getId());
        assertEquals(messageResponse.getTitle(), result.getTitle());
        
        verify(messageRepository).findById(messageId);
        verify(messageMapper).toResponse(message);
    }

    @Test
    void getMessageById_ShouldThrowException_WhenMessageNotFound() {
        // Arrange
        when(messageRepository.findById(messageId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MessageNotFoundException.class, () -> {
            messageService.getMessageById(messageId);
        });
        
        verify(messageRepository).findById(messageId);
        verify(messageMapper, never()).toResponse(any());
    }

    @Test
    void getMessages_ShouldReturnPaginatedResponse_WhenNoFilters() {
        // Arrange
        List<Message> messages = Arrays.asList(message);
        Page<Message> messagePage = new PageImpl<>(messages, PageRequest.of(0, 20), 1);
        
        when(messageRepository.findAll(any(Pageable.class))).thenReturn(messagePage);
        when(messageMapper.toResponse(message)).thenReturn(messageResponse);

        // Act
        MessageListResponse result = messageService.getMessages(null, null, null, 0, 20);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getMessages().size());
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getTotalPages());
        assertEquals(0, result.getCurrentPage());
        assertEquals(20, result.getPageSize());
        
        verify(messageRepository).findAll(any(Pageable.class));
        verify(messageMapper).toResponse(message);
    }

    @Test
    void getMessages_ShouldReturnFilteredResponse_WhenFiltersProvided() {
        // Arrange
        List<Message> messages = Arrays.asList(message);
        Page<Message> messagePage = new PageImpl<>(messages, PageRequest.of(0, 20), 1);
        
        when(messageRepository.findByCriteria(
                eq(MessageType.AUTHENTICATION), 
                eq(SeverityLevel.SUCCESS), 
                eq(OperationType.LOGIN), 
                isNull(), 
                isNull(), 
                any(Pageable.class)
        )).thenReturn(messagePage);
        when(messageMapper.toResponse(message)).thenReturn(messageResponse);

        // Act
        MessageListResponse result = messageService.getMessages(
                MessageType.AUTHENTICATION, 
                SeverityLevel.SUCCESS, 
                OperationType.LOGIN, 
                0, 
                20
        );

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getMessages().size());
        
        verify(messageRepository).findByCriteria(
                eq(MessageType.AUTHENTICATION), 
                eq(SeverityLevel.SUCCESS), 
                eq(OperationType.LOGIN), 
                isNull(), 
                isNull(), 
                any(Pageable.class)
        );
    }

    @Test
    void getMessages_ShouldUseDefaultPageSize_WhenInvalidSizeProvided() {
        // Arrange
        List<Message> messages = Arrays.asList(message);
        Page<Message> messagePage = new PageImpl<>(messages, PageRequest.of(0, 20), 1);
        
        when(messageRepository.findAll(any(Pageable.class))).thenReturn(messagePage);
        when(messageMapper.toResponse(message)).thenReturn(messageResponse);

        // Act
        MessageListResponse result = messageService.getMessages(null, null, null, 0, 0);

        // Assert
        assertNotNull(result);
        assertEquals(20, result.getPageSize());
        
        verify(messageRepository).findAll(argThat(pageable -> pageable.getPageSize() == 20));
    }

    @Test
    void getMessages_ShouldUseMaxPageSize_WhenSizeExceedsLimit() {
        // Arrange
        List<Message> messages = Arrays.asList(message);
        Page<Message> messagePage = new PageImpl<>(messages, PageRequest.of(0, 100), 1);
        
        when(messageRepository.findAll(any(Pageable.class))).thenReturn(messagePage);
        when(messageMapper.toResponse(message)).thenReturn(messageResponse);

        // Act
        MessageListResponse result = messageService.getMessages(null, null, null, 0, 150);

        // Assert
        assertNotNull(result);
        assertEquals(100, result.getPageSize());
        
        verify(messageRepository).findAll(argThat(pageable -> pageable.getPageSize() == 100));
    }

    @Test
    void updateMessageStatus_ShouldReturnUpdatedMessage_WhenMessageExists() {
        // Arrange
        Message updatedMessage = new Message(message.getType(), message.getSeverity(), 
                message.getOperation(), message.getTitle(), message.getContent());
        updatedMessage.setId(messageId);
        updatedMessage.setStatus(MessageStatus.ACKNOWLEDGED);
        
        MessageResponse updatedResponse = new MessageResponse(
                messageId, message.getType(), message.getSeverity(), message.getOperation(),
                message.getTitle(), message.getContent(), LocalDateTime.now(), MessageStatus.ACKNOWLEDGED
        );
        
        when(messageRepository.findById(messageId)).thenReturn(Optional.of(message));
        when(messageRepository.save(any(Message.class))).thenReturn(updatedMessage);
        when(messageMapper.toResponse(updatedMessage)).thenReturn(updatedResponse);

        // Act
        MessageResponse result = messageService.updateMessageStatus(messageId, MessageStatus.ACKNOWLEDGED);

        // Assert
        assertNotNull(result);
        assertEquals(MessageStatus.ACKNOWLEDGED, result.getStatus());
        
        verify(messageRepository).findById(messageId);
        verify(messageRepository).save(argThat(msg -> msg.getStatus() == MessageStatus.ACKNOWLEDGED));
        verify(messageMapper).toResponse(updatedMessage);
    }

    @Test
    void updateMessageStatus_ShouldThrowException_WhenMessageNotFound() {
        // Arrange
        when(messageRepository.findById(messageId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MessageNotFoundException.class, () -> {
            messageService.updateMessageStatus(messageId, MessageStatus.ACKNOWLEDGED);
        });
        
        verify(messageRepository).findById(messageId);
        verify(messageRepository, never()).save(any());
    }

    @Test
    void acknowledgeMessage_ShouldUpdateStatusToAcknowledged() {
        // Arrange
        Message updatedMessage = new Message(message.getType(), message.getSeverity(), 
                message.getOperation(), message.getTitle(), message.getContent());
        updatedMessage.setId(messageId);
        updatedMessage.setStatus(MessageStatus.ACKNOWLEDGED);
        
        MessageResponse updatedResponse = new MessageResponse(
                messageId, message.getType(), message.getSeverity(), message.getOperation(),
                message.getTitle(), message.getContent(), LocalDateTime.now(), MessageStatus.ACKNOWLEDGED
        );
        
        when(messageRepository.findById(messageId)).thenReturn(Optional.of(message));
        when(messageRepository.save(any(Message.class))).thenReturn(updatedMessage);
        when(messageMapper.toResponse(updatedMessage)).thenReturn(updatedResponse);

        // Act
        MessageResponse result = messageService.acknowledgeMessage(messageId);

        // Assert
        assertNotNull(result);
        assertEquals(MessageStatus.ACKNOWLEDGED, result.getStatus());
    }

    @Test
    void dismissMessage_ShouldUpdateStatusToDismissed() {
        // Arrange
        Message updatedMessage = new Message(message.getType(), message.getSeverity(), 
                message.getOperation(), message.getTitle(), message.getContent());
        updatedMessage.setId(messageId);
        updatedMessage.setStatus(MessageStatus.DISMISSED);
        
        MessageResponse updatedResponse = new MessageResponse(
                messageId, message.getType(), message.getSeverity(), message.getOperation(),
                message.getTitle(), message.getContent(), LocalDateTime.now(), MessageStatus.DISMISSED
        );
        
        when(messageRepository.findById(messageId)).thenReturn(Optional.of(message));
        when(messageRepository.save(any(Message.class))).thenReturn(updatedMessage);
        when(messageMapper.toResponse(updatedMessage)).thenReturn(updatedResponse);

        // Act
        MessageResponse result = messageService.dismissMessage(messageId);

        // Assert
        assertNotNull(result);
        assertEquals(MessageStatus.DISMISSED, result.getStatus());
    }

    @Test
    void getMessagesByCorrelationId_ShouldReturnRelatedMessages() {
        // Arrange
        UUID correlationId = UUID.randomUUID();
        List<Message> messages = Arrays.asList(message);
        
        when(messageRepository.findByCorrelationId(correlationId)).thenReturn(messages);
        when(messageMapper.toResponse(message)).thenReturn(messageResponse);

        // Act
        List<MessageResponse> result = messageService.getMessagesByCorrelationId(correlationId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(messageResponse.getId(), result.get(0).getId());
        
        verify(messageRepository).findByCorrelationId(correlationId);
        verify(messageMapper).toResponse(message);
    }

    @Test
    void countActiveMessagesByUserId_ShouldReturnCount() {
        // Arrange
        long expectedCount = 5L;
        when(messageRepository.countActiveMessagesByUserId(eq(userId), any(LocalDateTime.class)))
                .thenReturn(expectedCount);

        // Act
        long result = messageService.countActiveMessagesByUserId(userId);

        // Assert
        assertEquals(expectedCount, result);
        verify(messageRepository).countActiveMessagesByUserId(eq(userId), any(LocalDateTime.class));
    }

    @Test
    void markExpiredMessages_ShouldReturnUpdatedCount() {
        // Arrange
        int expectedCount = 3;
        when(messageRepository.markExpiredMessages(any(LocalDateTime.class))).thenReturn(expectedCount);

        // Act
        int result = messageService.markExpiredMessages();

        // Assert
        assertEquals(expectedCount, result);
        verify(messageRepository).markExpiredMessages(any(LocalDateTime.class));
    }

    @Test
    void deleteOldMessages_ShouldReturnDeletedCount() {
        // Arrange
        int expectedCount = 10;
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(30);
        when(messageRepository.deleteMessagesOlderThan(cutoffDate)).thenReturn(expectedCount);

        // Act
        int result = messageService.deleteOldMessages(cutoffDate);

        // Assert
        assertEquals(expectedCount, result);
        verify(messageRepository).deleteMessagesOlderThan(cutoffDate);
    }

    @Test
    void searchMessages_ShouldReturnSearchResults() {
        // Arrange
        String searchText = "login";
        List<Message> messages = Arrays.asList(message);
        Page<Message> messagePage = new PageImpl<>(messages, PageRequest.of(0, 20), 1);
        
        when(messageRepository.findByTitleContainingIgnoreCase(eq(searchText), any(Pageable.class)))
                .thenReturn(messagePage);
        when(messageMapper.toResponse(message)).thenReturn(messageResponse);

        // Act
        MessageListResponse result = messageService.searchMessages(searchText, 0, 20);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getMessages().size());
        assertEquals(1, result.getTotalElements());
        
        verify(messageRepository).findByTitleContainingIgnoreCase(eq(searchText), any(Pageable.class));
        verify(messageMapper).toResponse(message);
    }
}
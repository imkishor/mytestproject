package com.bank.mapper;

import com.bank.dto.request.CreateMessageRequest;
import com.bank.dto.response.MessageResponse;
import com.bank.model.Message;
import org.springframework.stereotype.Component;

/**
 * Mapper component for converting between Message entities and DTOs.
 * 
 * This mapper provides methods to convert between the Message entity
 * and its corresponding request/response DTOs, ensuring proper data
 * transformation and encapsulation.
 */
@Component
public class MessageMapper {

    /**
     * Converts a CreateMessageRequest to a Message entity.
     * 
     * @param request the create message request
     * @return the message entity
     */
    public Message toEntity(CreateMessageRequest request) {
        if (request == null) {
            return null;
        }
        
        Message message = new Message();
        message.setType(request.getType());
        message.setSeverity(request.getSeverity());
        message.setOperation(request.getOperation());
        message.setTitle(request.getTitle());
        message.setContent(request.getContent());
        message.setMetadata(request.getMetadata());
        message.setUserId(request.getUserId());
        message.setSessionId(request.getSessionId());
        message.setCorrelationId(request.getCorrelationId());
        
        return message;
    }

    /**
     * Converts a Message entity to a MessageResponse.
     * 
     * @param message the message entity
     * @return the message response
     */
    public MessageResponse toResponse(Message message) {
        if (message == null) {
            return null;
        }
        
        MessageResponse response = new MessageResponse();
        response.setId(message.getId());
        response.setType(message.getType());
        response.setSeverity(message.getSeverity());
        response.setOperation(message.getOperation());
        response.setTitle(message.getTitle());
        response.setContent(message.getContent());
        response.setMetadata(message.getMetadata());
        response.setUserId(message.getUserId());
        response.setSessionId(message.getSessionId());
        response.setCorrelationId(message.getCorrelationId());
        response.setTimestamp(message.getTimestamp());
        response.setStatus(message.getStatus());
        
        return response;
    }

    /**
     * Updates an existing Message entity with data from a CreateMessageRequest.
     * 
     * @param message the existing message entity
     * @param request the update request
     * @return the updated message entity
     */
    public Message updateEntity(Message message, CreateMessageRequest request) {
        if (message == null || request == null) {
            return message;
        }
        
        if (request.getType() != null) {
            message.setType(request.getType());
        }
        if (request.getSeverity() != null) {
            message.setSeverity(request.getSeverity());
        }
        if (request.getOperation() != null) {
            message.setOperation(request.getOperation());
        }
        if (request.getTitle() != null) {
            message.setTitle(request.getTitle());
        }
        if (request.getContent() != null) {
            message.setContent(request.getContent());
        }
        if (request.getMetadata() != null) {
            message.setMetadata(request.getMetadata());
        }
        if (request.getUserId() != null) {
            message.setUserId(request.getUserId());
        }
        if (request.getSessionId() != null) {
            message.setSessionId(request.getSessionId());
        }
        if (request.getCorrelationId() != null) {
            message.setCorrelationId(request.getCorrelationId());
        }
        
        return message;
    }
}
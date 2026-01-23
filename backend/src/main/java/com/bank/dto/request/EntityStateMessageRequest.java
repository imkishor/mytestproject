package com.bank.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Request DTO for creating entity state notification messages.
 * 
 * This class represents the data required to create messages
 * that notify about entity state changes in the banking system.
 */
public class EntityStateMessageRequest {

    public enum EntityType {
        ACCOUNT, TRANSACTION, USER, CARD, LOAN
    }

    @NotNull(message = "Entity type is required")
    @JsonProperty("entityType")
    private EntityType entityType;

    @NotNull(message = "Entity ID is required")
    @JsonProperty("entityId")
    private UUID entityId;

    @Size(max = 50, message = "Previous state cannot exceed 50 characters")
    @JsonProperty("previousState")
    private String previousState;

    @NotBlank(message = "New state is required")
    @Size(max = 50, message = "New state cannot exceed 50 characters")
    @JsonProperty("newState")
    private String newState;

    @NotBlank(message = "State change description is required")
    @Size(max = 200, message = "State change description cannot exceed 200 characters")
    @JsonProperty("stateChange")
    private String stateChange;

    @Size(max = 500, message = "Change reason cannot exceed 500 characters")
    @JsonProperty("changeReason")
    private String changeReason;

    @JsonProperty("changedBy")
    private UUID changedBy;

    // Constructors
    public EntityStateMessageRequest() {}

    public EntityStateMessageRequest(EntityType entityType, UUID entityId, String newState, String stateChange) {
        this.entityType = entityType;
        this.entityId = entityId;
        this.newState = newState;
        this.stateChange = stateChange;
    }

    // Getters and Setters
    public EntityType getEntityType() {
        return entityType;
    }

    public void setEntityType(EntityType entityType) {
        this.entityType = entityType;
    }

    public UUID getEntityId() {
        return entityId;
    }

    public void setEntityId(UUID entityId) {
        this.entityId = entityId;
    }

    public String getPreviousState() {
        return previousState;
    }

    public void setPreviousState(String previousState) {
        this.previousState = previousState;
    }

    public String getNewState() {
        return newState;
    }

    public void setNewState(String newState) {
        this.newState = newState;
    }

    public String getStateChange() {
        return stateChange;
    }

    public void setStateChange(String stateChange) {
        this.stateChange = stateChange;
    }

    public String getChangeReason() {
        return changeReason;
    }

    public void setChangeReason(String changeReason) {
        this.changeReason = changeReason;
    }

    public UUID getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(UUID changedBy) {
        this.changedBy = changedBy;
    }

    @Override
    public String toString() {
        return "EntityStateMessageRequest{" +
                "entityType=" + entityType +
                ", entityId=" + entityId +
                ", previousState='" + previousState + '\'' +
                ", newState='" + newState + '\'' +
                ", stateChange='" + stateChange + '\'' +
                ", changeReason='" + changeReason + '\'' +
                ", changedBy=" + changedBy +
                '}';
    }
}
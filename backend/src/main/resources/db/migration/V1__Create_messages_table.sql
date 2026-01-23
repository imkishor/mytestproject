-- Create messages table with comprehensive schema for banking message management
-- This migration creates the main messages table with all required fields and indexes

-- Create the messages table
CREATE TABLE messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    type VARCHAR(50) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    operation VARCHAR(50) NOT NULL,
    title VARCHAR(200) NOT NULL,
    content VARCHAR(1000) NOT NULL,
    user_id UUID,
    session_id VARCHAR(100),
    correlation_id UUID,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_modified TIMESTAMP,
    expires_at TIMESTAMP,
    version BIGINT DEFAULT 0,
    
    -- Constraints
    CONSTRAINT chk_message_type CHECK (type IN (
        'AUTHENTICATION', 
        'AUTHORIZATION', 
        'VALIDATION', 
        'OPERATION_CONFIRMATION', 
        'ENTITY_STATE_NOTIFICATION', 
        'SYSTEM_NOTIFICATION', 
        'USER_NOTIFICATION'
    )),
    
    CONSTRAINT chk_severity_level CHECK (severity IN (
        'INFO', 
        'SUCCESS', 
        'WARNING', 
        'ERROR', 
        'CRITICAL'
    )),
    
    CONSTRAINT chk_operation_type CHECK (operation IN (
        'ACCOUNT_CREATION',
        'ACCOUNT_UPDATE',
        'TRANSACTION_PROCESSING',
        'TRANSFER',
        'PAYMENT',
        'LOGIN',
        'LOGOUT',
        'PASSWORD_CHANGE',
        'PROFILE_UPDATE',
        'BALANCE_INQUIRY',
        'STATEMENT_GENERATION'
    )),
    
    CONSTRAINT chk_message_status CHECK (status IN (
        'ACTIVE', 
        'EXPIRED', 
        'ACKNOWLEDGED', 
        'DISMISSED'
    )),
    
    CONSTRAINT chk_title_length CHECK (LENGTH(title) <= 200),
    CONSTRAINT chk_content_length CHECK (LENGTH(content) <= 1000),
    CONSTRAINT chk_session_id_length CHECK (LENGTH(session_id) <= 100)
);

-- Create the message_metadata table for storing key-value metadata
CREATE TABLE message_metadata (
    message_id UUID NOT NULL,
    metadata_key VARCHAR(100) NOT NULL,
    metadata_value VARCHAR(500),
    
    PRIMARY KEY (message_id, metadata_key),
    FOREIGN KEY (message_id) REFERENCES messages(id) ON DELETE CASCADE,
    
    CONSTRAINT chk_metadata_key_length CHECK (LENGTH(metadata_key) <= 100),
    CONSTRAINT chk_metadata_value_length CHECK (LENGTH(metadata_value) <= 500)
);

-- Create indexes for optimal query performance

-- Primary lookup indexes
CREATE INDEX idx_message_type ON messages(type);
CREATE INDEX idx_message_severity ON messages(severity);
CREATE INDEX idx_message_operation ON messages(operation);
CREATE INDEX idx_message_status ON messages(status);

-- User and session indexes
CREATE INDEX idx_message_user_id ON messages(user_id);
CREATE INDEX idx_message_session_id ON messages(session_id);
CREATE INDEX idx_message_correlation_id ON messages(correlation_id);

-- Temporal indexes
CREATE INDEX idx_message_timestamp ON messages(timestamp DESC);
CREATE INDEX idx_message_expires_at ON messages(expires_at) WHERE expires_at IS NOT NULL;
CREATE INDEX idx_message_last_modified ON messages(last_modified) WHERE last_modified IS NOT NULL;

-- Composite indexes for common query patterns
CREATE INDEX idx_message_user_status_timestamp ON messages(user_id, status, timestamp DESC) WHERE user_id IS NOT NULL;
CREATE INDEX idx_message_type_severity_timestamp ON messages(type, severity, timestamp DESC);
CREATE INDEX idx_message_active_not_expired ON messages(status, expires_at, timestamp DESC) 
    WHERE status = 'ACTIVE';

-- Full-text search indexes for title and content
CREATE INDEX idx_message_title_gin ON messages USING gin(to_tsvector('english', title));
CREATE INDEX idx_message_content_gin ON messages USING gin(to_tsvector('english', content));

-- Metadata table indexes
CREATE INDEX idx_message_metadata_key ON message_metadata(metadata_key);
CREATE INDEX idx_message_metadata_value ON message_metadata(metadata_value);

-- Add comments for documentation
COMMENT ON TABLE messages IS 'Main table for storing banking system messages with comprehensive operational support';
COMMENT ON COLUMN messages.id IS 'Unique identifier for the message (UUID)';
COMMENT ON COLUMN messages.type IS 'Type of message (authentication, authorization, validation, etc.)';
COMMENT ON COLUMN messages.severity IS 'Severity level of the message (info, success, warning, error, critical)';
COMMENT ON COLUMN messages.operation IS 'Banking operation that triggered the message';
COMMENT ON COLUMN messages.title IS 'Brief title of the message (max 200 characters)';
COMMENT ON COLUMN messages.content IS 'Detailed message content (max 1000 characters)';
COMMENT ON COLUMN messages.user_id IS 'ID of the user associated with the message';
COMMENT ON COLUMN messages.session_id IS 'Session ID associated with the message';
COMMENT ON COLUMN messages.correlation_id IS 'Correlation ID for tracking related messages';
COMMENT ON COLUMN messages.status IS 'Current status of the message (active, expired, acknowledged, dismissed)';
COMMENT ON COLUMN messages.timestamp IS 'Timestamp when the message was created';
COMMENT ON COLUMN messages.last_modified IS 'Timestamp when the message was last modified';
COMMENT ON COLUMN messages.expires_at IS 'Timestamp when the message expires (optional)';
COMMENT ON COLUMN messages.version IS 'Version number for optimistic locking';

COMMENT ON TABLE message_metadata IS 'Key-value metadata storage for messages';
COMMENT ON COLUMN message_metadata.message_id IS 'Foreign key reference to messages table';
COMMENT ON COLUMN message_metadata.metadata_key IS 'Metadata key (max 100 characters)';
COMMENT ON COLUMN message_metadata.metadata_value IS 'Metadata value (max 500 characters)';
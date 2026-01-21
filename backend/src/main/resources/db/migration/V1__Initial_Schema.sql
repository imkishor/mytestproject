-- Multi-Context File Upload API - Initial Schema
-- PostgreSQL Database Migration Script

-- Create extension for UUID generation
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Create documents table
CREATE TABLE documents (
    document_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    file_name VARCHAR(255) NOT NULL,
    original_file_name VARCHAR(500) NOT NULL,
    file_size BIGINT NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    context_type VARCHAR(20) NOT NULL CHECK (context_type IN ('PAYMENT', 'BENEFICIARY')),
    context_id UUID NOT NULL,
    document_type VARCHAR(50) NOT NULL,
    description VARCHAR(500),
    expiry_date DATE,
    processing_status VARCHAR(20) NOT NULL DEFAULT 'UPLOADING' 
        CHECK (processing_status IN ('UPLOADING', 'PROCESSING', 'COMPLETED', 'FAILED')),
    verification_status VARCHAR(20) NOT NULL DEFAULT 'PENDING' 
        CHECK (verification_status IN ('PENDING', 'APPROVED', 'REJECTED', 'EXPIRED')),
    virus_scan_status VARCHAR(20) NOT NULL DEFAULT 'PENDING' 
        CHECK (virus_scan_status IN ('PENDING', 'CLEAN', 'INFECTED', 'FAILED')),
    processing_progress INTEGER DEFAULT 0 CHECK (processing_progress >= 0 AND processing_progress <= 100),
    processing_messages VARCHAR(1000),
    uploaded_by VARCHAR(100) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_hash VARCHAR(64),
    encrypted BOOLEAN DEFAULT FALSE,
    encryption_key_id VARCHAR(100),
    uploaded_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP WITH TIME ZONE
);

-- Create indexes for documents table
CREATE INDEX idx_document_context ON documents(context_type, context_id);
CREATE INDEX idx_document_uploaded_by ON documents(uploaded_by);
CREATE INDEX idx_document_status ON documents(processing_status, verification_status);
CREATE INDEX idx_document_uploaded_at ON documents(uploaded_at);
CREATE INDEX idx_document_virus_scan ON documents(virus_scan_status);
CREATE INDEX idx_document_expiry ON documents(expiry_date) WHERE expiry_date IS NOT NULL;
CREATE INDEX idx_document_deleted ON documents(deleted_at) WHERE deleted_at IS NOT NULL;
CREATE INDEX idx_document_file_hash ON documents(file_hash) WHERE file_hash IS NOT NULL;

-- Create audit_logs table
CREATE TABLE audit_logs (
    audit_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    document_id UUID,
    context_type VARCHAR(20) NOT NULL CHECK (context_type IN ('PAYMENT', 'BENEFICIARY')),
    context_id UUID NOT NULL,
    action VARCHAR(20) NOT NULL CHECK (action IN ('UPLOAD', 'DOWNLOAD', 'DELETE', 'VIEW', 'APPROVE', 'REJECT')),
    user_id VARCHAR(100) NOT NULL,
    timestamp TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ip_address VARCHAR(45) NOT NULL,
    user_agent VARCHAR(500),
    session_id VARCHAR(255),
    details JSONB,
    result VARCHAR(500),
    success BOOLEAN DEFAULT TRUE,
    error_message VARCHAR(1000),
    FOREIGN KEY (document_id) REFERENCES documents(document_id) ON DELETE SET NULL
);

-- Create indexes for audit_logs table
CREATE INDEX idx_audit_context ON audit_logs(context_type, context_id);
CREATE INDEX idx_audit_user ON audit_logs(user_id);
CREATE INDEX idx_audit_timestamp ON audit_logs(timestamp);
CREATE INDEX idx_audit_action ON audit_logs(action);
CREATE INDEX idx_audit_document ON audit_logs(document_id) WHERE document_id IS NOT NULL;
CREATE INDEX idx_audit_success ON audit_logs(success);
CREATE INDEX idx_audit_ip_address ON audit_logs(ip_address);

-- Create trigger to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_documents_updated_at 
    BEFORE UPDATE ON documents 
    FOR EACH ROW 
    EXECUTE FUNCTION update_updated_at_column();

-- Create function to clean up expired documents
CREATE OR REPLACE FUNCTION cleanup_expired_documents()
RETURNS INTEGER AS $$
DECLARE
    deleted_count INTEGER;
BEGIN
    UPDATE documents 
    SET deleted_at = CURRENT_TIMESTAMP 
    WHERE expiry_date < CURRENT_DATE 
      AND deleted_at IS NULL;
    
    GET DIAGNOSTICS deleted_count = ROW_COUNT;
    
    INSERT INTO audit_logs (context_type, context_id, action, user_id, ip_address, result, details)
    SELECT 
        context_type,
        context_id,
        'DELETE',
        'SYSTEM',
        '127.0.0.1',
        'Document expired and automatically deleted',
        jsonb_build_object('reason', 'expired', 'deleted_count', deleted_count)
    FROM documents 
    WHERE deleted_at = CURRENT_TIMESTAMP 
    LIMIT 1;
    
    RETURN deleted_count;
END;
$$ LANGUAGE plpgsql;

-- Create function to get document statistics
CREATE OR REPLACE FUNCTION get_document_statistics()
RETURNS TABLE (
    context_type VARCHAR(20),
    total_documents BIGINT,
    pending_documents BIGINT,
    approved_documents BIGINT,
    rejected_documents BIGINT,
    total_size_bytes BIGINT
) AS $$
BEGIN
    RETURN QUERY
    SELECT 
        d.context_type,
        COUNT(*) as total_documents,
        COUNT(*) FILTER (WHERE d.verification_status = 'PENDING') as pending_documents,
        COUNT(*) FILTER (WHERE d.verification_status = 'APPROVED') as approved_documents,
        COUNT(*) FILTER (WHERE d.verification_status = 'REJECTED') as rejected_documents,
        COALESCE(SUM(d.file_size), 0) as total_size_bytes
    FROM documents d
    WHERE d.deleted_at IS NULL
    GROUP BY d.context_type;
END;
$$ LANGUAGE plpgsql;

-- Insert sample configuration data (for testing purposes)
-- This would typically be managed through application configuration

-- Create a view for active documents (not deleted)
CREATE VIEW active_documents AS
SELECT *
FROM documents
WHERE deleted_at IS NULL;

-- Create a view for document summary
CREATE VIEW document_summary AS
SELECT 
    document_id,
    original_file_name,
    file_size,
    context_type,
    context_id,
    document_type,
    processing_status,
    verification_status,
    virus_scan_status,
    uploaded_by,
    uploaded_at,
    CASE 
        WHEN expiry_date IS NOT NULL AND expiry_date < CURRENT_DATE THEN true
        ELSE false
    END as is_expired
FROM active_documents;

-- Grant permissions (adjust as needed for your environment)
-- GRANT SELECT, INSERT, UPDATE, DELETE ON documents TO fileupload_app;
-- GRANT SELECT, INSERT ON audit_logs TO fileupload_app;
-- GRANT USAGE ON SCHEMA public TO fileupload_app;
-- GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO fileupload_app;

-- Add comments for documentation
COMMENT ON TABLE documents IS 'Stores metadata for uploaded documents in payment and beneficiary contexts';
COMMENT ON TABLE audit_logs IS 'Audit trail for all document-related operations';
COMMENT ON COLUMN documents.context_type IS 'Type of context: PAYMENT or BENEFICIARY';
COMMENT ON COLUMN documents.context_id IS 'ID of the payment or beneficiary entity';
COMMENT ON COLUMN documents.file_hash IS 'SHA-256 hash of the file for duplicate detection';
COMMENT ON COLUMN documents.encrypted IS 'Whether the file is encrypted at rest';
COMMENT ON COLUMN audit_logs.details IS 'JSON object containing additional operation details';

-- Create indexes for performance optimization
CREATE INDEX CONCURRENTLY idx_documents_context_status 
    ON documents(context_type, context_id, verification_status) 
    WHERE deleted_at IS NULL;

CREATE INDEX CONCURRENTLY idx_audit_logs_timestamp_desc 
    ON audit_logs(timestamp DESC);

-- Analyze tables for query optimization
ANALYZE documents;
ANALYZE audit_logs;
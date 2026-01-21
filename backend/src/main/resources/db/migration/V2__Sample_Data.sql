-- Sample data for testing and development
-- This migration adds test data for the file upload system

-- Insert sample documents for testing
-- Note: In a real system, these would be created through the API

-- Sample payment documents
INSERT INTO documents (
    document_id,
    file_name,
    original_file_name,
    file_size,
    content_type,
    context_type,
    context_id,
    document_type,
    description,
    processing_status,
    verification_status,
    virus_scan_status,
    processing_progress,
    uploaded_by,
    file_path,
    file_hash,
    uploaded_at
) VALUES 
(
    uuid_generate_v4(),
    'invoice_20240101_12345.pdf',
    'invoice_20240101.pdf',
    245760,
    'application/pdf',
    'PAYMENT',
    uuid_generate_v4(),
    'invoice',
    'Invoice for payment processing',
    'COMPLETED',
    'APPROVED',
    'CLEAN',
    100,
    'user',
    '/var/lib/fileupload/payments/invoice_20240101_12345.pdf',
    'a1b2c3d4e5f6789012345678901234567890abcdef1234567890abcdef123456',
    CURRENT_TIMESTAMP - INTERVAL '2 days'
),
(
    uuid_generate_v4(),
    'receipt_20240102_67890.pdf',
    'receipt_20240102.pdf',
    189432,
    'application/pdf',
    'PAYMENT',
    uuid_generate_v4(),
    'receipt',
    'Payment receipt',
    'COMPLETED',
    'PENDING',
    'CLEAN',
    100,
    'user',
    '/var/lib/fileupload/payments/receipt_20240102_67890.pdf',
    'b2c3d4e5f6789012345678901234567890abcdef1234567890abcdef1234567',
    CURRENT_TIMESTAMP - INTERVAL '1 day'
);

-- Sample beneficiary documents
INSERT INTO documents (
    document_id,
    file_name,
    original_file_name,
    file_size,
    content_type,
    context_type,
    context_id,
    document_type,
    description,
    expiry_date,
    processing_status,
    verification_status,
    virus_scan_status,
    processing_progress,
    uploaded_by,
    file_path,
    file_hash,
    uploaded_at
) VALUES 
(
    uuid_generate_v4(),
    'passport_scan_20240103.pdf',
    'passport_scan.pdf',
    512000,
    'application/pdf',
    'BENEFICIARY',
    uuid_generate_v4(),
    'identity_proof',
    'Passport copy for identity verification',
    '2029-12-31',
    'COMPLETED',
    'APPROVED',
    'CLEAN',
    100,
    'user',
    '/var/lib/fileupload/beneficiaries/passport_scan_20240103.pdf',
    'c3d4e5f6789012345678901234567890abcdef1234567890abcdef12345678',
    CURRENT_TIMESTAMP - INTERVAL '3 hours'
),
(
    uuid_generate_v4(),
    'utility_bill_20240103.pdf',
    'utility_bill.pdf',
    387654,
    'application/pdf',
    'BENEFICIARY',
    uuid_generate_v4(),
    'address_proof',
    'Utility bill for address verification',
    '2024-12-31',
    'COMPLETED',
    'PENDING',
    'CLEAN',
    100,
    'user',
    '/var/lib/fileupload/beneficiaries/utility_bill_20240103.pdf',
    'd4e5f6789012345678901234567890abcdef1234567890abcdef123456789',
    CURRENT_TIMESTAMP - INTERVAL '1 hour'
);

-- Insert corresponding audit log entries
INSERT INTO audit_logs (
    document_id,
    context_type,
    context_id,
    action,
    user_id,
    ip_address,
    user_agent,
    details,
    result,
    success
) 
SELECT 
    d.document_id,
    d.context_type,
    d.context_id,
    'UPLOAD',
    d.uploaded_by,
    '192.168.1.100',
    'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
    jsonb_build_object(
        'fileName', d.original_file_name,
        'fileSize', d.file_size,
        'contentType', d.content_type,
        'documentType', d.document_type
    ),
    'File uploaded successfully',
    true
FROM documents d;

-- Insert some sample audit entries for document views
INSERT INTO audit_logs (
    document_id,
    context_type,
    context_id,
    action,
    user_id,
    timestamp,
    ip_address,
    details,
    result,
    success
)
SELECT 
    d.document_id,
    d.context_type,
    d.context_id,
    'VIEW',
    'admin',
    d.uploaded_at + INTERVAL '30 minutes',
    '192.168.1.101',
    jsonb_build_object('fileName', d.original_file_name),
    'Document viewed successfully',
    true
FROM documents d
WHERE d.verification_status = 'APPROVED';

-- Insert sample approval audit entries
INSERT INTO audit_logs (
    document_id,
    context_type,
    context_id,
    action,
    user_id,
    timestamp,
    ip_address,
    details,
    result,
    success
)
SELECT 
    d.document_id,
    d.context_type,
    d.context_id,
    'APPROVE',
    'admin',
    d.uploaded_at + INTERVAL '1 hour',
    '192.168.1.101',
    jsonb_build_object(
        'fileName', d.original_file_name,
        'reason', 'Document meets all requirements'
    ),
    'Document approved',
    true
FROM documents d
WHERE d.verification_status = 'APPROVED';

-- Create some sample failed operations for testing
INSERT INTO audit_logs (
    context_type,
    context_id,
    action,
    user_id,
    timestamp,
    ip_address,
    details,
    result,
    success,
    error_message
) VALUES 
(
    'PAYMENT',
    uuid_generate_v4(),
    'UPLOAD',
    'user',
    CURRENT_TIMESTAMP - INTERVAL '6 hours',
    '192.168.1.102',
    jsonb_build_object(
        'fileName', 'large_file.pdf',
        'fileSize', 52428800,
        'attemptedDocumentType', 'invoice'
    ),
    'Upload failed',
    false,
    'File size exceeds maximum allowed limit'
),
(
    'BENEFICIARY',
    uuid_generate_v4(),
    'UPLOAD',
    'user',
    CURRENT_TIMESTAMP - INTERVAL '4 hours',
    '192.168.1.103',
    jsonb_build_object(
        'fileName', 'suspicious_file.exe',
        'fileSize', 1024000,
        'attemptedDocumentType', 'identity_proof'
    ),
    'Upload failed',
    false,
    'Unsupported file type'
);

-- Update statistics
ANALYZE documents;
ANALYZE audit_logs;

-- Add some comments for the sample data
COMMENT ON TABLE documents IS 'Sample data includes test documents for both payment and beneficiary contexts';
COMMENT ON TABLE audit_logs IS 'Sample audit entries demonstrate successful uploads, views, approvals, and failed operations';
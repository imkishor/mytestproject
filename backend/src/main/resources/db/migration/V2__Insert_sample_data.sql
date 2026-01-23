-- Insert sample data for testing and demonstration purposes
-- This migration adds sample messages covering various operational scenarios

-- Insert sample authentication messages
INSERT INTO messages (id, type, severity, operation, title, content, user_id, correlation_id, status, timestamp) VALUES
('550e8400-e29b-41d4-a716-446655440001', 'AUTHENTICATION', 'SUCCESS', 'LOGIN', 'Login Successful', 'User john.doe has been successfully authenticated.', '123e4567-e89b-12d3-a456-426614174001', '550e8400-e29b-41d4-a716-446655440101', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '1 hour'),
('550e8400-e29b-41d4-a716-446655440002', 'AUTHENTICATION', 'ERROR', 'LOGIN', 'Login Failed', 'Authentication failed for user jane.smith. Invalid credentials.', '123e4567-e89b-12d3-a456-426614174002', '550e8400-e29b-41d4-a716-446655440102', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '30 minutes'),
('550e8400-e29b-41d4-a716-446655440003', 'AUTHENTICATION', 'CRITICAL', 'LOGIN', 'Account Locked', 'User account bob.wilson has been locked due to multiple failed authentication attempts.', '123e4567-e89b-12d3-a456-426614174003', '550e8400-e29b-41d4-a716-446655440103', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '15 minutes');

-- Insert sample authorization messages
INSERT INTO messages (id, type, severity, operation, title, content, user_id, correlation_id, status, timestamp) VALUES
('550e8400-e29b-41d4-a716-446655440004', 'AUTHORIZATION', 'SUCCESS', 'TRANSFER', 'Transfer Authorized', 'Access granted to perform transfer on account 1234567890.', '123e4567-e89b-12d3-a456-426614174001', '550e8400-e29b-41d4-a716-446655440104', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '45 minutes'),
('550e8400-e29b-41d4-a716-446655440005', 'AUTHORIZATION', 'ERROR', 'BALANCE_INQUIRY', 'Access Denied', 'Access denied to perform balance inquiry on account 9876543210. Insufficient permissions.', '123e4567-e89b-12d3-a456-426614174002', '550e8400-e29b-41d4-a716-446655440105', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '20 minutes');

-- Insert sample validation messages
INSERT INTO messages (id, type, severity, operation, title, content, user_id, correlation_id, status, timestamp) VALUES
('550e8400-e29b-41d4-a716-446655440006', 'VALIDATION', 'ERROR', 'PROFILE_UPDATE', 'Validation Error: Email Address', 'Validation failed for field email. Errors: Invalid email format (EMAIL_INVALID)', '123e4567-e89b-12d3-a456-426614174002', '550e8400-e29b-41d4-a716-446655440106', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '10 minutes'),
('550e8400-e29b-41d4-a716-446655440007', 'VALIDATION', 'ERROR', 'ACCOUNT_CREATION', 'Validation Error: Phone Number', 'Validation failed for field phoneNumber. Errors: Phone number must be 10 digits (PHONE_INVALID)', '123e4567-e89b-12d3-a456-426614174003', '550e8400-e29b-41d4-a716-446655440107', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '5 minutes');

-- Insert sample operation confirmation messages
INSERT INTO messages (id, type, severity, operation, title, content, user_id, correlation_id, status, timestamp) VALUES
('550e8400-e29b-41d4-a716-446655440008', 'OPERATION_CONFIRMATION', 'SUCCESS', 'TRANSFER', 'Transfer Completed', 'Operation Transfer has been completed successfully.', '123e4567-e89b-12d3-a456-426614174001', '550e8400-e29b-41d4-a716-446655440108', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '2 hours'),
('550e8400-e29b-41d4-a716-446655440009', 'OPERATION_CONFIRMATION', 'ERROR', 'PAYMENT', 'Payment Failed', 'Operation Payment has failed to complete.', '123e4567-e89b-12d3-a456-426614174002', '550e8400-e29b-41d4-a716-446655440109', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '1 hour'),
('550e8400-e29b-41d4-a716-446655440010', 'OPERATION_CONFIRMATION', 'INFO', 'TRANSACTION_PROCESSING', 'Transaction Processing Pending', 'Operation Transaction Processing is currently pending and will be processed shortly.', '123e4567-e89b-12d3-a456-426614174003', '550e8400-e29b-41d4-a716-446655440110', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '30 minutes');

-- Insert sample entity state notification messages
INSERT INTO messages (id, type, severity, operation, title, content, user_id, correlation_id, status, timestamp) VALUES
('550e8400-e29b-41d4-a716-446655440011', 'ENTITY_STATE_NOTIFICATION', 'INFO', 'ACCOUNT_UPDATE', 'Account State Changed', 'Account (ID: 123e4567-e89b-12d3-a456-426614174001) state changed: Account status updated to active. New state: ACTIVE', '123e4567-e89b-12d3-a456-426614174001', '550e8400-e29b-41d4-a716-446655440111', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '3 hours'),
('550e8400-e29b-41d4-a716-446655440012', 'ENTITY_STATE_NOTIFICATION', 'INFO', 'TRANSACTION_PROCESSING', 'Transaction State Changed', 'Transaction (ID: 456e7890-e89b-12d3-a456-426614174002) state changed: Transaction completed successfully. New state: COMPLETED', '123e4567-e89b-12d3-a456-426614174002', '550e8400-e29b-41d4-a716-446655440112', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '2 hours');

-- Insert sample system notification messages
INSERT INTO messages (id, type, severity, operation, title, content, correlation_id, status, timestamp) VALUES
('550e8400-e29b-41d4-a716-446655440013', 'SYSTEM_NOTIFICATION', 'WARNING', 'ACCOUNT_UPDATE', 'System Maintenance Notice', 'Scheduled system maintenance will occur tonight from 2:00 AM to 4:00 AM EST.', '550e8400-e29b-41d4-a716-446655440113', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '4 hours'),
('550e8400-e29b-41d4-a716-446655440014', 'SYSTEM_NOTIFICATION', 'INFO', 'PROFILE_UPDATE', 'Security Update', 'New security features have been added to enhance your account protection.', '550e8400-e29b-41d4-a716-446655440114', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '6 hours');

-- Insert sample user notification messages
INSERT INTO messages (id, type, severity, operation, title, content, user_id, correlation_id, status, timestamp) VALUES
('550e8400-e29b-41d4-a716-446655440015', 'USER_NOTIFICATION', 'INFO', 'STATEMENT_GENERATION', 'Monthly Statement Ready', 'Your monthly account statement for December 2024 is now available for download.', '123e4567-e89b-12d3-a456-426614174001', '550e8400-e29b-41d4-a716-446655440115', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '1 day'),
('550e8400-e29b-41d4-a716-446655440016', 'USER_NOTIFICATION', 'WARNING', 'PASSWORD_CHANGE', 'Password Expiration Notice', 'Your password will expire in 7 days. Please update your password to maintain account security.', '123e4567-e89b-12d3-a456-426614174002', '550e8400-e29b-41d4-a716-446655440116', 'ACTIVE', CURRENT_TIMESTAMP - INTERVAL '12 hours');

-- Insert sample metadata for some messages
INSERT INTO message_metadata (message_id, metadata_key, metadata_value) VALUES
-- Authentication message metadata
('550e8400-e29b-41d4-a716-446655440001', 'username', 'john.doe'),
('550e8400-e29b-41d4-a716-446655440001', 'authenticationResult', 'SUCCESS'),
('550e8400-e29b-41d4-a716-446655440001', 'ipAddress', '192.168.1.100'),

('550e8400-e29b-41d4-a716-446655440002', 'username', 'jane.smith'),
('550e8400-e29b-41d4-a716-446655440002', 'authenticationResult', 'FAILURE'),
('550e8400-e29b-41d4-a716-446655440002', 'failureReason', 'Invalid credentials'),
('550e8400-e29b-41d4-a716-446655440002', 'attemptCount', '3'),
('550e8400-e29b-41d4-a716-446655440002', 'ipAddress', '192.168.1.101'),

-- Authorization message metadata
('550e8400-e29b-41d4-a716-446655440004', 'resource', 'account:1234567890'),
('550e8400-e29b-41d4-a716-446655440004', 'action', 'transfer'),
('550e8400-e29b-41d4-a716-446655440004', 'authorizationResult', 'GRANTED'),

('550e8400-e29b-41d4-a716-446655440005', 'resource', 'account:9876543210'),
('550e8400-e29b-41d4-a716-446655440005', 'action', 'balance_inquiry'),
('550e8400-e29b-41d4-a716-446655440005', 'authorizationResult', 'DENIED'),
('550e8400-e29b-41d4-a716-446655440005', 'requiredPermissions', 'ACCOUNT_READ,BALANCE_VIEW'),

-- Validation message metadata
('550e8400-e29b-41d4-a716-446655440006', 'fieldName', 'email'),
('550e8400-e29b-41d4-a716-446655440006', 'errorCount', '1'),
('550e8400-e29b-41d4-a716-446655440006', 'error_0_code', 'EMAIL_INVALID'),
('550e8400-e29b-41d4-a716-446655440006', 'error_0_message', 'Invalid email format'),
('550e8400-e29b-41d4-a716-446655440006', 'error_0_rejectedValue', 'invalid-email'),

-- Operation confirmation metadata
('550e8400-e29b-41d4-a716-446655440008', 'operationId', '789e0123-e89b-12d3-a456-426614174001'),
('550e8400-e29b-41d4-a716-446655440008', 'operationType', 'TRANSFER'),
('550e8400-e29b-41d4-a716-446655440008', 'operationStatus', 'COMPLETED'),
('550e8400-e29b-41d4-a716-446655440008', 'amount', '1500.00'),
('550e8400-e29b-41d4-a716-446655440008', 'currency', 'USD'),
('550e8400-e29b-41d4-a716-446655440008', 'accountNumber', '1234567890'),
('550e8400-e29b-41d4-a716-446655440008', 'referenceNumber', 'TXN-2024-001'),

-- Entity state notification metadata
('550e8400-e29b-41d4-a716-446655440011', 'entityType', 'ACCOUNT'),
('550e8400-e29b-41d4-a716-446655440011', 'entityId', '123e4567-e89b-12d3-a456-426614174001'),
('550e8400-e29b-41d4-a716-446655440011', 'previousState', 'PENDING'),
('550e8400-e29b-41d4-a716-446655440011', 'newState', 'ACTIVE'),
('550e8400-e29b-41d4-a716-446655440011', 'stateChange', 'Account status updated to active'),
('550e8400-e29b-41d4-a716-446655440011', 'changeReason', 'KYC verification completed');

-- Add some expired and acknowledged messages for testing
INSERT INTO messages (id, type, severity, operation, title, content, user_id, correlation_id, status, timestamp, expires_at) VALUES
('550e8400-e29b-41d4-a716-446655440017', 'USER_NOTIFICATION', 'INFO', 'PROFILE_UPDATE', 'Profile Update Reminder', 'Please update your profile information to keep your account current.', '123e4567-e89b-12d3-a456-426614174001', '550e8400-e29b-41d4-a716-446655440117', 'EXPIRED', CURRENT_TIMESTAMP - INTERVAL '2 days', CURRENT_TIMESTAMP - INTERVAL '1 day'),
('550e8400-e29b-41d4-a716-446655440018', 'OPERATION_CONFIRMATION', 'SUCCESS', 'PAYMENT', 'Payment Confirmed', 'Your payment has been processed successfully.', '123e4567-e89b-12d3-a456-426614174002', '550e8400-e29b-41d4-a716-446655440118', 'ACKNOWLEDGED', CURRENT_TIMESTAMP - INTERVAL '3 days');

-- Update last_modified for some messages
UPDATE messages 
SET last_modified = timestamp + INTERVAL '5 minutes' 
WHERE id IN ('550e8400-e29b-41d4-a716-446655440017', '550e8400-e29b-41d4-a716-446655440018');
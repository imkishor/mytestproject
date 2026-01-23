import { http, HttpResponse } from 'msw';
import {
  MessageResponse,
  MessageListResponse,
  CreateMessageRequest,
  AuthenticationMessageRequest,
  AuthorizationMessageRequest,
  ValidationMessageRequest,
  OperationConfirmationMessageRequest,
  EntityStateMessageRequest,
  ErrorResponse,
  MessageType,
  SeverityLevel,
  OperationType,
} from '@/types/api';

// Mock data
const generateMockMessage = (overrides: Partial<MessageResponse> = {}): MessageResponse => {
  const baseMessage: MessageResponse = {
    id: `msg-${Math.random().toString(36).substr(2, 9)}`,
    type: 'AUTHENTICATION',
    severity: 'INFO',
    operation: 'LOGIN',
    title: 'Login Successful',
    content: 'User has successfully logged into the banking system.',
    timestamp: new Date().toISOString(),
    status: 'ACTIVE',
    userId: `user-${Math.random().toString(36).substr(2, 9)}`,
    sessionId: `session-${Math.random().toString(36).substr(2, 9)}`,
    correlationId: `corr-${Math.random().toString(36).substr(2, 9)}`,
    metadata: {
      ipAddress: '192.168.1.100',
      userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
    },
  };
  
  return { ...baseMessage, ...overrides };
};

// Sample messages for different scenarios
const sampleMessages: MessageResponse[] = [
  generateMockMessage({
    id: '1',
    type: 'AUTHENTICATION',
    severity: 'SUCCESS',
    operation: 'LOGIN',
    title: 'Login Successful',
    content: 'Welcome back! You have successfully logged into your banking account.',
    timestamp: new Date(Date.now() - 5 * 60 * 1000).toISOString(), // 5 minutes ago
  }),
  generateMockMessage({
    id: '2',
    type: 'AUTHORIZATION',
    severity: 'ERROR',
    operation: 'TRANSFER',
    title: 'Transfer Authorization Failed',
    content: 'You do not have sufficient permissions to perform this transfer operation.',
    timestamp: new Date(Date.now() - 15 * 60 * 1000).toISOString(), // 15 minutes ago
  }),
  generateMockMessage({
    id: '3',
    type: 'VALIDATION',
    severity: 'WARNING',
    operation: 'ACCOUNT_UPDATE',
    title: 'Validation Warning',
    content: 'Some fields in your account update request contain potentially invalid data.',
    timestamp: new Date(Date.now() - 30 * 60 * 1000).toISOString(), // 30 minutes ago
  }),
  generateMockMessage({
    id: '4',
    type: 'OPERATION_CONFIRMATION',
    severity: 'SUCCESS',
    operation: 'PAYMENT',
    title: 'Payment Processed',
    content: 'Your payment of $250.00 to John Doe has been successfully processed.',
    timestamp: new Date(Date.now() - 60 * 60 * 1000).toISOString(), // 1 hour ago
    metadata: {
      amount: 250.00,
      currency: 'USD',
      recipient: 'John Doe',
      referenceNumber: 'PAY-2024-001234',
    },
  }),
  generateMockMessage({
    id: '5',
    type: 'ENTITY_STATE_NOTIFICATION',
    severity: 'INFO',
    operation: 'ACCOUNT_UPDATE',
    title: 'Account Status Updated',
    content: 'Your account status has been updated from PENDING to ACTIVE.',
    timestamp: new Date(Date.now() - 2 * 60 * 60 * 1000).toISOString(), // 2 hours ago
  }),
  generateMockMessage({
    id: '6',
    type: 'AUTHENTICATION',
    severity: 'CRITICAL',
    operation: 'LOGIN',
    title: 'Multiple Failed Login Attempts',
    content: 'Your account has been temporarily locked due to multiple failed login attempts.',
    timestamp: new Date(Date.now() - 3 * 60 * 60 * 1000).toISOString(), // 3 hours ago
  }),
];

// Utility function to filter messages
const filterMessages = (messages: MessageResponse[], params: URLSearchParams): MessageResponse[] => {
  let filtered = [...messages];
  
  const type = params.get('type') as MessageType;
  const severity = params.get('severity') as SeverityLevel;
  const operation = params.get('operation') as OperationType;
  
  if (type) {
    filtered = filtered.filter(msg => msg.type === type);
  }
  
  if (severity) {
    filtered = filtered.filter(msg => msg.severity === severity);
  }
  
  if (operation) {
    filtered = filtered.filter(msg => msg.operation === operation);
  }
  
  return filtered;
};

// Utility function to paginate messages
const paginateMessages = (messages: MessageResponse[], page: number, size: number) => {
  const startIndex = page * size;
  const endIndex = startIndex + size;
  const paginatedMessages = messages.slice(startIndex, endIndex);
  
  return {
    messages: paginatedMessages,
    totalElements: messages.length,
    totalPages: Math.ceil(messages.length / size),
    currentPage: page,
    pageSize: size,
  };
};

// Error response helper
const createErrorResponse = (status: number, error: string, message: string, path?: string): ErrorResponse => ({
  error,
  message,
  details: `Mock API error for testing purposes`,
  timestamp: new Date().toISOString(),
  path,
  status,
  correlationId: `err-${Math.random().toString(36).substr(2, 9)}`,
});

// MSW Handlers
export const handlers = [
  // Get messages with filtering and pagination
  http.get('*/messages', ({ request }) => {
    const url = new URL(request.url);
    const params = url.searchParams;
    
    // Simulate network delay
    const delay = Math.random() * 500 + 200; // 200-700ms
    
    return new Promise((resolve) => {
      setTimeout(() => {
        try {
          const page = parseInt(params.get('page') || '0');
          const size = parseInt(params.get('size') || '20');
          
          // Validate pagination parameters
          if (page < 0 || size < 1 || size > 100) {
            resolve(
              HttpResponse.json(
                createErrorResponse(400, 'INVALID_PARAMETERS', 'Invalid pagination parameters'),
                { status: 400 }
              )
            );
            return;
          }
          
          const filteredMessages = filterMessages(sampleMessages, params);
          const paginatedResult = paginateMessages(filteredMessages, page, size);
          
          resolve(HttpResponse.json(paginatedResult));
        } catch (error) {
          resolve(
            HttpResponse.json(
              createErrorResponse(500, 'INTERNAL_ERROR', 'Internal server error'),
              { status: 500 }
            )
          );
        }
      }, delay);
    });
  }),
  
  // Get message by ID
  http.get('*/messages/:messageId', ({ params }) => {
    const { messageId } = params;
    const message = sampleMessages.find(msg => msg.id === messageId);
    
    if (!message) {
      return HttpResponse.json(
        createErrorResponse(404, 'MESSAGE_NOT_FOUND', `Message with ID ${messageId} not found`),
        { status: 404 }
      );
    }
    
    return HttpResponse.json(message);
  }),
  
  // Create message
  http.post('*/messages', async ({ request }) => {
    try {
      const body = await request.json() as CreateMessageRequest;
      
      // Validate required fields
      if (!body.type || !body.severity || !body.operation || !body.title || !body.content) {
        return HttpResponse.json(
          createErrorResponse(400, 'VALIDATION_ERROR', 'Missing required fields'),
          { status: 400 }
        );
      }
      
      const newMessage = generateMockMessage({
        type: body.type,
        severity: body.severity,
        operation: body.operation,
        title: body.title,
        content: body.content,
        metadata: body.metadata,
        userId: body.userId,
        sessionId: body.sessionId,
        correlationId: body.correlationId,
      });
      
      // Add to sample messages (in real app, this would persist to database)
      sampleMessages.unshift(newMessage);
      
      return HttpResponse.json(newMessage, { status: 201 });
    } catch (error) {
      return HttpResponse.json(
        createErrorResponse(400, 'INVALID_JSON', 'Invalid JSON in request body'),
        { status: 400 }
      );
    }
  }),
  
  // Create authentication message
  http.post('*/messages/factory/authentication', async ({ request }) => {
    try {
      const body = await request.json() as AuthenticationMessageRequest;
      
      if (!body.authenticationResult || !body.username) {
        return HttpResponse.json(
          createErrorResponse(400, 'VALIDATION_ERROR', 'Missing required authentication fields'),
          { status: 400 }
        );
      }
      
      const severity: SeverityLevel = body.authenticationResult === 'SUCCESS' ? 'SUCCESS' : 'ERROR';
      const title = `Authentication ${body.authenticationResult.toLowerCase()}`;
      const content = body.authenticationResult === 'SUCCESS' 
        ? `User ${body.username} successfully authenticated`
        : `Authentication failed for user ${body.username}: ${body.failureReason || 'Invalid credentials'}`;
      
      const newMessage = generateMockMessage({
        type: 'AUTHENTICATION',
        severity,
        operation: 'LOGIN',
        title,
        content,
        metadata: {
          username: body.username,
          result: body.authenticationResult,
          attemptCount: body.attemptCount,
          ipAddress: body.ipAddress,
        },
      });
      
      sampleMessages.unshift(newMessage);
      return HttpResponse.json(newMessage, { status: 201 });
    } catch (error) {
      return HttpResponse.json(
        createErrorResponse(400, 'INVALID_JSON', 'Invalid JSON in request body'),
        { status: 400 }
      );
    }
  }),
  
  // Create authorization message
  http.post('*/messages/factory/authorization', async ({ request }) => {
    try {
      const body = await request.json() as AuthorizationMessageRequest;
      
      if (!body.authorizationResult || !body.resource || !body.action) {
        return HttpResponse.json(
          createErrorResponse(400, 'VALIDATION_ERROR', 'Missing required authorization fields'),
          { status: 400 }
        );
      }
      
      const severity: SeverityLevel = body.authorizationResult === 'GRANTED' ? 'SUCCESS' : 'ERROR';
      const title = `Authorization ${body.authorizationResult.toLowerCase()}`;
      const content = body.authorizationResult === 'GRANTED'
        ? `Access granted to ${body.resource} for action: ${body.action}`
        : `Access denied to ${body.resource} for action: ${body.action}`;
      
      const newMessage = generateMockMessage({
        type: 'AUTHORIZATION',
        severity,
        operation: 'ACCOUNT_UPDATE', // Default operation
        title,
        content,
        userId: body.userId,
        metadata: {
          resource: body.resource,
          action: body.action,
          result: body.authorizationResult,
          requiredPermissions: body.requiredPermissions,
        },
      });
      
      sampleMessages.unshift(newMessage);
      return HttpResponse.json(newMessage, { status: 201 });
    } catch (error) {
      return HttpResponse.json(
        createErrorResponse(400, 'INVALID_JSON', 'Invalid JSON in request body'),
        { status: 400 }
      );
    }
  }),
  
  // Create validation message
  http.post('*/messages/factory/validation', async ({ request }) => {
    try {
      const body = await request.json() as ValidationMessageRequest;
      
      if (!body.fieldName || !body.validationErrors || body.validationErrors.length === 0) {
        return HttpResponse.json(
          createErrorResponse(400, 'VALIDATION_ERROR', 'Missing required validation fields'),
          { status: 400 }
        );
      }
      
      const title = `Validation Error: ${body.fieldName}`;
      const content = body.validationErrors.map(err => err.errorMessage).join('; ');
      
      const newMessage = generateMockMessage({
        type: 'VALIDATION',
        severity: 'ERROR',
        operation: 'ACCOUNT_UPDATE', // Default operation
        title,
        content,
        metadata: {
          fieldName: body.fieldName,
          validationErrors: body.validationErrors,
          formId: body.formId,
        },
      });
      
      sampleMessages.unshift(newMessage);
      return HttpResponse.json(newMessage, { status: 201 });
    } catch (error) {
      return HttpResponse.json(
        createErrorResponse(400, 'INVALID_JSON', 'Invalid JSON in request body'),
        { status: 400 }
      );
    }
  }),
  
  // Create operation confirmation message
  http.post('*/messages/factory/operation-confirmation', async ({ request }) => {
    try {
      const body = await request.json() as OperationConfirmationMessageRequest;
      
      if (!body.operationId || !body.operationType || !body.status) {
        return HttpResponse.json(
          createErrorResponse(400, 'VALIDATION_ERROR', 'Missing required operation confirmation fields'),
          { status: 400 }
        );
      }
      
      const severity: SeverityLevel = body.status === 'COMPLETED' ? 'SUCCESS' : 
                                     body.status === 'FAILED' ? 'ERROR' : 'INFO';
      const title = `${body.operationType.replace('_', ' ')} ${body.status.toLowerCase()}`;
      let content = `Operation ${body.operationId} has ${body.status.toLowerCase()}`;
      
      if (body.amount && body.currency) {
        content += ` for ${body.currency} ${body.amount}`;
      }
      if (body.accountNumber) {
        content += ` on account ${body.accountNumber}`;
      }
      
      const newMessage = generateMockMessage({
        type: 'OPERATION_CONFIRMATION',
        severity,
        operation: body.operationType,
        title,
        content,
        metadata: {
          operationId: body.operationId,
          status: body.status,
          amount: body.amount,
          currency: body.currency,
          accountNumber: body.accountNumber,
          referenceNumber: body.referenceNumber,
        },
      });
      
      sampleMessages.unshift(newMessage);
      return HttpResponse.json(newMessage, { status: 201 });
    } catch (error) {
      return HttpResponse.json(
        createErrorResponse(400, 'INVALID_JSON', 'Invalid JSON in request body'),
        { status: 400 }
      );
    }
  }),
  
  // Create entity state message
  http.post('*/messages/entity-state', async ({ request }) => {
    try {
      const body = await request.json() as EntityStateMessageRequest;
      
      if (!body.entityType || !body.entityId || !body.stateChange || !body.newState) {
        return HttpResponse.json(
          createErrorResponse(400, 'VALIDATION_ERROR', 'Missing required entity state fields'),
          { status: 400 }
        );
      }
      
      const title = `${body.entityType} State Changed`;
      const content = `${body.entityType} ${body.entityId} ${body.stateChange}`;
      
      const newMessage = generateMockMessage({
        type: 'ENTITY_STATE_NOTIFICATION',
        severity: 'INFO',
        operation: 'ACCOUNT_UPDATE', // Default operation
        title,
        content,
        metadata: {
          entityType: body.entityType,
          entityId: body.entityId,
          previousState: body.previousState,
          newState: body.newState,
          stateChange: body.stateChange,
          changeReason: body.changeReason,
          changedBy: body.changedBy,
        },
      });
      
      sampleMessages.unshift(newMessage);
      return HttpResponse.json(newMessage, { status: 201 });
    } catch (error) {
      return HttpResponse.json(
        createErrorResponse(400, 'INVALID_JSON', 'Invalid JSON in request body'),
        { status: 400 }
      );
    }
  }),
  
  // Simulate server errors for testing
  http.get('*/messages/error/500', () => {
    return HttpResponse.json(
      createErrorResponse(500, 'INTERNAL_ERROR', 'Simulated server error for testing'),
      { status: 500 }
    );
  }),
  
  http.get('*/messages/error/timeout', () => {
    // Simulate timeout by never resolving
    return new Promise(() => {});
  }),
];

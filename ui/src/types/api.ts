// TypeScript interfaces for standardized API message responses

export enum MessageType {
  AUTHENTICATION = 'AUTHENTICATION',
  AUTHORIZATION = 'AUTHORIZATION',
  VALIDATION = 'VALIDATION',
  OPERATION_SUCCESS = 'OPERATION_SUCCESS',
  ENTITY_STATE = 'ENTITY_STATE',
  SYSTEM_ERROR = 'SYSTEM_ERROR'
}

export enum MessageCode {
  // Authentication codes
  AUTH_SUCCESS = 'AUTH_SUCCESS',
  AUTH_INVALID_CREDENTIALS = 'AUTH_INVALID_CREDENTIALS',
  AUTH_ACCOUNT_LOCKED = 'AUTH_ACCOUNT_LOCKED',
  AUTH_ACCOUNT_DISABLED = 'AUTH_ACCOUNT_DISABLED',
  
  // Authorization codes
  AUTH_INSUFFICIENT_PERMISSIONS = 'AUTH_INSUFFICIENT_PERMISSIONS',
  AUTH_TOKEN_EXPIRED = 'AUTH_TOKEN_EXPIRED',
  AUTH_TOKEN_INVALID = 'AUTH_TOKEN_INVALID',
  
  // Validation codes
  VALIDATION_FAILED = 'VALIDATION_FAILED',
  
  // Operation success codes
  OPERATION_COMPLETED = 'OPERATION_COMPLETED',
  LOGOUT_SUCCESS = 'LOGOUT_SUCCESS',
  TRANSACTION_CREATED = 'TRANSACTION_CREATED',
  
  // Entity state codes
  ENTITY_CREATED = 'ENTITY_CREATED',
  ENTITY_FOUND = 'ENTITY_FOUND',
  ENTITY_NOT_FOUND = 'ENTITY_NOT_FOUND',
  ENTITY_UPDATED = 'ENTITY_UPDATED',
  ENTITY_DELETED = 'ENTITY_DELETED',
  ENTITY_ALREADY_EXISTS = 'ENTITY_ALREADY_EXISTS',
  ENTITIES_RETRIEVED = 'ENTITIES_RETRIEVED',
  
  // Business rule codes
  BUSINESS_RULE_VIOLATION = 'BUSINESS_RULE_VIOLATION',
  INSUFFICIENT_FUNDS = 'INSUFFICIENT_FUNDS',
  TRANSACTION_LIMIT_EXCEEDED = 'TRANSACTION_LIMIT_EXCEEDED',
  
  // System error codes
  INTERNAL_SERVER_ERROR = 'INTERNAL_SERVER_ERROR',
  SERVICE_UNAVAILABLE = 'SERVICE_UNAVAILABLE',
  DATABASE_ERROR = 'DATABASE_ERROR'
}

export interface StandardMessage {
  messageType: MessageType;
  code: MessageCode;
  message: string;
  timestamp: string;
  details?: Record<string, any>;
  traceId?: string;
}

export interface ValidationError {
  field: string;
  message: string;
  rejectedValue?: string;
}

export interface ValidationErrorResponse extends StandardMessage {
  messageType: MessageType.VALIDATION;
  code: MessageCode.VALIDATION_FAILED;
  errors: ValidationError[];
}

export interface UserInfo {
  id: string;
  username: string;
  email: string;
  roles: string[];
}

export interface AuthenticationSuccessResponse extends StandardMessage {
  messageType: MessageType.AUTHENTICATION;
  code: MessageCode.AUTH_SUCCESS;
  data: {
    token: string;
    expiresIn: number;
    user: UserInfo;
  };
}

export interface EntityCreationResponse extends StandardMessage {
  messageType: MessageType.ENTITY_STATE;
  code: MessageCode.ENTITY_CREATED;
  data: {
    entityId: string;
    entityType: string;
  };
}

export interface EntityFoundResponse extends StandardMessage {
  messageType: MessageType.ENTITY_STATE;
  code: MessageCode.ENTITY_FOUND;
  data: Record<string, any>;
}

export interface EntityListResponse extends StandardMessage {
  messageType: MessageType.ENTITY_STATE;
  code: MessageCode.ENTITIES_RETRIEVED;
  data: {
    content: Record<string, any>[];
    totalElements: number;
    totalPages: number;
    currentPage: number;
    pageSize: number;
  };
}

export interface TransactionSuccessResponse extends StandardMessage {
  messageType: MessageType.OPERATION_SUCCESS;
  code: MessageCode.TRANSACTION_CREATED;
  data: {
    transactionId: string;
    status: string;
    amount: number;
  };
}

// Request interfaces
export interface LoginRequest {
  username: string;
  password: string;
}

export interface CreateUserRequest {
  username: string;
  email: string;
  password: string;
  firstName?: string;
  lastName?: string;
}

export interface UpdateUserRequest {
  email?: string;
  firstName?: string;
  lastName?: string;
}

export interface CreateTransactionRequest {
  amount: number;
  transactionType: 'DEPOSIT' | 'WITHDRAWAL' | 'TRANSFER';
  description: string;
  targetAccountId?: string;
}

// API Response wrapper
export interface ApiResponse<T = any> {
  data?: T;
  error?: StandardMessage;
  success: boolean;
}

// Pagination parameters
export interface PaginationParams {
  page?: number;
  size?: number;
}

// API Error class
export class ApiError extends Error {
  public readonly response: StandardMessage;
  public readonly status: number;

  constructor(response: StandardMessage, status: number) {
    super(response.message);
    this.response = response;
    this.status = status;
    this.name = 'ApiError';
  }
}
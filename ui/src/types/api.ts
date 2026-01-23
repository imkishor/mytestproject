// API Types based on OpenAPI specification

export type MessageType =
  | 'AUTHENTICATION'
  | 'AUTHORIZATION'
  | 'VALIDATION'
  | 'OPERATION_CONFIRMATION'
  | 'ENTITY_STATE_NOTIFICATION'
  | 'SYSTEM_NOTIFICATION'
  | 'USER_NOTIFICATION';

export type SeverityLevel = 'INFO' | 'SUCCESS' | 'WARNING' | 'ERROR' | 'CRITICAL';

export type OperationType =
  | 'ACCOUNT_CREATION'
  | 'ACCOUNT_UPDATE'
  | 'TRANSACTION_PROCESSING'
  | 'TRANSFER'
  | 'PAYMENT'
  | 'LOGIN'
  | 'LOGOUT'
  | 'PASSWORD_CHANGE'
  | 'PROFILE_UPDATE'
  | 'BALANCE_INQUIRY'
  | 'STATEMENT_GENERATION';

export type MessageStatus = 'ACTIVE' | 'EXPIRED' | 'ACKNOWLEDGED' | 'DISMISSED';

export interface CreateMessageRequest {
  type: MessageType;
  severity: SeverityLevel;
  operation: OperationType;
  title: string;
  content: string;
  metadata?: Record<string, any>;
  userId?: string;
  sessionId?: string;
  correlationId?: string;
}

export interface MessageResponse {
  id: string;
  type: MessageType;
  severity: SeverityLevel;
  operation: OperationType;
  title: string;
  content: string;
  metadata?: Record<string, any>;
  userId?: string;
  sessionId?: string;
  correlationId?: string;
  timestamp: string;
  status: MessageStatus;
}

export interface MessageListResponse {
  messages: MessageResponse[];
  totalElements: number;
  totalPages: number;
  currentPage: number;
  pageSize: number;
}

export interface AuthenticationMessageRequest {
  authenticationResult: 'SUCCESS' | 'FAILURE' | 'LOCKED' | 'EXPIRED';
  username: string;
  failureReason?: string;
  attemptCount?: number;
  ipAddress?: string;
}

export interface AuthorizationMessageRequest {
  authorizationResult: 'GRANTED' | 'DENIED' | 'INSUFFICIENT_PRIVILEGES';
  resource: string;
  action: string;
  userId?: string;
  requiredPermissions?: string[];
}

export interface ValidationError {
  errorCode: string;
  errorMessage: string;
  rejectedValue?: string;
}

export interface ValidationMessageRequest {
  fieldName: string;
  validationErrors: ValidationError[];
  formId?: string;
}

export interface OperationConfirmationMessageRequest {
  operationId: string;
  operationType: OperationType;
  status: 'COMPLETED' | 'FAILED' | 'PENDING' | 'CANCELLED';
  amount?: number;
  currency?: string;
  accountNumber?: string;
  referenceNumber?: string;
}

export interface EntityStateMessageRequest {
  entityType: 'ACCOUNT' | 'TRANSACTION' | 'USER' | 'CARD' | 'LOAN';
  entityId: string;
  previousState?: string;
  newState: string;
  stateChange: string;
  changeReason?: string;
  changedBy?: string;
}

export interface ValidationErrorDetail {
  field: string;
  code: string;
  message: string;
  rejectedValue?: string;
}

export interface ErrorResponse {
  error: string;
  message: string;
  details?: string;
  timestamp: string;
  path?: string;
  status: number;
  correlationId?: string;
  validationErrors?: ValidationErrorDetail[];
}

// Query parameters for filtering messages
export interface MessageFilters {
  type?: MessageType;
  severity?: SeverityLevel;
  operation?: OperationType;
  page?: number;
  size?: number;
}

// API Response wrapper
export interface ApiResponse<T> {
  data: T;
  success: boolean;
  timestamp: string;
}

// Error handling types
export interface ApiError {
  message: string;
  status: number;
  code?: string;
  details?: string;
  correlationId?: string;
}

// Pagination metadata
export interface PaginationMeta {
  totalElements: number;
  totalPages: number;
  currentPage: number;
  pageSize: number;
  hasNext: boolean;
  hasPrevious: boolean;
}

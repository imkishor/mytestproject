import axios, { AxiosInstance, AxiosError, AxiosResponse } from 'axios';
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
  MessageFilters,
  ApiError,
} from '@/types/api';

// API Configuration
const API_BASE_URL = process.env.NEXT_PUBLIC_API_BASE_URL || 'https://api.bank.com/v1';
const API_TIMEOUT = parseInt(process.env.NEXT_PUBLIC_API_TIMEOUT || '10000');

// Create axios instance with default configuration
const createApiClient = (): AxiosInstance => {
  const client = axios.create({
    baseURL: API_BASE_URL,
    timeout: API_TIMEOUT,
    headers: {
      'Content-Type': 'application/json',
      'Accept': 'application/json',
    },
  });

  // Request interceptor for auth token
  client.interceptors.request.use(
    (config) => {
      const token = localStorage.getItem('authToken');
      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
      
      // Add correlation ID for tracking
      const correlationId = generateCorrelationId();
      config.headers['X-Correlation-ID'] = correlationId;
      
      return config;
    },
    (error) => Promise.reject(error)
  );

  // Response interceptor for error handling
  client.interceptors.response.use(
    (response: AxiosResponse) => response,
    (error: AxiosError<ErrorResponse>) => {
      const apiError: ApiError = {
        message: error.response?.data?.message || error.message || 'An unexpected error occurred',
        status: error.response?.status || 500,
        code: error.response?.data?.error,
        details: error.response?.data?.details,
        correlationId: error.response?.data?.correlationId,
      };
      
      // Log error for debugging
      console.error('API Error:', {
        url: error.config?.url,
        method: error.config?.method,
        status: error.response?.status,
        message: apiError.message,
        correlationId: apiError.correlationId,
      });
      
      return Promise.reject(apiError);
    }
  );

  return client;
};

// Utility function to generate correlation ID
const generateCorrelationId = (): string => {
  return `${Date.now()}-${Math.random().toString(36).substr(2, 9)}`;
};

// Create API client instance
const apiClient = createApiClient();

// Retry configuration
const RETRY_ATTEMPTS = 3;
const RETRY_DELAY = 1000; // 1 second

// Retry wrapper for transient errors
const withRetry = async <T>(
  operation: () => Promise<T>,
  attempts: number = RETRY_ATTEMPTS
): Promise<T> => {
  try {
    return await operation();
  } catch (error) {
    const apiError = error as ApiError;
    
    // Retry on 5xx errors or network errors
    if (attempts > 1 && (apiError.status >= 500 || apiError.status === 0)) {
      await new Promise(resolve => setTimeout(resolve, RETRY_DELAY));
      return withRetry(operation, attempts - 1);
    }
    
    throw error;
  }
};

// Message API Service
export class MessageApiService {
  /**
   * Create a new message
   */
  static async createMessage(request: CreateMessageRequest): Promise<MessageResponse> {
    return withRetry(async () => {
      const response = await apiClient.post<MessageResponse>('/messages', request);
      return response.data;
    });
  }

  /**
   * Get messages with optional filtering
   */
  static async getMessages(filters?: MessageFilters): Promise<MessageListResponse> {
    return withRetry(async () => {
      const params = new URLSearchParams();
      
      if (filters?.type) params.append('type', filters.type);
      if (filters?.severity) params.append('severity', filters.severity);
      if (filters?.operation) params.append('operation', filters.operation);
      if (filters?.page !== undefined) params.append('page', filters.page.toString());
      if (filters?.size !== undefined) params.append('size', filters.size.toString());
      
      const response = await apiClient.get<MessageListResponse>(
        `/messages${params.toString() ? `?${params.toString()}` : ''}`
      );
      return response.data;
    });
  }

  /**
   * Get message by ID
   */
  static async getMessageById(messageId: string): Promise<MessageResponse> {
    return withRetry(async () => {
      const response = await apiClient.get<MessageResponse>(`/messages/${messageId}`);
      return response.data;
    });
  }

  /**
   * Create authentication message
   */
  static async createAuthenticationMessage(
    request: AuthenticationMessageRequest
  ): Promise<MessageResponse> {
    return withRetry(async () => {
      const response = await apiClient.post<MessageResponse>(
        '/messages/factory/authentication',
        request
      );
      return response.data;
    });
  }

  /**
   * Create authorization message
   */
  static async createAuthorizationMessage(
    request: AuthorizationMessageRequest
  ): Promise<MessageResponse> {
    return withRetry(async () => {
      const response = await apiClient.post<MessageResponse>(
        '/messages/factory/authorization',
        request
      );
      return response.data;
    });
  }

  /**
   * Create validation message
   */
  static async createValidationMessage(
    request: ValidationMessageRequest
  ): Promise<MessageResponse> {
    return withRetry(async () => {
      const response = await apiClient.post<MessageResponse>(
        '/messages/factory/validation',
        request
      );
      return response.data;
    });
  }

  /**
   * Create operation confirmation message
   */
  static async createOperationConfirmationMessage(
    request: OperationConfirmationMessageRequest
  ): Promise<MessageResponse> {
    return withRetry(async () => {
      const response = await apiClient.post<MessageResponse>(
        '/messages/factory/operation-confirmation',
        request
      );
      return response.data;
    });
  }

  /**
   * Create entity state message
   */
  static async createEntityStateMessage(
    request: EntityStateMessageRequest
  ): Promise<MessageResponse> {
    return withRetry(async () => {
      const response = await apiClient.post<MessageResponse>(
        '/messages/entity-state',
        request
      );
      return response.data;
    });
  }
}

// Export API client for direct use if needed
export { apiClient };

// Export error handling utilities
export const isApiError = (error: any): error is ApiError => {
  return error && typeof error.message === 'string' && typeof error.status === 'number';
};

export const getErrorMessage = (error: unknown): string => {
  if (isApiError(error)) {
    return error.message;
  }
  if (error instanceof Error) {
    return error.message;
  }
  return 'An unexpected error occurred';
};

export const isRetryableError = (error: ApiError): boolean => {
  return error.status >= 500 || error.status === 0 || error.status === 429;
};

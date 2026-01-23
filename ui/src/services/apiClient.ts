import axios, { AxiosInstance, AxiosRequestConfig, AxiosResponse, AxiosError } from 'axios';
import { StandardMessage, ApiResponse, ApiError, MessageType, MessageCode } from '../types/api';

class ApiClient {
  private client: AxiosInstance;
  private baseURL: string;
  private authToken: string | null = null;

  constructor() {
    this.baseURL = process.env.NEXT_PUBLIC_API_BASE_URL || 'https://api.banking.com/v1';
    
    this.client = axios.create({
      baseURL: this.baseURL,
      timeout: 30000,
      headers: {
        'Content-Type': 'application/json',
        'Accept': 'application/json'
      }
    });

    this.setupInterceptors();
  }

  private setupInterceptors(): void {
    // Request interceptor for adding auth token
    this.client.interceptors.request.use(
      (config) => {
        if (this.authToken) {
          config.headers.Authorization = `Bearer ${this.authToken}`;
        }
        
        // Add request ID for tracing
        config.headers['X-Request-ID'] = this.generateRequestId();
        
        console.log(`[API Request] ${config.method?.toUpperCase()} ${config.url}`, {
          headers: config.headers,
          data: config.data
        });
        
        return config;
      },
      (error) => {
        console.error('[API Request Error]', error);
        return Promise.reject(error);
      }
    );

    // Response interceptor for handling standardized responses
    this.client.interceptors.response.use(
      (response: AxiosResponse) => {
        console.log(`[API Response] ${response.status}`, response.data);
        return this.handleSuccessResponse(response);
      },
      (error: AxiosError) => {
        console.error('[API Response Error]', error.response?.data || error.message);
        return this.handleErrorResponse(error);
      }
    );
  }

  private handleSuccessResponse(response: AxiosResponse): AxiosResponse {
    const data = response.data;
    
    // Validate that response follows StandardMessage format
    if (data && typeof data === 'object' && 'messageType' in data && 'code' in data) {
      // Response is already in StandardMessage format
      return response;
    }
    
    // Wrap non-standard responses
    response.data = {
      messageType: MessageType.OPERATION_SUCCESS,
      code: MessageCode.OPERATION_COMPLETED,
      message: 'Operation completed successfully',
      timestamp: new Date().toISOString(),
      data: data
    } as StandardMessage;
    
    return response;
  }

  private handleErrorResponse(error: AxiosError): Promise<never> {
    let standardMessage: StandardMessage;
    let status = error.response?.status || 500;

    if (error.response?.data && typeof error.response.data === 'object') {
      const responseData = error.response.data as any;
      
      // Check if response is already in StandardMessage format
      if ('messageType' in responseData && 'code' in responseData) {
        standardMessage = responseData as StandardMessage;
      } else {
        // Convert non-standard error to StandardMessage
        standardMessage = this.createStandardErrorMessage(error, status);
      }
    } else {
      standardMessage = this.createStandardErrorMessage(error, status);
    }

    // Handle specific error cases
    if (status === 401) {
      this.handleUnauthorized();
    }

    throw new ApiError(standardMessage, status);
  }

  private createStandardErrorMessage(error: AxiosError, status: number): StandardMessage {
    let messageType: MessageType;
    let code: MessageCode;
    let message: string;

    switch (status) {
      case 400:
        messageType = MessageType.VALIDATION;
        code = MessageCode.VALIDATION_FAILED;
        message = 'Validation failed';
        break;
      case 401:
        messageType = MessageType.AUTHENTICATION;
        code = MessageCode.AUTH_TOKEN_INVALID;
        message = 'Authentication required';
        break;
      case 403:
        messageType = MessageType.AUTHORIZATION;
        code = MessageCode.AUTH_INSUFFICIENT_PERMISSIONS;
        message = 'Insufficient permissions';
        break;
      case 404:
        messageType = MessageType.ENTITY_STATE;
        code = MessageCode.ENTITY_NOT_FOUND;
        message = 'Resource not found';
        break;
      case 409:
        messageType = MessageType.ENTITY_STATE;
        code = MessageCode.ENTITY_ALREADY_EXISTS;
        message = 'Resource already exists';
        break;
      case 422:
        messageType = MessageType.VALIDATION;
        code = MessageCode.BUSINESS_RULE_VIOLATION;
        message = 'Business rule violation';
        break;
      case 500:
      default:
        messageType = MessageType.SYSTEM_ERROR;
        code = MessageCode.INTERNAL_SERVER_ERROR;
        message = 'Internal server error';
        break;
    }

    return {
      messageType,
      code,
      message: error.response?.data?.message || message,
      timestamp: new Date().toISOString(),
      details: {
        originalError: error.message,
        status
      }
    };
  }

  private handleUnauthorized(): void {
    // Clear auth token and redirect to login
    this.authToken = null;
    localStorage.removeItem('authToken');
    
    // Emit event for components to handle
    window.dispatchEvent(new CustomEvent('auth:unauthorized'));
  }

  private generateRequestId(): string {
    return `req_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`;
  }

  // Auth token management
  public setAuthToken(token: string): void {
    this.authToken = token;
    localStorage.setItem('authToken', token);
  }

  public clearAuthToken(): void {
    this.authToken = null;
    localStorage.removeItem('authToken');
  }

  public loadAuthToken(): void {
    const token = localStorage.getItem('authToken');
    if (token) {
      this.authToken = token;
    }
  }

  // Generic request methods
  public async get<T = any>(url: string, config?: AxiosRequestConfig): Promise<ApiResponse<T>> {
    try {
      const response = await this.client.get(url, config);
      return {
        data: response.data,
        success: true
      };
    } catch (error) {
      if (error instanceof ApiError) {
        return {
          error: error.response,
          success: false
        };
      }
      throw error;
    }
  }

  public async post<T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<ApiResponse<T>> {
    try {
      const response = await this.client.post(url, data, config);
      return {
        data: response.data,
        success: true
      };
    } catch (error) {
      if (error instanceof ApiError) {
        return {
          error: error.response,
          success: false
        };
      }
      throw error;
    }
  }

  public async put<T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<ApiResponse<T>> {
    try {
      const response = await this.client.put(url, data, config);
      return {
        data: response.data,
        success: true
      };
    } catch (error) {
      if (error instanceof ApiError) {
        return {
          error: error.response,
          success: false
        };
      }
      throw error;
    }
  }

  public async delete<T = any>(url: string, config?: AxiosRequestConfig): Promise<ApiResponse<T>> {
    try {
      const response = await this.client.delete(url, config);
      return {
        data: response.data,
        success: true
      };
    } catch (error) {
      if (error instanceof ApiError) {
        return {
          error: error.response,
          success: false
        };
      }
      throw error;
    }
  }
}

// Export singleton instance
export const apiClient = new ApiClient();
export default apiClient;
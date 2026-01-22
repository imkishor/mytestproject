import axios, { AxiosInstance, AxiosError, AxiosResponse } from 'axios';
import {
  ExportTemplateInfo,
  ExportTemplatesListResponse,
  DataSizeInfo,
  ExportRequest,
  ExportOperationResponse,
  ExportOperationStatus,
  ErrorResponse,
  GetExportTemplatesParams,
  GetDataSizeParams,
} from '@/types/api';

// API Client Configuration
class ApiClient {
  private client: AxiosInstance;
  private baseURL: string;

  constructor() {
    this.baseURL = process.env.NEXT_PUBLIC_API_BASE_URL || 'https://api.bank.com/v1';
    
    this.client = axios.create({
      baseURL: this.baseURL,
      timeout: 30000, // 30 seconds
      headers: {
        'Content-Type': 'application/json',
        'Accept': 'application/json',
      },
    });

    this.setupInterceptors();
  }

  private setupInterceptors() {
    // Request interceptor for auth token
    this.client.interceptors.request.use(
      (config) => {
        // Add auth token if available
        const token = this.getAuthToken();
        if (token) {
          config.headers.Authorization = `Bearer ${token}`;
        }
        
        // Add request timestamp for debugging
        config.metadata = { startTime: new Date() };
        
        return config;
      },
      (error) => {
        return Promise.reject(this.handleError(error));
      }
    );

    // Response interceptor for error handling
    this.client.interceptors.response.use(
      (response: AxiosResponse) => {
        // Log response time in development
        if (process.env.NODE_ENV === 'development') {
          const duration = new Date().getTime() - response.config.metadata?.startTime?.getTime();
          console.log(`API Request to ${response.config.url} took ${duration}ms`);
        }
        return response;
      },
      (error: AxiosError) => {
        return Promise.reject(this.handleError(error));
      }
    );
  }

  private getAuthToken(): string | null {
    // In a real app, this would get the token from localStorage, cookies, or context
    if (typeof window !== 'undefined') {
      return localStorage.getItem('auth_token');
    }
    return null;
  }

  private handleError(error: AxiosError): Error {
    if (error.response?.data) {
      const errorResponse = error.response.data as ErrorResponse;
      return new Error(errorResponse.error?.message || 'An unexpected error occurred');
    }
    
    if (error.code === 'ECONNABORTED') {
      return new Error('Request timeout - please try again');
    }
    
    if (!error.response) {
      return new Error('Network error - please check your connection');
    }
    
    return new Error(error.message || 'An unexpected error occurred');
  }

  // Export Templates API
  async getExportTemplates(params?: GetExportTemplatesParams): Promise<ExportTemplatesListResponse> {
    const response = await this.client.get<ExportTemplatesListResponse>('/export-templates', {
      params,
    });
    return response.data;
  }

  async getExportTemplate(templateId: string): Promise<ExportTemplateInfo> {
    const response = await this.client.get<ExportTemplateInfo>(`/export-templates/${templateId}`);
    return response.data;
  }

  async getDataSize(templateId: string, params?: GetDataSizeParams): Promise<DataSizeInfo> {
    const response = await this.client.get<DataSizeInfo>(
      `/export-templates/${templateId}/size`,
      { params }
    );
    return response.data;
  }

  // Export Operations API
  async initiateExport(templateId: string, request: ExportRequest): Promise<ExportOperationResponse> {
    const response = await this.client.post<ExportOperationResponse>(
      `/export-templates/${templateId}/export`,
      request
    );
    return response.data;
  }

  async getExportStatus(operationId: string): Promise<ExportOperationStatus> {
    const response = await this.client.get<ExportOperationStatus>(
      `/export-operations/${operationId}/status`
    );
    return response.data;
  }

  // Cache Management API
  async invalidateCache(templateId: string): Promise<void> {
    await this.client.delete(`/cache/export-templates/${templateId}/invalidate`);
  }

  // Utility method for retry logic
  async withRetry<T>(operation: () => Promise<T>, maxRetries = 3): Promise<T> {
    let lastError: Error;
    
    for (let attempt = 1; attempt <= maxRetries; attempt++) {
      try {
        return await operation();
      } catch (error) {
        lastError = error as Error;
        
        // Don't retry on client errors (4xx)
        if (error instanceof Error && error.message.includes('400')) {
          throw error;
        }
        
        if (attempt < maxRetries) {
          // Exponential backoff: wait 1s, 2s, 4s
          const delay = Math.pow(2, attempt - 1) * 1000;
          await new Promise(resolve => setTimeout(resolve, delay));
        }
      }
    }
    
    throw lastError!;
  }
}

// Create singleton instance
export const apiClient = new ApiClient();

// Export individual methods for easier testing
export const exportTemplatesApi = {
  getAll: (params?: GetExportTemplatesParams) => apiClient.getExportTemplates(params),
  getById: (id: string) => apiClient.getExportTemplate(id),
  getDataSize: (id: string, params?: GetDataSizeParams) => apiClient.getDataSize(id, params),
  initiateExport: (id: string, request: ExportRequest) => apiClient.initiateExport(id, request),
  getExportStatus: (operationId: string) => apiClient.getExportStatus(operationId),
  invalidateCache: (id: string) => apiClient.invalidateCache(id),
};

export default apiClient;
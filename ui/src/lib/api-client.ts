import axios, { AxiosInstance, AxiosResponse, AxiosError } from 'axios';
import Cookies from 'js-cookie';
import {
  FileUploadResponse,
  DocumentInfo,
  DocumentStatus,
  UploadConfig,
  AuditLogResponse,
  ErrorResponse,
  ApiError,
  PaymentUploadFormData,
  BeneficiaryUploadFormData,
  GetDocumentsParams,
  GetAuditLogsParams,
  ContextType,
} from '@/types/api';

class ApiClient {
  private client: AxiosInstance;
  private baseURL: string;

  constructor() {
    this.baseURL = process.env.NEXT_PUBLIC_API_BASE_URL || 'https://api.bank.com/v1';
    
    this.client = axios.create({
      baseURL: this.baseURL,
      timeout: 30000, // 30 seconds for file uploads
      headers: {
        'Content-Type': 'application/json',
      },
    });

    this.setupInterceptors();
  }

  private setupInterceptors(): void {
    // Request interceptor for auth token
    this.client.interceptors.request.use(
      (config) => {
        const token = Cookies.get('auth_token') || localStorage.getItem('auth_token');
        if (token) {
          config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
      },
      (error) => Promise.reject(error)
    );

    // Response interceptor for error handling
    this.client.interceptors.response.use(
      (response) => response,
      (error: AxiosError<ErrorResponse>) => {
        const apiError: ApiError = new Error(
          error.response?.data?.message || error.message || 'An unexpected error occurred'
        );
        apiError.status = error.response?.status;
        apiError.code = error.response?.data?.error;
        apiError.details = error.response?.data;
        
        // Handle specific error cases
        if (error.response?.status === 401) {
          // Unauthorized - redirect to login or refresh token
          this.handleUnauthorized();
        }
        
        return Promise.reject(apiError);
      }
    );
  }

  private handleUnauthorized(): void {
    // Clear auth tokens
    Cookies.remove('auth_token');
    localStorage.removeItem('auth_token');
    
    // Redirect to login if in browser
    if (typeof window !== 'undefined') {
      window.location.href = '/login';
    }
  }

  private createFormData(data: PaymentUploadFormData | BeneficiaryUploadFormData): FormData {
    const formData = new FormData();
    formData.append('file', data.file);
    formData.append('documentType', data.documentType);
    
    if (data.description) {
      formData.append('description', data.description);
    }
    
    if ('expiryDate' in data && data.expiryDate) {
      formData.append('expiryDate', data.expiryDate);
    }
    
    return formData;
  }

  // Payment document upload
  async uploadPaymentDocument(
    paymentId: string,
    data: Omit<PaymentUploadFormData, 'paymentId'>,
    onProgress?: (progress: number) => void
  ): Promise<FileUploadResponse> {
    const formData = this.createFormData({ ...data, paymentId });
    
    const response = await this.client.post<FileUploadResponse>(
      `/uploads/payment/${paymentId}/documents`,
      formData,
      {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
        onUploadProgress: (progressEvent) => {
          if (progressEvent.total && onProgress) {
            const progress = Math.round((progressEvent.loaded * 100) / progressEvent.total);
            onProgress(progress);
          }
        },
      }
    );
    
    return response.data;
  }

  // Beneficiary document upload
  async uploadBeneficiaryDocument(
    beneficiaryId: string,
    data: Omit<BeneficiaryUploadFormData, 'beneficiaryId'>,
    onProgress?: (progress: number) => void
  ): Promise<FileUploadResponse> {
    const formData = this.createFormData({ ...data, beneficiaryId });
    
    const response = await this.client.post<FileUploadResponse>(
      `/uploads/beneficiary/${beneficiaryId}/documents`,
      formData,
      {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
        onUploadProgress: (progressEvent) => {
          if (progressEvent.total && onProgress) {
            const progress = Math.round((progressEvent.loaded * 100) / progressEvent.total);
            onProgress(progress);
          }
        },
      }
    );
    
    return response.data;
  }

  // Get payment documents
  async getPaymentDocuments(
    paymentId: string,
    params?: GetDocumentsParams
  ): Promise<DocumentInfo[]> {
    const response = await this.client.get<DocumentInfo[]>(
      `/uploads/payment/${paymentId}/documents`,
      { params }
    );
    return response.data;
  }

  // Get beneficiary documents
  async getBeneficiaryDocuments(
    beneficiaryId: string,
    params?: GetDocumentsParams
  ): Promise<DocumentInfo[]> {
    const response = await this.client.get<DocumentInfo[]>(
      `/uploads/beneficiary/${beneficiaryId}/documents`,
      { params }
    );
    return response.data;
  }

  // Download document
  async downloadDocument(documentId: string): Promise<Blob> {
    const response = await this.client.get(`/uploads/${documentId}`, {
      responseType: 'blob',
    });
    return response.data;
  }

  // Delete document
  async deleteDocument(documentId: string): Promise<void> {
    await this.client.delete(`/uploads/${documentId}`);
  }

  // Get document status
  async getDocumentStatus(documentId: string): Promise<DocumentStatus> {
    const response = await this.client.get<DocumentStatus>(
      `/uploads/${documentId}/status`
    );
    return response.data;
  }

  // Get upload configuration
  async getUploadConfig(context: ContextType): Promise<UploadConfig> {
    const response = await this.client.get<UploadConfig>(
      `/uploads/config/${context}`
    );
    return response.data;
  }

  // Get audit logs
  async getAuditLogs(params?: GetAuditLogsParams): Promise<AuditLogResponse> {
    const response = await this.client.get<AuditLogResponse>(
      '/uploads/audit',
      { params }
    );
    return response.data;
  }

  // Utility method for retrying failed requests
  async retryRequest<T>(
    requestFn: () => Promise<T>,
    maxRetries: number = 3,
    delay: number = 1000
  ): Promise<T> {
    let lastError: Error;
    
    for (let attempt = 1; attempt <= maxRetries; attempt++) {
      try {
        return await requestFn();
      } catch (error) {
        lastError = error as Error;
        
        // Don't retry on client errors (4xx)
        if (error instanceof Error && 'status' in error) {
          const status = (error as ApiError).status;
          if (status && status >= 400 && status < 500) {
            throw error;
          }
        }
        
        if (attempt < maxRetries) {
          await new Promise(resolve => setTimeout(resolve, delay * attempt));
        }
      }
    }
    
    throw lastError!;
  }

  // Health check
  async healthCheck(): Promise<boolean> {
    try {
      await this.client.get('/health');
      return true;
    } catch {
      return false;
    }
  }
}

// Export singleton instance
export const apiClient = new ApiClient();
export default apiClient;
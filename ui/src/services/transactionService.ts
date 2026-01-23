import { apiClient } from './apiClient';
import {
  CreateTransactionRequest,
  TransactionSuccessResponse,
  StandardMessage,
  ApiResponse,
  PaginationParams
} from '../types/api';

class TransactionService {
  public async createTransaction(
    accountId: string,
    transactionData: CreateTransactionRequest
  ): Promise<ApiResponse<TransactionSuccessResponse>> {
    return await apiClient.post<TransactionSuccessResponse>(
      `/accounts/${accountId}/transactions`,
      transactionData
    );
  }

  public async getAccountTransactions(
    accountId: string,
    params?: PaginationParams
  ): Promise<ApiResponse<any>> {
    const queryParams = new URLSearchParams();
    
    if (params?.page !== undefined) {
      queryParams.append('page', params.page.toString());
    }
    if (params?.size !== undefined) {
      queryParams.append('size', params.size.toString());
    }

    const url = `/accounts/${accountId}/transactions${queryParams.toString() ? `?${queryParams.toString()}` : ''}`;
    return await apiClient.get(url);
  }

  public async getTransactionById(
    accountId: string,
    transactionId: string
  ): Promise<ApiResponse<any>> {
    return await apiClient.get(`/accounts/${accountId}/transactions/${transactionId}`);
  }

  // Helper method to get transaction history with filters
  public async getTransactionHistory(
    accountId: string,
    filters?: {
      startDate?: string;
      endDate?: string;
      transactionType?: string;
      minAmount?: number;
      maxAmount?: number;
    },
    params?: PaginationParams
  ): Promise<ApiResponse<any>> {
    const queryParams = new URLSearchParams();
    
    if (filters) {
      Object.entries(filters).forEach(([key, value]) => {
        if (value !== undefined && value !== null) {
          queryParams.append(key, value.toString());
        }
      });
    }
    
    if (params?.page !== undefined) {
      queryParams.append('page', params.page.toString());
    }
    if (params?.size !== undefined) {
      queryParams.append('size', params.size.toString());
    }

    return await apiClient.get(`/accounts/${accountId}/transactions/history?${queryParams.toString()}`);
  }

  // Helper method to get account balance
  public async getAccountBalance(accountId: string): Promise<ApiResponse<any>> {
    return await apiClient.get(`/accounts/${accountId}/balance`);
  }

  // Helper method to validate transaction before submission
  public async validateTransaction(
    accountId: string,
    transactionData: CreateTransactionRequest
  ): Promise<ApiResponse<StandardMessage>> {
    return await apiClient.post(
      `/accounts/${accountId}/transactions/validate`,
      transactionData
    );
  }
}

// Export singleton instance
export const transactionService = new TransactionService();
export default transactionService;
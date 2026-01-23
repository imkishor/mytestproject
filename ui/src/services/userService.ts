import { apiClient } from './apiClient';
import {
  CreateUserRequest,
  UpdateUserRequest,
  EntityCreationResponse,
  EntityFoundResponse,
  EntityListResponse,
  EntityUpdateResponse,
  EntityDeletionResponse,
  StandardMessage,
  ApiResponse,
  PaginationParams
} from '../types/api';

class UserService {
  public async createUser(userData: CreateUserRequest): Promise<ApiResponse<EntityCreationResponse>> {
    return await apiClient.post<EntityCreationResponse>('/users', userData);
  }

  public async getAllUsers(params?: PaginationParams): Promise<ApiResponse<EntityListResponse>> {
    const queryParams = new URLSearchParams();
    
    if (params?.page !== undefined) {
      queryParams.append('page', params.page.toString());
    }
    if (params?.size !== undefined) {
      queryParams.append('size', params.size.toString());
    }

    const url = `/users${queryParams.toString() ? `?${queryParams.toString()}` : ''}`;
    return await apiClient.get<EntityListResponse>(url);
  }

  public async getUserById(userId: string): Promise<ApiResponse<EntityFoundResponse>> {
    return await apiClient.get<EntityFoundResponse>(`/users/${userId}`);
  }

  public async updateUser(userId: string, userData: UpdateUserRequest): Promise<ApiResponse<EntityUpdateResponse>> {
    return await apiClient.put<EntityUpdateResponse>(`/users/${userId}`, userData);
  }

  public async deleteUser(userId: string): Promise<ApiResponse<EntityDeletionResponse>> {
    return await apiClient.delete<EntityDeletionResponse>(`/users/${userId}`);
  }

  // Helper method to search users by username or email
  public async searchUsers(query: string, params?: PaginationParams): Promise<ApiResponse<EntityListResponse>> {
    const queryParams = new URLSearchParams();
    queryParams.append('search', query);
    
    if (params?.page !== undefined) {
      queryParams.append('page', params.page.toString());
    }
    if (params?.size !== undefined) {
      queryParams.append('size', params.size.toString());
    }

    return await apiClient.get<EntityListResponse>(`/users/search?${queryParams.toString()}`);
  }

  // Helper method to get user roles
  public async getUserRoles(userId: string): Promise<ApiResponse<any>> {
    return await apiClient.get(`/users/${userId}/roles`);
  }

  // Helper method to update user roles
  public async updateUserRoles(userId: string, roles: string[]): Promise<ApiResponse<StandardMessage>> {
    return await apiClient.put(`/users/${userId}/roles`, { roles });
  }
}

// Export singleton instance
export const userService = new UserService();
export default userService;
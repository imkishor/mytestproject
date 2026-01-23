import { apiClient } from './apiClient';
import {
  LoginRequest,
  AuthenticationSuccessResponse,
  StandardMessage,
  ApiResponse,
  MessageType,
  MessageCode
} from '../types/api';

class AuthService {
  private isAuthenticated = false;
  private currentUser: any = null;

  constructor() {
    // Load auth state on initialization
    this.loadAuthState();
  }

  private loadAuthState(): void {
    const token = localStorage.getItem('authToken');
    const user = localStorage.getItem('currentUser');
    
    if (token && user) {
      this.isAuthenticated = true;
      this.currentUser = JSON.parse(user);
      apiClient.setAuthToken(token);
    }
  }

  public async login(credentials: LoginRequest): Promise<ApiResponse<AuthenticationSuccessResponse>> {
    try {
      const response = await apiClient.post<AuthenticationSuccessResponse>('/auth/login', credentials);
      
      if (response.success && response.data) {
        // Extract token and user info from successful authentication response
        const authData = response.data as AuthenticationSuccessResponse;
        
        if (authData.data?.token && authData.data?.user) {
          // Store authentication data
          apiClient.setAuthToken(authData.data.token);
          localStorage.setItem('currentUser', JSON.stringify(authData.data.user));
          
          this.isAuthenticated = true;
          this.currentUser = authData.data.user;
          
          // Emit authentication success event
          window.dispatchEvent(new CustomEvent('auth:login', {
            detail: { user: authData.data.user }
          }));
        }
      }
      
      return response;
    } catch (error) {
      console.error('Login error:', error);
      throw error;
    }
  }

  public async logout(): Promise<ApiResponse<StandardMessage>> {
    try {
      const response = await apiClient.post<StandardMessage>('/auth/logout');
      
      // Always clear local auth state regardless of API response
      this.clearAuthState();
      
      return response;
    } catch (error) {
      // Clear auth state even if logout API fails
      this.clearAuthState();
      
      // Return a synthetic success response for logout
      return {
        data: {
          messageType: MessageType.OPERATION_SUCCESS,
          code: MessageCode.LOGOUT_SUCCESS,
          message: 'Logged out successfully',
          timestamp: new Date().toISOString()
        },
        success: true
      };
    }
  }

  private clearAuthState(): void {
    this.isAuthenticated = false;
    this.currentUser = null;
    
    apiClient.clearAuthToken();
    localStorage.removeItem('currentUser');
    
    // Emit logout event
    window.dispatchEvent(new CustomEvent('auth:logout'));
  }

  public isLoggedIn(): boolean {
    return this.isAuthenticated;
  }

  public getCurrentUser(): any {
    return this.currentUser;
  }

  public getAuthToken(): string | null {
    return localStorage.getItem('authToken');
  }

  // Check if user has specific role
  public hasRole(role: string): boolean {
    return this.currentUser?.roles?.includes(role) || false;
  }

  // Check if user has any of the specified roles
  public hasAnyRole(roles: string[]): boolean {
    if (!this.currentUser?.roles) return false;
    return roles.some(role => this.currentUser.roles.includes(role));
  }

  // Refresh user data
  public async refreshUser(): Promise<void> {
    if (!this.isAuthenticated) return;
    
    try {
      // Assuming there's an endpoint to get current user info
      const response = await apiClient.get('/auth/me');
      
      if (response.success && response.data) {
        this.currentUser = response.data;
        localStorage.setItem('currentUser', JSON.stringify(response.data));
      }
    } catch (error) {
      console.error('Failed to refresh user data:', error);
      // If refresh fails, might need to re-authenticate
      this.clearAuthState();
    }
  }
}

// Export singleton instance
export const authService = new AuthService();
export default authService;
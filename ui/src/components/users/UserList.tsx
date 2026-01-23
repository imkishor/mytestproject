import React, { useState, useEffect } from 'react';
import { userService } from '../../services/userService';
import { EntityListResponse, StandardMessage, PaginationParams } from '../../types/api';
import MessageDisplay from '../ui/MessageDisplay';
import Button from '../ui/Button';
import { Users, Plus, Edit, Trash2, Search } from 'lucide-react';
import Input from '../ui/Input';

interface User {
  id: string;
  username: string;
  email: string;
  firstName?: string;
  lastName?: string;
  roles: string[];
  createdAt?: string;
}

interface UserListProps {
  onUserSelect?: (user: User) => void;
  onUserCreate?: () => void;
  onUserEdit?: (user: User) => void;
  onUserDelete?: (user: User) => void;
}

const UserList: React.FC<UserListProps> = ({
  onUserSelect,
  onUserCreate,
  onUserEdit,
  onUserDelete
}) => {
  const [users, setUsers] = useState<User[]>([]);
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState<StandardMessage | null>(null);
  const [pagination, setPagination] = useState({
    currentPage: 0,
    totalPages: 0,
    totalElements: 0,
    pageSize: 20
  });
  const [searchQuery, setSearchQuery] = useState('');
  const [searchLoading, setSearchLoading] = useState(false);

  useEffect(() => {
    loadUsers();
  }, [pagination.currentPage]);

  const loadUsers = async (params?: PaginationParams) => {
    try {
      setLoading(true);
      setMessage(null);

      const paginationParams = {
        page: params?.page ?? pagination.currentPage,
        size: params?.size ?? pagination.pageSize
      };

      const response = await userService.getAllUsers(paginationParams);

      if (response.success && response.data) {
        const listResponse = response.data as EntityListResponse;
        
        if (listResponse.data?.content) {
          setUsers(listResponse.data.content as User[]);
          setPagination({
            currentPage: listResponse.data.currentPage,
            totalPages: listResponse.data.totalPages,
            totalElements: listResponse.data.totalElements,
            pageSize: listResponse.data.pageSize
          });
        }
        
        setMessage(listResponse);
      } else if (response.error) {
        setMessage(response.error);
        setUsers([]);
      }
    } catch (error) {
      console.error('Error loading users:', error);
      setMessage({
        messageType: 'SYSTEM_ERROR',
        code: 'INTERNAL_SERVER_ERROR',
        message: 'Failed to load users. Please try again.',
        timestamp: new Date().toISOString()
      });
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = async () => {
    if (!searchQuery.trim()) {
      loadUsers({ page: 0 });
      return;
    }

    try {
      setSearchLoading(true);
      setMessage(null);

      const response = await userService.searchUsers(searchQuery, {
        page: 0,
        size: pagination.pageSize
      });

      if (response.success && response.data) {
        const listResponse = response.data as EntityListResponse;
        
        if (listResponse.data?.content) {
          setUsers(listResponse.data.content as User[]);
          setPagination({
            currentPage: listResponse.data.currentPage,
            totalPages: listResponse.data.totalPages,
            totalElements: listResponse.data.totalElements,
            pageSize: listResponse.data.pageSize
          });
        }
      } else if (response.error) {
        setMessage(response.error);
      }
    } catch (error) {
      console.error('Error searching users:', error);
      setMessage({
        messageType: 'SYSTEM_ERROR',
        code: 'INTERNAL_SERVER_ERROR',
        message: 'Search failed. Please try again.',
        timestamp: new Date().toISOString()
      });
    } finally {
      setSearchLoading(false);
    }
  };

  const handlePageChange = (newPage: number) => {
    setPagination(prev => ({ ...prev, currentPage: newPage }));
  };

  const handleDeleteUser = async (user: User) => {
    if (!confirm(`Are you sure you want to delete user "${user.username}"?`)) {
      return;
    }

    try {
      const response = await userService.deleteUser(user.id);
      
      if (response.success) {
        setMessage(response.data!);
        // Reload users after deletion
        loadUsers();
        onUserDelete?.(user);
      } else if (response.error) {
        setMessage(response.error);
      }
    } catch (error) {
      console.error('Error deleting user:', error);
      setMessage({
        messageType: 'SYSTEM_ERROR',
        code: 'INTERNAL_SERVER_ERROR',
        message: 'Failed to delete user. Please try again.',
        timestamp: new Date().toISOString()
      });
    }
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div className="flex items-center space-x-3">
          <Users className="h-8 w-8 text-blue-600" />
          <div>
            <h1 className="text-2xl font-bold text-gray-900">Users</h1>
            <p className="text-sm text-gray-600">
              Manage user accounts and permissions
            </p>
          </div>
        </div>
        
        {onUserCreate && (
          <Button
            onClick={onUserCreate}
            variant="primary"
            className="flex items-center space-x-2"
          >
            <Plus className="h-4 w-4" />
            <span>Create User</span>
          </Button>
        )}
      </div>

      {/* Search */}
      <div className="flex space-x-2">
        <div className="flex-1">
          <Input
            placeholder="Search users by username or email..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            onKeyPress={(e) => e.key === 'Enter' && handleSearch()}
          />
        </div>
        <Button
          onClick={handleSearch}
          loading={searchLoading}
          variant="outline"
          className="flex items-center space-x-2"
        >
          <Search className="h-4 w-4" />
          <span>Search</span>
        </Button>
      </div>

      {/* Messages */}
      {message && (
        <MessageDisplay
          message={message}
          onDismiss={() => setMessage(null)}
        />
      )}

      {/* User Table */}
      <div className="bg-white shadow-sm rounded-lg overflow-hidden">
        {loading ? (
          <div className="p-8 text-center">
            <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600 mx-auto"></div>
            <p className="mt-2 text-gray-600">Loading users...</p>
          </div>
        ) : users.length === 0 ? (
          <div className="p-8 text-center">
            <Users className="h-12 w-12 text-gray-400 mx-auto" />
            <p className="mt-2 text-gray-600">No users found</p>
          </div>
        ) : (
          <>
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    User
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Email
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Roles
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Created
                  </th>
                  <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Actions
                  </th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {users.map((user) => (
                  <tr
                    key={user.id}
                    className="hover:bg-gray-50 cursor-pointer"
                    onClick={() => onUserSelect?.(user)}
                  >
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div>
                        <div className="text-sm font-medium text-gray-900">
                          {user.firstName && user.lastName
                            ? `${user.firstName} ${user.lastName}`
                            : user.username
                          }
                        </div>
                        <div className="text-sm text-gray-500">
                          @{user.username}
                        </div>
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                      {user.email}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="flex flex-wrap gap-1">
                        {user.roles.map((role) => (
                          <span
                            key={role}
                            className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-blue-100 text-blue-800"
                          >
                            {role}
                          </span>
                        ))}
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                      {user.createdAt
                        ? new Date(user.createdAt).toLocaleDateString()
                        : 'N/A'
                      }
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                      <div className="flex items-center justify-end space-x-2">
                        {onUserEdit && (
                          <Button
                            onClick={(e) => {
                              e.stopPropagation();
                              onUserEdit(user);
                            }}
                            variant="ghost"
                            size="sm"
                          >
                            <Edit className="h-4 w-4" />
                          </Button>
                        )}
                        {onUserDelete && (
                          <Button
                            onClick={(e) => {
                              e.stopPropagation();
                              handleDeleteUser(user);
                            }}
                            variant="ghost"
                            size="sm"
                            className="text-red-600 hover:text-red-700"
                          >
                            <Trash2 className="h-4 w-4" />
                          </Button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>

            {/* Pagination */}
            {pagination.totalPages > 1 && (
              <div className="bg-white px-4 py-3 flex items-center justify-between border-t border-gray-200">
                <div className="flex-1 flex justify-between sm:hidden">
                  <Button
                    onClick={() => handlePageChange(pagination.currentPage - 1)}
                    disabled={pagination.currentPage === 0}
                    variant="outline"
                  >
                    Previous
                  </Button>
                  <Button
                    onClick={() => handlePageChange(pagination.currentPage + 1)}
                    disabled={pagination.currentPage >= pagination.totalPages - 1}
                    variant="outline"
                  >
                    Next
                  </Button>
                </div>
                <div className="hidden sm:flex-1 sm:flex sm:items-center sm:justify-between">
                  <div>
                    <p className="text-sm text-gray-700">
                      Showing{' '}
                      <span className="font-medium">
                        {pagination.currentPage * pagination.pageSize + 1}
                      </span>{' '}
                      to{' '}
                      <span className="font-medium">
                        {Math.min(
                          (pagination.currentPage + 1) * pagination.pageSize,
                          pagination.totalElements
                        )}
                      </span>{' '}
                      of{' '}
                      <span className="font-medium">
                        {pagination.totalElements}
                      </span>{' '}
                      results
                    </p>
                  </div>
                  <div>
                    <nav className="relative z-0 inline-flex rounded-md shadow-sm -space-x-px">
                      <Button
                        onClick={() => handlePageChange(pagination.currentPage - 1)}
                        disabled={pagination.currentPage === 0}
                        variant="outline"
                        className="rounded-l-md"
                      >
                        Previous
                      </Button>
                      <Button
                        onClick={() => handlePageChange(pagination.currentPage + 1)}
                        disabled={pagination.currentPage >= pagination.totalPages - 1}
                        variant="outline"
                        className="rounded-r-md"
                      >
                        Next
                      </Button>
                    </nav>
                  </div>
                </div>
              </div>
            )}
          </>
        )}
      </div>
    </div>
  );
};

export default UserList;
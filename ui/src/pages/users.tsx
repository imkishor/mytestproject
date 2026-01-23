import React, { useState } from 'react';
import UserList from '../components/users/UserList';
import { Plus } from 'lucide-react';
import Button from '../components/ui/Button';

interface User {
  id: string;
  username: string;
  email: string;
  firstName?: string;
  lastName?: string;
  roles: string[];
}

const UsersPage: React.FC = () => {
  const [selectedUser, setSelectedUser] = useState<User | null>(null);
  const [showCreateForm, setShowCreateForm] = useState(false);
  const [showEditForm, setShowEditForm] = useState(false);

  const handleUserSelect = (user: User) => {
    setSelectedUser(user);
    console.log('Selected user:', user);
  };

  const handleUserCreate = () => {
    setShowCreateForm(true);
    console.log('Create new user');
  };

  const handleUserEdit = (user: User) => {
    setSelectedUser(user);
    setShowEditForm(true);
    console.log('Edit user:', user);
  };

  const handleUserDelete = (user: User) => {
    console.log('User deleted:', user);
    // Refresh the list will be handled by the UserList component
  };

  return (
    <div className="space-y-6">
      <UserList
        onUserSelect={handleUserSelect}
        onUserCreate={handleUserCreate}
        onUserEdit={handleUserEdit}
        onUserDelete={handleUserDelete}
      />

      {/* User Details Modal/Panel - placeholder for future implementation */}
      {selectedUser && !showEditForm && (
        <div className="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
          <div className="relative top-20 mx-auto p-5 border w-96 shadow-lg rounded-md bg-white">
            <div className="mt-3">
              <h3 className="text-lg font-medium text-gray-900 mb-4">
                User Details
              </h3>
              <div className="space-y-2 text-sm">
                <p><span className="font-medium">Username:</span> {selectedUser.username}</p>
                <p><span className="font-medium">Email:</span> {selectedUser.email}</p>
                {selectedUser.firstName && (
                  <p><span className="font-medium">First Name:</span> {selectedUser.firstName}</p>
                )}
                {selectedUser.lastName && (
                  <p><span className="font-medium">Last Name:</span> {selectedUser.lastName}</p>
                )}
                <p><span className="font-medium">Roles:</span> {selectedUser.roles.join(', ')}</p>
              </div>
              <div className="flex justify-end space-x-3 mt-6">
                <Button
                  onClick={() => setSelectedUser(null)}
                  variant="outline"
                >
                  Close
                </Button>
                <Button
                  onClick={() => {
                    setShowEditForm(true);
                  }}
                  variant="primary"
                >
                  Edit User
                </Button>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Create User Modal - placeholder */}
      {showCreateForm && (
        <div className="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
          <div className="relative top-20 mx-auto p-5 border w-96 shadow-lg rounded-md bg-white">
            <div className="mt-3">
              <h3 className="text-lg font-medium text-gray-900 mb-4">
                Create New User
              </h3>
              <p className="text-sm text-gray-600 mb-4">
                User creation form will be implemented here.
              </p>
              <div className="flex justify-end space-x-3">
                <Button
                  onClick={() => setShowCreateForm(false)}
                  variant="outline"
                >
                  Cancel
                </Button>
                <Button
                  onClick={() => {
                    // Implement user creation logic
                    setShowCreateForm(false);
                  }}
                  variant="primary"
                >
                  Create User
                </Button>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Edit User Modal - placeholder */}
      {showEditForm && selectedUser && (
        <div className="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
          <div className="relative top-20 mx-auto p-5 border w-96 shadow-lg rounded-md bg-white">
            <div className="mt-3">
              <h3 className="text-lg font-medium text-gray-900 mb-4">
                Edit User: {selectedUser.username}
              </h3>
              <p className="text-sm text-gray-600 mb-4">
                User edit form will be implemented here.
              </p>
              <div className="flex justify-end space-x-3">
                <Button
                  onClick={() => {
                    setShowEditForm(false);
                    setSelectedUser(null);
                  }}
                  variant="outline"
                >
                  Cancel
                </Button>
                <Button
                  onClick={() => {
                    // Implement user update logic
                    setShowEditForm(false);
                    setSelectedUser(null);
                  }}
                  variant="primary"
                >
                  Save Changes
                </Button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default UsersPage;
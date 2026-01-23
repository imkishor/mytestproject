import React, { useState, useEffect } from 'react';
import { useQuery } from 'react-query';
import { userService } from '../services/userService';
import { transactionService } from '../services/transactionService';
import MessageDisplay from '../components/ui/MessageDisplay';
import { Users, DollarSign, TrendingUp, Activity } from 'lucide-react';

interface DashboardStats {
  totalUsers: number;
  totalTransactions: number;
  totalAmount: number;
  recentActivity: number;
}

const Dashboard: React.FC = () => {
  const [stats, setStats] = useState<DashboardStats>({
    totalUsers: 0,
    totalTransactions: 0,
    totalAmount: 0,
    recentActivity: 0
  });

  // Fetch users data
  const {
    data: usersData,
    isLoading: usersLoading,
    error: usersError
  } = useQuery('dashboard-users', () => userService.getAllUsers({ page: 0, size: 1 }), {
    staleTime: 5 * 60 * 1000 // 5 minutes
  });

  useEffect(() => {
    if (usersData?.success && usersData.data) {
      const listResponse = usersData.data as any;
      if (listResponse.data?.totalElements) {
        setStats(prev => ({
          ...prev,
          totalUsers: listResponse.data.totalElements
        }));
      }
    }
  }, [usersData]);

  const statCards = [
    {
      title: 'Total Users',
      value: stats.totalUsers.toLocaleString(),
      icon: Users,
      color: 'bg-blue-500',
      change: '+12%'
    },
    {
      title: 'Transactions',
      value: stats.totalTransactions.toLocaleString(),
      icon: DollarSign,
      color: 'bg-green-500',
      change: '+8%'
    },
    {
      title: 'Total Amount',
      value: `$${stats.totalAmount.toLocaleString()}`,
      icon: TrendingUp,
      color: 'bg-purple-500',
      change: '+15%'
    },
    {
      title: 'Recent Activity',
      value: stats.recentActivity.toLocaleString(),
      icon: Activity,
      color: 'bg-orange-500',
      change: '+5%'
    }
  ];

  return (
    <div className="space-y-6">
      {/* Header */}
      <div>
        <h1 className="text-2xl font-bold text-gray-900">Dashboard</h1>
        <p className="mt-1 text-sm text-gray-600">
          Welcome back! Here's what's happening with your banking system.
        </p>
      </div>

      {/* Error handling */}
      {usersError && (
        <MessageDisplay
          message={{
            messageType: 'SYSTEM_ERROR',
            code: 'INTERNAL_SERVER_ERROR',
            message: 'Failed to load dashboard data',
            timestamp: new Date().toISOString()
          }}
        />
      )}

      {/* Stats Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        {statCards.map((stat, index) => {
          const Icon = stat.icon;
          return (
            <div
              key={stat.title}
              className="bg-white rounded-lg shadow-sm border border-gray-200 p-6"
            >
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm font-medium text-gray-600">
                    {stat.title}
                  </p>
                  <p className="text-2xl font-bold text-gray-900">
                    {usersLoading && index === 0 ? (
                      <span className="animate-pulse bg-gray-200 rounded h-8 w-16 block"></span>
                    ) : (
                      stat.value
                    )}
                  </p>
                </div>
                <div className={`p-3 rounded-full ${stat.color}`}>
                  <Icon className="h-6 w-6 text-white" />
                </div>
              </div>
              <div className="mt-4 flex items-center">
                <span className="text-sm font-medium text-green-600">
                  {stat.change}
                </span>
                <span className="text-sm text-gray-500 ml-1">
                  from last month
                </span>
              </div>
            </div>
          );
        })}
      </div>

      {/* Recent Activity Section */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Recent Users */}
        <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-lg font-medium text-gray-900">Recent Users</h3>
            <a
              href="/users"
              className="text-sm text-blue-600 hover:text-blue-500"
            >
              View all
            </a>
          </div>
          
          {usersLoading ? (
            <div className="space-y-3">
              {[...Array(3)].map((_, i) => (
                <div key={i} className="animate-pulse flex items-center space-x-3">
                  <div className="h-10 w-10 bg-gray-200 rounded-full"></div>
                  <div className="flex-1 space-y-2">
                    <div className="h-4 bg-gray-200 rounded w-3/4"></div>
                    <div className="h-3 bg-gray-200 rounded w-1/2"></div>
                  </div>
                </div>
              ))}
            </div>
          ) : (
            <div className="space-y-3">
              {usersData?.success && usersData.data ? (
                <p className="text-sm text-gray-500">
                  {(usersData.data as any).data?.totalElements || 0} total users registered
                </p>
              ) : (
                <p className="text-sm text-gray-500">No user data available</p>
              )}
            </div>
          )}
        </div>

        {/* Recent Transactions */}
        <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-lg font-medium text-gray-900">Recent Transactions</h3>
            <a
              href="/transactions"
              className="text-sm text-blue-600 hover:text-blue-500"
            >
              View all
            </a>
          </div>
          
          <div className="space-y-3">
            <p className="text-sm text-gray-500">
              Transaction data will be displayed here when available
            </p>
          </div>
        </div>
      </div>

      {/* Quick Actions */}
      <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
        <h3 className="text-lg font-medium text-gray-900 mb-4">Quick Actions</h3>
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <a
            href="/users"
            className="flex items-center p-4 border border-gray-200 rounded-lg hover:bg-gray-50 transition-colors"
          >
            <Users className="h-8 w-8 text-blue-600 mr-3" />
            <div>
              <p className="font-medium text-gray-900">Manage Users</p>
              <p className="text-sm text-gray-500">Create and manage user accounts</p>
            </div>
          </a>
          
          <a
            href="/transactions"
            className="flex items-center p-4 border border-gray-200 rounded-lg hover:bg-gray-50 transition-colors"
          >
            <DollarSign className="h-8 w-8 text-green-600 mr-3" />
            <div>
              <p className="font-medium text-gray-900">New Transaction</p>
              <p className="text-sm text-gray-500">Process financial transactions</p>
            </div>
          </a>
          
          <a
            href="/reports"
            className="flex items-center p-4 border border-gray-200 rounded-lg hover:bg-gray-50 transition-colors"
          >
            <TrendingUp className="h-8 w-8 text-purple-600 mr-3" />
            <div>
              <p className="font-medium text-gray-900">View Reports</p>
              <p className="text-sm text-gray-500">Analyze system performance</p>
            </div>
          </a>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;
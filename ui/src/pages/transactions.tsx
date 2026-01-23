import React, { useState } from 'react';
import TransactionForm from '../components/transactions/TransactionForm';
import { DollarSign, Plus } from 'lucide-react';
import Button from '../components/ui/Button';
import MessageDisplay from '../components/ui/MessageDisplay';

const TransactionsPage: React.FC = () => {
  const [showCreateForm, setShowCreateForm] = useState(false);
  const [message, setMessage] = useState<any>(null);
  const [defaultAccountId] = useState('550e8400-e29b-41d4-a716-446655440000'); // Mock account ID

  const handleTransactionSuccess = (response: any) => {
    setMessage(response);
    setShowCreateForm(false);
    console.log('Transaction created successfully:', response);
  };

  const handleTransactionError = (error: any) => {
    console.error('Transaction failed:', error);
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div className="flex items-center space-x-3">
          <DollarSign className="h-8 w-8 text-blue-600" />
          <div>
            <h1 className="text-2xl font-bold text-gray-900">Transactions</h1>
            <p className="text-sm text-gray-600">
              Manage financial transactions and account operations
            </p>
          </div>
        </div>
        
        <Button
          onClick={() => setShowCreateForm(true)}
          variant="primary"
          className="flex items-center space-x-2"
        >
          <Plus className="h-4 w-4" />
          <span>New Transaction</span>
        </Button>
      </div>

      {/* Messages */}
      {message && (
        <MessageDisplay
          message={message}
          onDismiss={() => setMessage(null)}
        />
      )}

      {/* Transaction Form */}
      {showCreateForm ? (
        <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
          <div className="flex items-center justify-between mb-6">
            <h2 className="text-lg font-medium text-gray-900">
              Create New Transaction
            </h2>
            <Button
              onClick={() => setShowCreateForm(false)}
              variant="outline"
              size="sm"
            >
              Cancel
            </Button>
          </div>
          
          <TransactionForm
            accountId={defaultAccountId}
            onSuccess={handleTransactionSuccess}
            onError={handleTransactionError}
            onCancel={() => setShowCreateForm(false)}
          />
        </div>
      ) : (
        /* Transaction List Placeholder */
        <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-8">
          <div className="text-center">
            <DollarSign className="mx-auto h-12 w-12 text-gray-400" />
            <h3 className="mt-2 text-sm font-medium text-gray-900">
              No transactions yet
            </h3>
            <p className="mt-1 text-sm text-gray-500">
              Create your first transaction to get started.
            </p>
            <div className="mt-6">
              <Button
                onClick={() => setShowCreateForm(true)}
                variant="primary"
                className="flex items-center space-x-2"
              >
                <Plus className="h-4 w-4" />
                <span>Create Transaction</span>
              </Button>
            </div>
          </div>
        </div>
      )}

      {/* Transaction History Placeholder */}
      <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
        <h3 className="text-lg font-medium text-gray-900 mb-4">
          Transaction History
        </h3>
        
        <div className="space-y-4">
          <div className="flex items-center justify-between py-3 border-b border-gray-200">
            <div className="flex items-center space-x-3">
              <div className="flex-shrink-0">
                <div className="h-8 w-8 bg-green-100 rounded-full flex items-center justify-center">
                  <DollarSign className="h-4 w-4 text-green-600" />
                </div>
              </div>
              <div>
                <p className="text-sm font-medium text-gray-900">
                  Sample Transaction
                </p>
                <p className="text-sm text-gray-500">
                  Deposit - Account ending in 0000
                </p>
              </div>
            </div>
            <div className="text-right">
              <p className="text-sm font-medium text-green-600">
                +$1,000.00
              </p>
              <p className="text-sm text-gray-500">
                Today, 2:30 PM
              </p>
            </div>
          </div>
          
          <div className="text-center py-8">
            <p className="text-sm text-gray-500">
              Transaction history will be displayed here when available.
            </p>
          </div>
        </div>
      </div>
    </div>
  );
};

export default TransactionsPage;
import React, { useState } from 'react';
import { useForm } from 'react-hook-form';
import { yupResolver } from '@hookform/resolvers/yup';
import * as yup from 'yup';
import { CreateTransactionRequest, ValidationErrorResponse } from '../../types/api';
import { transactionService } from '../../services/transactionService';
import Button from '../ui/Button';
import Input from '../ui/Input';
import MessageDisplay from '../ui/MessageDisplay';
import ValidationErrorDisplay from '../ui/ValidationErrorDisplay';
import { DollarSign, ArrowUpCircle, ArrowDownCircle, ArrowRightLeft } from 'lucide-react';

const transactionSchema = yup.object().shape({
  amount: yup
    .number()
    .required('Amount is required')
    .positive('Amount must be positive')
    .min(0.01, 'Minimum amount is $0.01'),
  transactionType: yup
    .string()
    .required('Transaction type is required')
    .oneOf(['DEPOSIT', 'WITHDRAWAL', 'TRANSFER'], 'Invalid transaction type'),
  description: yup
    .string()
    .required('Description is required')
    .max(255, 'Description must not exceed 255 characters'),
  targetAccountId: yup
    .string()
    .when('transactionType', {
      is: 'TRANSFER',
      then: (schema) => schema.required('Target account is required for transfers'),
      otherwise: (schema) => schema.notRequired()
    })
});

interface TransactionFormProps {
  accountId: string;
  onSuccess?: (response: any) => void;
  onError?: (error: any) => void;
  onCancel?: () => void;
}

const TransactionForm: React.FC<TransactionFormProps> = ({
  accountId,
  onSuccess,
  onError,
  onCancel
}) => {
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState<any>(null);
  const [validationErrors, setValidationErrors] = useState<ValidationErrorResponse | null>(null);

  const {
    register,
    handleSubmit,
    formState: { errors },
    watch,
    reset
  } = useForm<CreateTransactionRequest>({
    resolver: yupResolver(transactionSchema),
    defaultValues: {
      transactionType: 'DEPOSIT'
    }
  });

  const transactionType = watch('transactionType');

  const onSubmit = async (data: CreateTransactionRequest) => {
    setLoading(true);
    setMessage(null);
    setValidationErrors(null);

    try {
      // First validate the transaction
      const validationResponse = await transactionService.validateTransaction(accountId, data);
      
      if (!validationResponse.success) {
        if (validationResponse.error?.messageType === 'VALIDATION' && 'errors' in validationResponse.error) {
          setValidationErrors(validationResponse.error as ValidationErrorResponse);
        } else {
          setMessage(validationResponse.error);
        }
        onError?.(validationResponse.error);
        return;
      }

      // If validation passes, create the transaction
      const response = await transactionService.createTransaction(accountId, data);

      if (response.success) {
        setMessage(response.data);
        reset();
        onSuccess?.(response.data);
      } else if (response.error) {
        if (response.error.messageType === 'VALIDATION' && 'errors' in response.error) {
          setValidationErrors(response.error as ValidationErrorResponse);
        } else {
          setMessage(response.error);
        }
        onError?.(response.error);
      }
    } catch (error) {
      console.error('Transaction error:', error);
      setMessage({
        messageType: 'SYSTEM_ERROR',
        code: 'INTERNAL_SERVER_ERROR',
        message: 'An unexpected error occurred. Please try again.',
        timestamp: new Date().toISOString()
      });
      onError?.(error);
    } finally {
      setLoading(false);
    }
  };

  const getTransactionIcon = (type: string) => {
    switch (type) {
      case 'DEPOSIT':
        return <ArrowUpCircle className="h-5 w-5 text-green-600" />;
      case 'WITHDRAWAL':
        return <ArrowDownCircle className="h-5 w-5 text-red-600" />;
      case 'TRANSFER':
        return <ArrowRightLeft className="h-5 w-5 text-blue-600" />;
      default:
        return <DollarSign className="h-5 w-5 text-gray-600" />;
    }
  };

  return (
    <div className="w-full max-w-md mx-auto">
      <div className="bg-white shadow-lg rounded-lg p-6">
        <div className="text-center mb-6">
          <DollarSign className="mx-auto h-12 w-12 text-blue-600" />
          <h2 className="mt-2 text-2xl font-bold text-gray-900">New Transaction</h2>
          <p className="mt-1 text-sm text-gray-600">
            Create a new financial transaction
          </p>
        </div>

        {/* Display messages */}
        {message && (
          <div className="mb-4">
            <MessageDisplay
              message={message}
              onDismiss={() => setMessage(null)}
            />
          </div>
        )}

        {/* Display validation errors */}
        {validationErrors && (
          <div className="mb-4">
            <ValidationErrorDisplay
              errorResponse={validationErrors}
            />
          </div>
        )}

        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
          {/* Transaction Type */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Transaction Type *
            </label>
            <div className="grid grid-cols-3 gap-3">
              {[
                { value: 'DEPOSIT', label: 'Deposit', icon: 'ArrowUpCircle' },
                { value: 'WITHDRAWAL', label: 'Withdrawal', icon: 'ArrowDownCircle' },
                { value: 'TRANSFER', label: 'Transfer', icon: 'ArrowRightLeft' }
              ].map((type) => (
                <label
                  key={type.value}
                  className={`relative flex items-center justify-center p-3 border rounded-lg cursor-pointer transition-colors ${
                    transactionType === type.value
                      ? 'border-blue-500 bg-blue-50'
                      : 'border-gray-300 hover:bg-gray-50'
                  }`}
                >
                  <input
                    type="radio"
                    value={type.value}
                    {...register('transactionType')}
                    className="sr-only"
                  />
                  <div className="text-center">
                    {getTransactionIcon(type.value)}
                    <span className="mt-1 block text-xs font-medium">
                      {type.label}
                    </span>
                  </div>
                </label>
              ))}
            </div>
            {errors.transactionType && (
              <p className="mt-1 text-sm text-red-600">
                {errors.transactionType.message}
              </p>
            )}
          </div>

          {/* Amount */}
          <Input
            label="Amount"
            type="number"
            step="0.01"
            min="0.01"
            placeholder="0.00"
            error={errors.amount?.message}
            {...register('amount')}
          />

          {/* Target Account (for transfers) */}
          {transactionType === 'TRANSFER' && (
            <Input
              label="Target Account ID"
              type="text"
              placeholder="Enter target account ID"
              error={errors.targetAccountId?.message}
              {...register('targetAccountId')}
            />
          )}

          {/* Description */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Description *
            </label>
            <textarea
              rows={3}
              placeholder="Enter transaction description"
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              {...register('description')}
            />
            {errors.description && (
              <p className="mt-1 text-sm text-red-600">
                {errors.description.message}
              </p>
            )}
          </div>

          {/* Action Buttons */}
          <div className="flex space-x-3 pt-4">
            <Button
              type="submit"
              variant="primary"
              size="lg"
              loading={loading}
              className="flex-1"
            >
              {loading ? 'Processing...' : 'Create Transaction'}
            </Button>
            
            {onCancel && (
              <Button
                type="button"
                variant="outline"
                size="lg"
                onClick={onCancel}
                className="flex-1"
              >
                Cancel
              </Button>
            )}
          </div>
        </form>
      </div>
    </div>
  );
};

export default TransactionForm;
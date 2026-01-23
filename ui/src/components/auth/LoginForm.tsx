import React, { useState } from 'react';
import { useForm } from 'react-hook-form';
import { yupResolver } from '@hookform/resolvers/yup';
import * as yup from 'yup';
import { LoginRequest, ValidationErrorResponse } from '../../types/api';
import { authService } from '../../services/authService';
import Button from '../ui/Button';
import Input from '../ui/Input';
import MessageDisplay from '../ui/MessageDisplay';
import ValidationErrorDisplay from '../ui/ValidationErrorDisplay';
import { LogIn } from 'lucide-react';

const loginSchema = yup.object().shape({
  username: yup
    .string()
    .required('Username is required')
    .min(3, 'Username must be at least 3 characters')
    .max(50, 'Username must not exceed 50 characters'),
  password: yup
    .string()
    .required('Password is required')
    .min(8, 'Password must be at least 8 characters')
    .max(100, 'Password must not exceed 100 characters')
});

interface LoginFormProps {
  onSuccess?: () => void;
  onError?: (error: any) => void;
}

const LoginForm: React.FC<LoginFormProps> = ({ onSuccess, onError }) => {
  const [loading, setLoading] = useState(false);
  const [authMessage, setAuthMessage] = useState<any>(null);
  const [validationErrors, setValidationErrors] = useState<ValidationErrorResponse | null>(null);

  const {
    register,
    handleSubmit,
    formState: { errors },
    reset
  } = useForm<LoginRequest>({
    resolver: yupResolver(loginSchema)
  });

  const onSubmit = async (data: LoginRequest) => {
    setLoading(true);
    setAuthMessage(null);
    setValidationErrors(null);

    try {
      const response = await authService.login(data);

      if (response.success) {
        setAuthMessage(response.data);
        reset();
        onSuccess?.();
      } else if (response.error) {
        // Check if it's a validation error
        if (response.error.messageType === 'VALIDATION' && 'errors' in response.error) {
          setValidationErrors(response.error as ValidationErrorResponse);
        } else {
          setAuthMessage(response.error);
        }
        onError?.(response.error);
      }
    } catch (error) {
      console.error('Login error:', error);
      setAuthMessage({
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

  return (
    <div className="w-full max-w-md mx-auto">
      <div className="bg-white shadow-lg rounded-lg p-6">
        <div className="text-center mb-6">
          <LogIn className="mx-auto h-12 w-12 text-blue-600" />
          <h2 className="mt-2 text-2xl font-bold text-gray-900">Sign In</h2>
          <p className="mt-1 text-sm text-gray-600">
            Enter your credentials to access your account
          </p>
        </div>

        {/* Display authentication messages */}
        {authMessage && (
          <div className="mb-4">
            <MessageDisplay
              message={authMessage}
              onDismiss={() => setAuthMessage(null)}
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
          <Input
            label="Username"
            type="text"
            placeholder="Enter your username"
            error={errors.username?.message}
            {...register('username')}
          />

          <Input
            label="Password"
            type="password"
            placeholder="Enter your password"
            error={errors.password?.message}
            {...register('password')}
          />

          <Button
            type="submit"
            variant="primary"
            size="lg"
            loading={loading}
            className="w-full"
          >
            {loading ? 'Signing In...' : 'Sign In'}
          </Button>
        </form>

        <div className="mt-4 text-center">
          <p className="text-sm text-gray-600">
            Don't have an account?{' '}
            <a href="#" className="font-medium text-blue-600 hover:text-blue-500">
              Contact your administrator
            </a>
          </p>
        </div>
      </div>
    </div>
  );
};

export default LoginForm;
import React from 'react';
import { useRouter } from 'next/router';
import LoginForm from '../components/auth/LoginForm';

const LoginPage: React.FC = () => {
  const router = useRouter();

  const handleLoginSuccess = () => {
    // Redirect will be handled by the auth event listener in _app.tsx
    console.log('Login successful');
  };

  const handleLoginError = (error: any) => {
    console.error('Login failed:', error);
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-50 py-12 px-4 sm:px-6 lg:px-8">
      <LoginForm
        onSuccess={handleLoginSuccess}
        onError={handleLoginError}
      />
    </div>
  );
};

export default LoginPage;
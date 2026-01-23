'use client';

import React, { useState } from 'react';
import { MessageList } from '@/components/messages/MessageList';
import { useMessages, useMessageActions } from '@/hooks/useMessages';
import { MessageFilters } from '@/types/api';
import { Button } from '@/components/ui/Button';
import { useToast } from '@/components/ui/Toast';
import {
  BellIcon,
  Cog6ToothIcon,
  MoonIcon,
  SunIcon,
} from '@heroicons/react/24/outline';
import { useTheme } from 'next-themes';

export default function HomePage() {
  const [filters, setFilters] = useState<MessageFilters>({});
  const { theme, setTheme } = useTheme();
  const { showMessage } = useToast();
  
  const {
    data: messagesData,
    isLoading,
    error,
    refetch,
  } = useMessages(filters);
  
  const { acknowledgeMessage, dismissMessage } = useMessageActions();

  const handleRefresh = () => {
    refetch();
    showMessage('INFO', 'Refreshing messages...');
  };

  const handleThemeToggle = () => {
    setTheme(theme === 'dark' ? 'light' : 'dark');
  };

  const handleTestNotifications = () => {
    showMessage('SUCCESS', 'Test Success', 'This is a test success message');
    setTimeout(() => {
      showMessage('WARNING', 'Test Warning', 'This is a test warning message');
    }, 1000);
    setTimeout(() => {
      showMessage('ERROR', 'Test Error', 'This is a test error message');
    }, 2000);
    setTimeout(() => {
      showMessage('INFO', 'Test Info', 'This is a test info message');
    }, 3000);
  };

  return (
    <div className="min-h-screen bg-neutral-50 dark:bg-neutral-900">
      {/* Header */}
      <header className="bg-white dark:bg-neutral-800 border-b border-neutral-200 dark:border-neutral-700">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex items-center justify-between h-16">
            <div className="flex items-center gap-3">
              <BellIcon className="h-8 w-8 text-primary-600 dark:text-primary-400" />
              <div>
                <h1 className="text-xl font-semibold text-neutral-900 dark:text-neutral-100">
                  Banking Message System
                </h1>
                <p className="text-sm text-neutral-600 dark:text-neutral-400">
                  Standardized message display and management
                </p>
              </div>
            </div>
            
            <div className="flex items-center gap-3">
              <Button
                variant="outline"
                size="sm"
                onClick={handleTestNotifications}
                className="hidden sm:inline-flex"
              >
                Test Notifications
              </Button>
              
              <Button
                variant="outline"
                size="sm"
                onClick={handleRefresh}
                loading={isLoading}
              >
                Refresh
              </Button>
              
              <Button
                variant="ghost"
                size="sm"
                onClick={handleThemeToggle}
                aria-label="Toggle theme"
              >
                {theme === 'dark' ? (
                  <SunIcon className="h-5 w-5" />
                ) : (
                  <MoonIcon className="h-5 w-5" />
                )}
              </Button>
            </div>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="space-y-6">
          {/* Page Header */}
          <div className="text-center space-y-2">
            <h2 className="text-2xl font-bold text-neutral-900 dark:text-neutral-100">
              Message Center
            </h2>
            <p className="text-neutral-600 dark:text-neutral-400">
              View and manage system messages, notifications, and alerts
            </p>
          </div>

          {/* Statistics Cards */}
          {messagesData && (
            <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
              <div className="bg-white dark:bg-neutral-800 rounded-lg p-4 border border-neutral-200 dark:border-neutral-700">
                <div className="text-2xl font-bold text-neutral-900 dark:text-neutral-100">
                  {messagesData.totalElements}
                </div>
                <div className="text-sm text-neutral-600 dark:text-neutral-400">
                  Total Messages
                </div>
              </div>
              
              <div className="bg-white dark:bg-neutral-800 rounded-lg p-4 border border-neutral-200 dark:border-neutral-700">
                <div className="text-2xl font-bold text-success-600 dark:text-success-400">
                  {messagesData.messages.filter(m => m.severity === 'SUCCESS').length}
                </div>
                <div className="text-sm text-neutral-600 dark:text-neutral-400">
                  Success
                </div>
              </div>
              
              <div className="bg-white dark:bg-neutral-800 rounded-lg p-4 border border-neutral-200 dark:border-neutral-700">
                <div className="text-2xl font-bold text-warning-600 dark:text-warning-400">
                  {messagesData.messages.filter(m => m.severity === 'WARNING').length}
                </div>
                <div className="text-sm text-neutral-600 dark:text-neutral-400">
                  Warnings
                </div>
              </div>
              
              <div className="bg-white dark:bg-neutral-800 rounded-lg p-4 border border-neutral-200 dark:border-neutral-700">
                <div className="text-2xl font-bold text-error-600 dark:text-error-400">
                  {messagesData.messages.filter(m => m.severity === 'ERROR' || m.severity === 'CRITICAL').length}
                </div>
                <div className="text-sm text-neutral-600 dark:text-neutral-400">
                  Errors
                </div>
              </div>
            </div>
          )}

          {/* Messages List */}
          <div className="bg-white dark:bg-neutral-800 rounded-lg border border-neutral-200 dark:border-neutral-700">
            <div className="p-6">
              <MessageList
                messages={messagesData?.messages || []}
                loading={isLoading}
                error={error?.message}
                onAcknowledge={acknowledgeMessage}
                onDismiss={dismissMessage}
                showFilters={true}
              />
            </div>
          </div>
        </div>
      </main>

      {/* Footer */}
      <footer className="bg-white dark:bg-neutral-800 border-t border-neutral-200 dark:border-neutral-700 mt-16">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
          <div className="text-center text-sm text-neutral-600 dark:text-neutral-400">
            <p>
              Banking Message System v1.0.0 • Built with Next.js, TypeScript, and Tailwind CSS
            </p>
            <p className="mt-1">
              © 2024 Banking App. All rights reserved.
            </p>
          </div>
        </div>
      </footer>
    </div>
  );
}

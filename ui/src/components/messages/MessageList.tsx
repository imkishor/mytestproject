import React, { useState, useMemo } from 'react';
import { clsx } from 'clsx';
import {
  FunnelIcon,
  MagnifyingGlassIcon,
  ArrowUpIcon,
  ArrowDownIcon,
} from '@heroicons/react/24/outline';
import { MessageResponse, MessageType, SeverityLevel, OperationType, MessageFilters } from '@/types/api';
import { MessageDisplay } from './MessageDisplay';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';

export interface MessageListProps {
  messages: MessageResponse[];
  loading?: boolean;
  error?: string;
  onAcknowledge?: (messageId: string) => void;
  onDismiss?: (messageId: string) => void;
  onLoadMore?: () => void;
  hasMore?: boolean;
  compact?: boolean;
  showFilters?: boolean;
  className?: string;
}

type SortField = 'timestamp' | 'severity' | 'type';
type SortDirection = 'asc' | 'desc';

const MessageList: React.FC<MessageListProps> = ({
  messages,
  loading = false,
  error,
  onAcknowledge,
  onDismiss,
  onLoadMore,
  hasMore = false,
  compact = false,
  showFilters = true,
  className,
}) => {
  const [searchTerm, setSearchTerm] = useState('');
  const [filters, setFilters] = useState<Partial<MessageFilters>>({});
  const [sortField, setSortField] = useState<SortField>('timestamp');
  const [sortDirection, setSortDirection] = useState<SortDirection>('desc');
  const [showFilterPanel, setShowFilterPanel] = useState(false);

  // Filter and sort messages
  const filteredAndSortedMessages = useMemo(() => {
    let filtered = messages;

    // Apply search filter
    if (searchTerm) {
      const term = searchTerm.toLowerCase();
      filtered = filtered.filter(
        (message) =>
          message.title.toLowerCase().includes(term) ||
          message.content.toLowerCase().includes(term) ||
          message.type.toLowerCase().includes(term) ||
          message.operation.toLowerCase().includes(term)
      );
    }

    // Apply filters
    if (filters.type) {
      filtered = filtered.filter((message) => message.type === filters.type);
    }
    if (filters.severity) {
      filtered = filtered.filter((message) => message.severity === filters.severity);
    }
    if (filters.operation) {
      filtered = filtered.filter((message) => message.operation === filters.operation);
    }

    // Sort messages
    filtered.sort((a, b) => {
      let aValue: any;
      let bValue: any;

      switch (sortField) {
        case 'timestamp':
          aValue = new Date(a.timestamp).getTime();
          bValue = new Date(b.timestamp).getTime();
          break;
        case 'severity':
          const severityOrder = { CRITICAL: 5, ERROR: 4, WARNING: 3, SUCCESS: 2, INFO: 1 };
          aValue = severityOrder[a.severity as keyof typeof severityOrder];
          bValue = severityOrder[b.severity as keyof typeof severityOrder];
          break;
        case 'type':
          aValue = a.type;
          bValue = b.type;
          break;
        default:
          return 0;
      }

      if (sortDirection === 'asc') {
        return aValue < bValue ? -1 : aValue > bValue ? 1 : 0;
      } else {
        return aValue > bValue ? -1 : aValue < bValue ? 1 : 0;
      }
    });

    return filtered;
  }, [messages, searchTerm, filters, sortField, sortDirection]);

  const handleSort = (field: SortField) => {
    if (sortField === field) {
      setSortDirection(sortDirection === 'asc' ? 'desc' : 'asc');
    } else {
      setSortField(field);
      setSortDirection('desc');
    }
  };

  const clearFilters = () => {
    setSearchTerm('');
    setFilters({});
    setSortField('timestamp');
    setSortDirection('desc');
  };

  const SortButton: React.FC<{ field: SortField; children: React.ReactNode }> = ({ field, children }) => (
    <Button
      variant="ghost"
      size="sm"
      onClick={() => handleSort(field)}
      className={clsx(
        'justify-between',
        sortField === field && 'bg-neutral-100 dark:bg-neutral-800'
      )}
      rightIcon={
        sortField === field ? (
          sortDirection === 'asc' ? (
            <ArrowUpIcon className="h-4 w-4" />
          ) : (
            <ArrowDownIcon className="h-4 w-4" />
          )
        ) : null
      }
    >
      {children}
    </Button>
  );

  if (error) {
    return (
      <div className={clsx('p-6 text-center', className)}>
        <div className="text-error-600 dark:text-error-400">
          <p className="text-lg font-semibold mb-2">Error Loading Messages</p>
          <p className="text-sm">{error}</p>
        </div>
      </div>
    );
  }

  return (
    <div className={clsx('space-y-4', className)}>
      {/* Search and Filters */}
      {showFilters && (
        <div className="space-y-4">
          {/* Search Bar */}
          <div className="flex gap-3">
            <div className="flex-1">
              <Input
                placeholder="Search messages..."
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
                leftIcon={<MagnifyingGlassIcon className="h-5 w-5" />}
              />
            </div>
            <Button
              variant="outline"
              onClick={() => setShowFilterPanel(!showFilterPanel)}
              leftIcon={<FunnelIcon className="h-5 w-5" />}
            >
              Filters
            </Button>
          </div>

          {/* Filter Panel */}
          {showFilterPanel && (
            <div className="p-4 bg-neutral-50 dark:bg-neutral-800 rounded-lg border space-y-4">
              <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                {/* Type Filter */}
                <div>
                  <label className="block text-sm font-medium mb-2">Type</label>
                  <select
                    value={filters.type || ''}
                    onChange={(e) => setFilters({ ...filters, type: e.target.value as MessageType || undefined })}
                    className="w-full rounded-lg border border-neutral-300 dark:border-neutral-600 bg-white dark:bg-neutral-900 px-3 py-2 text-sm"
                  >
                    <option value="">All Types</option>
                    <option value="AUTHENTICATION">Authentication</option>
                    <option value="AUTHORIZATION">Authorization</option>
                    <option value="VALIDATION">Validation</option>
                    <option value="OPERATION_CONFIRMATION">Operation</option>
                    <option value="ENTITY_STATE_NOTIFICATION">Entity State</option>
                    <option value="SYSTEM_NOTIFICATION">System</option>
                    <option value="USER_NOTIFICATION">User</option>
                  </select>
                </div>

                {/* Severity Filter */}
                <div>
                  <label className="block text-sm font-medium mb-2">Severity</label>
                  <select
                    value={filters.severity || ''}
                    onChange={(e) => setFilters({ ...filters, severity: e.target.value as SeverityLevel || undefined })}
                    className="w-full rounded-lg border border-neutral-300 dark:border-neutral-600 bg-white dark:bg-neutral-900 px-3 py-2 text-sm"
                  >
                    <option value="">All Severities</option>
                    <option value="CRITICAL">Critical</option>
                    <option value="ERROR">Error</option>
                    <option value="WARNING">Warning</option>
                    <option value="SUCCESS">Success</option>
                    <option value="INFO">Info</option>
                  </select>
                </div>

                {/* Operation Filter */}
                <div>
                  <label className="block text-sm font-medium mb-2">Operation</label>
                  <select
                    value={filters.operation || ''}
                    onChange={(e) => setFilters({ ...filters, operation: e.target.value as OperationType || undefined })}
                    className="w-full rounded-lg border border-neutral-300 dark:border-neutral-600 bg-white dark:bg-neutral-900 px-3 py-2 text-sm"
                  >
                    <option value="">All Operations</option>
                    <option value="LOGIN">Login</option>
                    <option value="LOGOUT">Logout</option>
                    <option value="TRANSFER">Transfer</option>
                    <option value="PAYMENT">Payment</option>
                    <option value="ACCOUNT_CREATION">Account Creation</option>
                    <option value="ACCOUNT_UPDATE">Account Update</option>
                    <option value="TRANSACTION_PROCESSING">Transaction</option>
                    <option value="PASSWORD_CHANGE">Password Change</option>
                    <option value="PROFILE_UPDATE">Profile Update</option>
                    <option value="BALANCE_INQUIRY">Balance Inquiry</option>
                    <option value="STATEMENT_GENERATION">Statement</option>
                  </select>
                </div>
              </div>

              {/* Sort Options */}
              <div className="flex flex-wrap gap-2">
                <span className="text-sm font-medium">Sort by:</span>
                <SortButton field="timestamp">Date</SortButton>
                <SortButton field="severity">Severity</SortButton>
                <SortButton field="type">Type</SortButton>
              </div>

              {/* Clear Filters */}
              <div className="flex justify-end">
                <Button variant="outline" size="sm" onClick={clearFilters}>
                  Clear All Filters
                </Button>
              </div>
            </div>
          )}
        </div>
      )}

      {/* Results Summary */}
      <div className="flex items-center justify-between text-sm text-neutral-600 dark:text-neutral-400">
        <span>
          {filteredAndSortedMessages.length} of {messages.length} messages
          {searchTerm && ` matching "${searchTerm}"`}
        </span>
      </div>

      {/* Messages List */}
      <div className="space-y-3">
        {loading && messages.length === 0 ? (
          <div className="space-y-3">
            {[...Array(3)].map((_, i) => (
              <div
                key={i}
                className="h-24 bg-neutral-100 dark:bg-neutral-800 rounded-lg animate-pulse"
              />
            ))}
          </div>
        ) : filteredAndSortedMessages.length === 0 ? (
          <div className="text-center py-12">
            <p className="text-neutral-500 dark:text-neutral-400">
              {searchTerm || Object.keys(filters).length > 0
                ? 'No messages match your search criteria.'
                : 'No messages to display.'}
            </p>
          </div>
        ) : (
          filteredAndSortedMessages.map((message) => (
            <MessageDisplay
              key={message.id}
              message={message}
              onAcknowledge={onAcknowledge}
              onDismiss={onDismiss}
              compact={compact}
            />
          ))
        )}
      </div>

      {/* Load More */}
      {hasMore && (
        <div className="text-center pt-4">
          <Button
            variant="outline"
            onClick={onLoadMore}
            loading={loading}
          >
            Load More Messages
          </Button>
        </div>
      )}
    </div>
  );
};

export { MessageList };

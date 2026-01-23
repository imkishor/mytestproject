import type { Meta, StoryObj } from '@storybook/react';
import { fn } from '@storybook/test';
import { MessageDisplay } from '@/components/messages/MessageDisplay';
import { MessageResponse } from '@/types/api';

const baseMockMessage: MessageResponse = {
  id: 'story-message-1',
  type: 'AUTHENTICATION',
  severity: 'SUCCESS',
  operation: 'LOGIN',
  title: 'Login Successful',
  content: 'User has successfully logged into the banking system.',
  timestamp: new Date().toISOString(),
  status: 'ACTIVE',
  userId: 'user-123',
  sessionId: 'session-456',
  correlationId: 'corr-789',
  metadata: {
    ipAddress: '192.168.1.100',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
    loginMethod: 'password',
  },
};

const meta = {
  title: 'Messages/MessageDisplay',
  component: MessageDisplay,
  parameters: {
    layout: 'padded',
    docs: {
      description: {
        component: 'Display component for banking system messages with different severity levels and types.',
      },
    },
  },
  tags: ['autodocs'],
  argTypes: {
    message: {
      control: 'object',
    },
    compact: {
      control: 'boolean',
    },
    showActions: {
      control: 'boolean',
    },
  },
  args: {
    onAcknowledge: fn(),
    onDismiss: fn(),
  },
} satisfies Meta<typeof MessageDisplay>;

export default meta;
type Story = StoryObj<typeof meta>;

export const Success: Story = {
  args: {
    message: {
      ...baseMockMessage,
      severity: 'SUCCESS',
      title: 'Payment Successful',
      content: 'Your payment of $250.00 has been processed successfully.',
      type: 'OPERATION_CONFIRMATION',
      operation: 'PAYMENT',
    },
  },
};

export const Error: Story = {
  args: {
    message: {
      ...baseMockMessage,
      severity: 'ERROR',
      title: 'Authentication Failed',
      content: 'Invalid credentials provided. Please check your username and password.',
      type: 'AUTHENTICATION',
      operation: 'LOGIN',
    },
  },
};

export const Warning: Story = {
  args: {
    message: {
      ...baseMockMessage,
      severity: 'WARNING',
      title: 'Account Limit Exceeded',
      content: 'You have exceeded your daily transaction limit. Please try again tomorrow.',
      type: 'VALIDATION',
      operation: 'TRANSFER',
    },
  },
};

export const Critical: Story = {
  args: {
    message: {
      ...baseMockMessage,
      severity: 'CRITICAL',
      title: 'Account Locked',
      content: 'Your account has been temporarily locked due to suspicious activity. Please contact support.',
      type: 'SYSTEM_NOTIFICATION',
      operation: 'LOGIN',
    },
  },
};

export const Info: Story = {
  args: {
    message: {
      ...baseMockMessage,
      severity: 'INFO',
      title: 'Account Status Updated',
      content: 'Your account verification has been completed and your account is now active.',
      type: 'ENTITY_STATE_NOTIFICATION',
      operation: 'ACCOUNT_UPDATE',
    },
  },
};

export const Compact: Story = {
  args: {
    message: baseMockMessage,
    compact: true,
  },
};

export const WithoutActions: Story = {
  args: {
    message: baseMockMessage,
    showActions: false,
  },
};

export const Acknowledged: Story = {
  args: {
    message: {
      ...baseMockMessage,
      status: 'ACKNOWLEDGED',
    },
  },
};

export const WithMetadata: Story = {
  args: {
    message: {
      ...baseMockMessage,
      metadata: {
        ipAddress: '192.168.1.100',
        userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
        loginMethod: 'password',
        deviceId: 'device-abc123',
        location: 'New York, NY',
        riskScore: 'low',
        transactionId: 'txn-987654321',
        amount: 1500.00,
        currency: 'USD',
      },
    },
  },
};

export const AllSeverities: Story = {
  render: () => (
    <div className="space-y-4">
      <MessageDisplay
        message={{
          ...baseMockMessage,
          id: '1',
          severity: 'SUCCESS',
          title: 'Success Message',
          content: 'This is a success message.',
        }}
        compact
      />
      <MessageDisplay
        message={{
          ...baseMockMessage,
          id: '2',
          severity: 'INFO',
          title: 'Info Message',
          content: 'This is an informational message.',
        }}
        compact
      />
      <MessageDisplay
        message={{
          ...baseMockMessage,
          id: '3',
          severity: 'WARNING',
          title: 'Warning Message',
          content: 'This is a warning message.',
        }}
        compact
      />
      <MessageDisplay
        message={{
          ...baseMockMessage,
          id: '4',
          severity: 'ERROR',
          title: 'Error Message',
          content: 'This is an error message.',
        }}
        compact
      />
      <MessageDisplay
        message={{
          ...baseMockMessage,
          id: '5',
          severity: 'CRITICAL',
          title: 'Critical Message',
          content: 'This is a critical message.',
        }}
        compact
      />
    </div>
  ),
};

export const AllTypes: Story = {
  render: () => (
    <div className="space-y-4">
      <MessageDisplay
        message={{
          ...baseMockMessage,
          id: '1',
          type: 'AUTHENTICATION',
          title: 'Authentication Message',
        }}
        compact
      />
      <MessageDisplay
        message={{
          ...baseMockMessage,
          id: '2',
          type: 'AUTHORIZATION',
          title: 'Authorization Message',
        }}
        compact
      />
      <MessageDisplay
        message={{
          ...baseMockMessage,
          id: '3',
          type: 'VALIDATION',
          title: 'Validation Message',
        }}
        compact
      />
      <MessageDisplay
        message={{
          ...baseMockMessage,
          id: '4',
          type: 'OPERATION_CONFIRMATION',
          title: 'Operation Confirmation',
        }}
        compact
      />
      <MessageDisplay
        message={{
          ...baseMockMessage,
          id: '5',
          type: 'ENTITY_STATE_NOTIFICATION',
          title: 'Entity State Notification',
        }}
        compact
      />
    </div>
  ),
};

import React from 'react';
import { render, screen, fireEvent } from '@testing-library/react';
import { MessageDisplay } from '@/components/messages/MessageDisplay';
import { MessageResponse } from '@/types/api';

const mockMessage: MessageResponse = {
  id: 'test-message-1',
  type: 'AUTHENTICATION',
  severity: 'SUCCESS',
  operation: 'LOGIN',
  title: 'Login Successful',
  content: 'User has successfully logged into the banking system.',
  timestamp: '2024-01-15T10:30:00Z',
  status: 'ACTIVE',
  userId: 'user-123',
  sessionId: 'session-456',
  correlationId: 'corr-789',
  metadata: {
    ipAddress: '192.168.1.100',
    userAgent: 'Mozilla/5.0',
  },
};

describe('MessageDisplay', () => {
  it('renders message content correctly', () => {
    render(<MessageDisplay message={mockMessage} />);
    
    expect(screen.getByText('Login Successful')).toBeInTheDocument();
    expect(screen.getByText('User has successfully logged into the banking system.')).toBeInTheDocument();
    expect(screen.getByText('SUCCESS')).toBeInTheDocument();
    expect(screen.getByText('ACTIVE')).toBeInTheDocument();
  });

  it('renders in compact mode', () => {
    render(<MessageDisplay message={mockMessage} compact={true} />);
    
    expect(screen.getByText('Login Successful')).toBeInTheDocument();
    expect(screen.getByText(/Authentication/)).toBeInTheDocument();
  });

  it('calls onAcknowledge when acknowledge button is clicked', () => {
    const mockAcknowledge = jest.fn();
    render(
      <MessageDisplay 
        message={mockMessage} 
        onAcknowledge={mockAcknowledge}
        showActions={true}
      />
    );
    
    const acknowledgeButton = screen.getByText('Acknowledge');
    fireEvent.click(acknowledgeButton);
    
    expect(mockAcknowledge).toHaveBeenCalledWith('test-message-1');
  });

  it('calls onDismiss when dismiss button is clicked', () => {
    const mockDismiss = jest.fn();
    render(
      <MessageDisplay 
        message={mockMessage} 
        onDismiss={mockDismiss}
        showActions={true}
      />
    );
    
    const dismissButton = screen.getByText('Dismiss');
    fireEvent.click(dismissButton);
    
    expect(mockDismiss).toHaveBeenCalledWith('test-message-1');
  });

  it('does not show action buttons when showActions is false', () => {
    render(
      <MessageDisplay 
        message={mockMessage} 
        showActions={false}
      />
    );
    
    expect(screen.queryByText('Acknowledge')).not.toBeInTheDocument();
    expect(screen.queryByText('Dismiss')).not.toBeInTheDocument();
  });

  it('does not show action buttons when message status is not ACTIVE', () => {
    const acknowledgedMessage = { ...mockMessage, status: 'ACKNOWLEDGED' as const };
    const mockAcknowledge = jest.fn();
    const mockDismiss = jest.fn();
    
    render(
      <MessageDisplay 
        message={acknowledgedMessage} 
        onAcknowledge={mockAcknowledge}
        onDismiss={mockDismiss}
        showActions={true}
      />
    );
    
    expect(screen.queryByText('Acknowledge')).not.toBeInTheDocument();
    expect(screen.queryByText('Dismiss')).not.toBeInTheDocument();
  });

  it('renders metadata details when expanded', () => {
    render(<MessageDisplay message={mockMessage} />);
    
    const detailsButton = screen.getByText('Additional Details');
    fireEvent.click(detailsButton);
    
    expect(screen.getByText(/ipAddress/)).toBeInTheDocument();
    expect(screen.getByText(/userAgent/)).toBeInTheDocument();
  });

  it('applies correct severity styling', () => {
    const errorMessage = { ...mockMessage, severity: 'ERROR' as const };
    render(<MessageDisplay message={errorMessage} />);
    
    const messageContainer = screen.getByRole('alert');
    expect(messageContainer).toHaveClass('border-error-200');
  });

  it('displays formatted timestamp', () => {
    render(<MessageDisplay message={mockMessage} />);
    
    // The exact format may vary, but it should contain the date
    expect(screen.getByText(/Jan 15, 2024/)).toBeInTheDocument();
  });

  it('handles missing optional fields gracefully', () => {
    const minimalMessage: MessageResponse = {
      id: 'minimal-1',
      type: 'SYSTEM_NOTIFICATION',
      severity: 'INFO',
      operation: 'BALANCE_INQUIRY',
      title: 'System Notice',
      content: 'This is a minimal message.',
      timestamp: '2024-01-15T10:30:00Z',
      status: 'ACTIVE',
    };
    
    render(<MessageDisplay message={minimalMessage} />);
    
    expect(screen.getByText('System Notice')).toBeInTheDocument();
    expect(screen.getByText('This is a minimal message.')).toBeInTheDocument();
  });
});

# Banking UI - Frontend Application

A modern, responsive banking system frontend built with Next.js, TypeScript, and Tailwind CSS. This application implements standardized API communication patterns and provides a comprehensive user interface for banking operations including authentication, user management, and financial transactions.

## Features

- **Standardized API Communication**: Consistent message handling across all endpoints
- **Authentication & Authorization**: JWT-based auth with role-based access control
- **User Management**: Complete CRUD operations for user accounts
- **Financial Operations**: Transaction processing with validation and confirmation
- **Responsive Design**: Mobile-first approach with Tailwind CSS
- **Type Safety**: Full TypeScript implementation with strict type checking
- **Error Handling**: Comprehensive error boundaries and user feedback
- **Accessibility**: WCAG compliant with keyboard navigation and screen reader support

## Technology Stack

- **Framework**: Next.js 14
- **Language**: TypeScript
- **Styling**: Tailwind CSS
- **State Management**: React Query for server state
- **HTTP Client**: Axios with interceptors
- **Form Handling**: React Hook Form with Yup validation
- **Icons**: Lucide React
- **Development**: ESLint, Prettier, TypeScript strict mode

## Project Structure

```
ui/
├── src/
│   ├── components/          # Reusable UI components
│   │   ├── auth/           # Authentication components
│   │   ├── layout/         # Layout components (Header, Sidebar, etc.)
│   │   ├── transactions/   # Transaction-related components
│   │   ├── ui/            # Base UI components (Button, Input, etc.)
│   │   └── users/         # User management components
│   ├── lib/               # Utility functions and helpers
│   ├── pages/             # Next.js pages
│   ├── services/          # API services and HTTP client
│   ├── styles/            # Global styles and Tailwind config
│   └── types/             # TypeScript type definitions
├── public/                # Static assets
└── config files           # Next.js, TypeScript, ESLint configs
```

## Getting Started

### Prerequisites

- Node.js 18+ 
- npm or yarn package manager
- Access to the banking API backend

### Installation

1. **Clone the repository and navigate to the UI folder**:
   ```bash
   cd ui
   ```

2. **Install dependencies**:
   ```bash
   npm install
   # or
   yarn install
   ```

3. **Set up environment variables**:
   ```bash
   cp .env.example .env.local
   ```
   
   Edit `.env.local` and configure the required variables:
   ```env
   NEXT_PUBLIC_API_BASE_URL=https://api.banking.com/v1
   ```

4. **Start the development server**:
   ```bash
   npm run dev
   # or
   yarn dev
   ```

5. **Open your browser**:
   Navigate to [http://localhost:3000](http://localhost:3000)

### Available Scripts

- `npm run dev` - Start development server
- `npm run build` - Build for production
- `npm run start` - Start production server
- `npm run lint` - Run ESLint
- `npm run type-check` - Run TypeScript type checking

## API Integration

### Standardized Message Format

All API responses follow a standardized message format:

```typescript
interface StandardMessage {
  messageType: 'AUTHENTICATION' | 'AUTHORIZATION' | 'VALIDATION' | 'OPERATION_SUCCESS' | 'ENTITY_STATE' | 'SYSTEM_ERROR';
  code: string;
  message: string;
  timestamp: string;
  details?: Record<string, any>;
  traceId?: string;
}
```

### HTTP Client Configuration

The application uses a centralized HTTP client with:
- Automatic token management
- Request/response interceptors
- Standardized error handling
- Retry logic for transient failures
- Request tracing

### Authentication Flow

1. User submits login credentials
2. API returns standardized authentication response
3. Token is stored and automatically included in subsequent requests
4. Unauthorized responses trigger automatic logout

## Component Architecture

### Message Display Components

- **MessageDisplay**: Generic component for all message types
- **ValidationErrorDisplay**: Specialized for validation errors
- Both components provide consistent styling and user experience

### Form Components

- **LoginForm**: Authentication with validation
- **TransactionForm**: Financial operations with business rule validation
- All forms use React Hook Form with Yup schemas

### Layout Components

- **Layout**: Main application wrapper with auth checking
- **Header**: Navigation and user menu
- **Sidebar**: Application navigation
- **ErrorBoundary**: Global error handling

## Styling and Design

### Tailwind CSS Configuration

- Custom color palette for banking theme
- Responsive breakpoints
- Custom animations and transitions
- Accessibility-focused design tokens

### Component Styling

- Utility-first approach with Tailwind
- Consistent spacing and typography
- Dark mode ready (configurable)
- Print-friendly styles

## Error Handling

### Client-Side Error Handling

1. **API Errors**: Automatically converted to standardized format
2. **Validation Errors**: Displayed inline with form fields
3. **Network Errors**: User-friendly retry mechanisms
4. **Application Errors**: Caught by error boundaries

### User Feedback

- Toast notifications for operations
- Inline validation messages
- Loading states for async operations
- Error recovery options

## Security Considerations

### Authentication

- JWT tokens with automatic refresh
- Secure token storage
- Session timeout handling
- Role-based access control

### Data Protection

- Input sanitization
- XSS prevention
- CSRF protection headers
- Secure HTTP headers

## Accessibility Features

- Semantic HTML structure
- ARIA labels and descriptions
- Keyboard navigation support
- Screen reader compatibility
- High contrast mode support
- Focus management

## Performance Optimizations

- Code splitting with Next.js
- Image optimization
- React Query caching
- Lazy loading of components
- Bundle size optimization

## Development Guidelines

### Code Style

- TypeScript strict mode enabled
- ESLint with custom rules
- Consistent naming conventions
- Component composition patterns

### Testing Strategy

- Unit tests for utilities and hooks
- Component testing with React Testing Library
- Integration tests for user flows
- E2E tests for critical paths

### Git Workflow

- Feature branch development
- Pull request reviews
- Automated CI/CD pipeline
- Semantic versioning

## Deployment

### Production Build

```bash
npm run build
npm run start
```

### Docker Deployment

```dockerfile
FROM node:18-alpine
WORKDIR /app
COPY package*.json ./
RUN npm ci --only=production
COPY . .
RUN npm run build
EXPOSE 3000
CMD ["npm", "start"]
```

### Environment Configuration

- Development: `.env.local`
- Staging: `.env.staging`
- Production: `.env.production`

## API Endpoints

The application integrates with the following API endpoints:

### Authentication
- `POST /auth/login` - User authentication
- `POST /auth/logout` - User logout

### User Management
- `GET /users` - List users with pagination
- `POST /users` - Create new user
- `GET /users/{id}` - Get user details
- `PUT /users/{id}` - Update user
- `DELETE /users/{id}` - Delete user

### Financial Operations
- `POST /accounts/{id}/transactions` - Create transaction
- `GET /accounts/{id}/transactions` - Get transaction history

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Run linting and type checking
6. Submit a pull request

## Troubleshooting

### Common Issues

1. **API Connection Errors**:
   - Check `NEXT_PUBLIC_API_BASE_URL` in environment variables
   - Verify backend server is running
   - Check network connectivity

2. **Authentication Issues**:
   - Clear browser storage
   - Check token expiration
   - Verify API credentials

3. **Build Errors**:
   - Run `npm run type-check` for TypeScript errors
   - Check ESLint output with `npm run lint`
   - Verify all dependencies are installed

### Support

For technical support or questions:
- Create an issue in the repository
- Contact the development team
- Check the API documentation

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Changelog

### Version 1.0.0
- Initial release with standardized API communication
- Authentication and user management
- Transaction processing
- Responsive design implementation
- Accessibility compliance
- TypeScript strict mode
- Comprehensive error handling
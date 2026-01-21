# Banking File Upload Platform - Frontend

A secure, context-aware file upload platform for banking documents built with Next.js, TypeScript, and Tailwind CSS.

## Features

- ✅ **Context-Specific Upload**: Separate workflows for payment and beneficiary documents
- ✅ **Drag & Drop Interface**: Modern file upload with progress tracking
- ✅ **Security First**: Client-side validation, virus scanning integration, and encrypted uploads
- ✅ **Accessibility**: WCAG 2.1 AA compliant with keyboard navigation and screen reader support
- ✅ **Responsive Design**: Mobile-first design that works across all devices
- ✅ **Real-time Feedback**: Upload progress, error handling, and status updates
- ✅ **Type Safety**: Full TypeScript implementation with API type definitions

## Tech Stack

- **Framework**: Next.js 14 with App Router
- **Language**: TypeScript
- **Styling**: Tailwind CSS
- **State Management**: TanStack Query (React Query)
- **HTTP Client**: Axios with interceptors
- **Forms**: React Hook Form with Zod validation
- **File Upload**: React Dropzone
- **Testing**: Jest + Testing Library + Playwright
- **Mocking**: MSW (Mock Service Worker)
- **Linting**: ESLint + Prettier

## Quick Start

### Prerequisites

- Node.js 18+ and npm 9+
- Git

### Installation

```bash
# Clone the repository
git clone <repository-url>
cd ui

# Install dependencies
npm install

# Copy environment variables
cp .env.example .env.local

# Start development server
npm run dev
```

The application will be available at `http://localhost:3000`.

## Development Commands

```bash
# Development
npm run dev          # Start development server
npm run build        # Build for production
npm run start        # Start production server

# Code Quality
npm run lint         # Run ESLint
npm run lint:fix     # Fix ESLint issues
npm run type-check   # Run TypeScript compiler

# Testing
npm run test         # Run unit tests
npm run test:watch   # Run tests in watch mode
npm run test:coverage # Run tests with coverage
npm run e2e          # Run E2E tests
npm run e2e:ui       # Run E2E tests with UI

# Storybook
npm run storybook    # Start Storybook dev server
npm run build-storybook # Build Storybook
```

## Project Structure

```
src/
├── app/                    # Next.js App Router
│   ├── globals.css         # Global styles
│   ├── layout.tsx          # Root layout
│   ├── page.tsx            # Home page
│   ├── providers.tsx       # React Query provider
│   └── upload/             # Upload pages
│       ├── payment/
│       └── beneficiary/
├── components/             # Reusable components
│   ├── ui/                 # Base UI components
│   └── upload/             # Upload-specific components
├── hooks/                  # Custom React hooks
├── lib/                    # Utilities and configurations
│   └── api-client.ts       # API client with interceptors
├── mocks/                  # MSW mock handlers
└── types/                  # TypeScript type definitions
```

## API Integration

The application integrates with the Multi-Context File Upload API:

### Endpoints Used

- `POST /uploads/payment/{paymentId}/documents` - Upload payment documents
- `POST /uploads/beneficiary/{beneficiaryId}/documents` - Upload beneficiary documents
- `GET /uploads/payment/{paymentId}/documents` - List payment documents
- `GET /uploads/beneficiary/{beneficiaryId}/documents` - List beneficiary documents
- `GET /uploads/{documentId}` - Download document
- `DELETE /uploads/{documentId}` - Delete document
- `GET /uploads/{documentId}/status` - Get processing status
- `GET /uploads/config/{context}` - Get upload configuration

### Authentication

The API client automatically includes JWT tokens from cookies or localStorage:

```typescript
// Set token in cookie (preferred)
Cookies.set('auth_token', 'your-jwt-token');

// Or in localStorage
localStorage.setItem('auth_token', 'your-jwt-token');
```

## File Upload Features

### Supported File Types

- PDF documents (`.pdf`)
- Microsoft Word (`.doc`, `.docx`)
- Images (`.jpg`, `.jpeg`, `.png`)

### Validation Rules

- **File Size**: Maximum 10MB per file
- **File Count**: Up to 5 files per upload
- **File Types**: Context-specific validation
- **Virus Scanning**: Server-side integration
- **Content Validation**: Document type verification

### Upload Contexts

#### Payment Documents
- Invoice
- Receipt
- Authorization
- Supporting Document

#### Beneficiary Documents
- Identity Proof (with expiry date)
- Address Proof
- Bank Statement
- Tax Document
- KYC Document (with expiry date)

## Environment Variables

Create a `.env.local` file:

```env
# API Configuration
NEXT_PUBLIC_API_BASE_URL=https://api.bank.com/v1
NEXT_PUBLIC_ENVIRONMENT=development

# Feature Flags
NEXT_PUBLIC_ENABLE_MSW=true
NEXT_PUBLIC_ENABLE_DEVTOOLS=true

# Security (production only)
NEXT_PUBLIC_CSP_NONCE=
NEXT_PUBLIC_SENTRY_DSN=
```

## Testing Strategy

### Unit Tests

Components and utilities are tested with Jest and Testing Library:

```bash
npm run test
```

### Integration Tests

API integration is tested using MSW mocks:

```bash
npm run test -- --testPathPattern=integration
```

### E2E Tests

Critical user flows are tested with Playwright:

```bash
npm run e2e
```

### Coverage Requirements

- Branches: 70%
- Functions: 70%
- Lines: 70%
- Statements: 70%

## Accessibility

The application follows WCAG 2.1 AA guidelines:

- ✅ Keyboard navigation support
- ✅ Screen reader compatibility
- ✅ High contrast mode support
- ✅ Focus management
- ✅ ARIA labels and descriptions
- ✅ Color contrast compliance

### Testing Accessibility

```bash
# Run accessibility tests
npm run test -- --testNamePattern="accessibility"

# Run E2E accessibility tests
npm run e2e -- --grep="accessibility"
```

## Performance

### Optimization Features

- Code splitting with dynamic imports
- Image optimization with Next.js Image component
- Bundle analysis and tree shaking
- Service Worker for offline support (optional)
- React Query caching and background updates

### Performance Monitoring

```bash
# Analyze bundle size
npm run build && npm run analyze

# Lighthouse CI (if configured)
npm run lighthouse
```

## Security

### Client-Side Security

- Input validation and sanitization
- XSS protection
- CSRF token handling
- Secure cookie configuration
- Content Security Policy headers

### File Upload Security

- File type validation
- File size limits
- Virus scanning integration
- Secure file storage
- Access control validation

## Deployment

### Docker

```bash
# Build Docker image
docker build -t banking-upload-ui .

# Run container
docker run -p 3000:3000 banking-upload-ui
```

### Production Build

```bash
# Build for production
npm run build

# Start production server
npm start
```

### Environment-Specific Builds

```bash
# Staging
NEXT_PUBLIC_ENVIRONMENT=staging npm run build

# Production
NEXT_PUBLIC_ENVIRONMENT=production npm run build
```

## Troubleshooting

### Common Issues

1. **Upload fails with 413 error**
   - Check file size limits in both client and server
   - Verify nginx/proxy configuration

2. **Authentication errors**
   - Ensure JWT token is valid and not expired
   - Check CORS configuration

3. **MSW not working in development**
   - Ensure `public/mockServiceWorker.js` exists
   - Check browser console for service worker errors

4. **TypeScript errors**
   - Run `npm run type-check` to see detailed errors
   - Ensure all dependencies have type definitions

### Debug Mode

```bash
# Enable debug logging
DEBUG=* npm run dev

# Enable React Query devtools
NEXT_PUBLIC_ENABLE_DEVTOOLS=true npm run dev
```

### Logs

```bash
# View application logs
npm run logs

# View error logs only
npm run logs:error
```

## Contributing

1. Follow the existing code style
2. Write tests for new features
3. Update documentation
4. Ensure accessibility compliance
5. Run all checks before submitting:

```bash
npm run lint && npm run type-check && npm run test && npm run build
```

## Support

For technical support or questions:

- Create an issue in the repository
- Contact the development team
- Check the troubleshooting section above

## License

This project is proprietary and confidential. All rights reserved.
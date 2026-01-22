# Banking Export Templates UI

A Next.js frontend application for managing banking account data export templates with real-time data size information and export progress tracking.

## Features

- **Export Template Management**: Browse and manage export templates with detailed information
- **Data Size Calculation**: Real-time calculation and display of export data size
- **Export Operations**: Initiate and track export operations with progress monitoring
- **Responsive Design**: Mobile-first responsive design with Tailwind CSS
- **Type Safety**: Full TypeScript implementation with API type definitions
- **Real-time Updates**: Auto-refreshing data for active operations
- **Accessibility**: WCAG compliant with keyboard navigation and screen reader support

## Technology Stack

- **Framework**: Next.js 14 with App Router
- **Language**: TypeScript
- **Styling**: Tailwind CSS
- **State Management**: TanStack Query (React Query) for server state
- **HTTP Client**: Axios with retry logic and error handling
- **Form Handling**: React Hook Form with Zod validation
- **Icons**: Lucide React
- **Date Handling**: date-fns

## Prerequisites

- Node.js 18.0.0 or higher
- npm 8.0.0 or higher
- Access to the Banking Export Templates API

## Installation

1. **Clone the repository**:
   ```bash
   git clone <repository-url>
   cd ui
   ```

2. **Install dependencies**:
   ```bash
   npm install
   ```

3. **Environment Configuration**:
   ```bash
   cp .env.example .env.local
   ```
   
   Edit `.env.local` with your configuration:
   ```env
   NEXT_PUBLIC_API_BASE_URL=https://api.bank.com/v1
   NEXT_PUBLIC_AUTH_ENABLED=true
   NEXT_PUBLIC_APP_NAME=Banking Export Templates
   ```

## Development

### Start Development Server

```bash
npm run dev
```

The application will be available at `http://localhost:3000`.

### Build for Production

```bash
npm run build
```

### Start Production Server

```bash
npm run start
```

### Type Checking

```bash
npm run type-check
```

### Linting

```bash
npm run lint
```

## Testing

### Run Unit Tests

```bash
npm run test
```

### Run Tests in Watch Mode

```bash
npm run test:watch
```

### Generate Coverage Report

```bash
npm run test:coverage
```

## Project Structure

```
src/
├── app/                    # Next.js App Router pages
│   ├── layout.tsx         # Root layout with providers
│   ├── page.tsx           # Home page (template list)
│   ├── templates/         # Template detail pages
│   └── exports/           # Export status pages
├── components/            # React components
│   ├── ui/               # Reusable UI components
│   ├── DataSizeDisplay.tsx
│   └── ExportTemplateCard.tsx
├── hooks/                # Custom React hooks
│   └── useExportTemplates.ts
├── lib/                  # Utility libraries
│   └── api-client.ts     # API client configuration
├── types/                # TypeScript type definitions
│   └── api.ts           # API response types
└── globals.css          # Global styles
```

## API Integration

The application integrates with the Banking Export Templates API:

### Endpoints Used

- `GET /export-templates` - List all export templates
- `GET /export-templates/{id}` - Get template details
- `GET /export-templates/{id}/size` - Calculate data size
- `POST /export-templates/{id}/export` - Initiate export
- `GET /export-operations/{id}/status` - Check export status
- `DELETE /cache/export-templates/{id}/invalidate` - Invalidate cache

### Authentication

The API client automatically includes JWT tokens from localStorage:

```typescript
// Token is automatically included in requests
const token = localStorage.getItem('auth_token');
```

### Error Handling

- Automatic retry for transient errors (5xx, timeouts)
- User-friendly error messages
- Network error detection
- Request timeout handling (30 seconds)

## Key Features

### Data Size Display

- Real-time calculation of export data size
- Cache status indicators
- Manual refresh capability
- Filter-aware size calculation

### Export Progress Tracking

- Real-time progress updates
- Auto-refreshing status for active operations
- Download links for completed exports
- Error message display for failed exports

### Responsive Design

- Mobile-first approach
- Breakpoints: `sm` (640px), `md` (768px), `lg` (1024px)
- Touch-friendly interface
- Optimized for various screen sizes

### Accessibility

- WCAG 2.1 AA compliance
- Keyboard navigation support
- Screen reader compatibility
- High contrast support
- Focus management

## Performance Optimizations

### Caching Strategy

- React Query for server state management
- 5-minute stale time for template data
- 2-minute stale time for size data
- Background refetching for fresh data

### Code Splitting

- Automatic code splitting with Next.js
- Dynamic imports for heavy components
- Optimized bundle sizes

### Image Optimization

- Next.js Image component for optimized loading
- WebP format support
- Responsive image sizing

## Security Considerations

### Content Security Policy

```javascript
// next.config.js
headers: [
  {
    key: 'Content-Security-Policy',
    value: "default-src 'self'; script-src 'self' 'unsafe-eval';"
  }
]
```

### XSS Prevention

- Automatic HTML escaping in React
- Sanitized user inputs
- Safe innerHTML usage

### Authentication

- JWT token management
- Automatic token refresh
- Secure token storage

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `NEXT_PUBLIC_API_BASE_URL` | API base URL | `https://api.bank.com/v1` |
| `NEXT_PUBLIC_AUTH_ENABLED` | Enable authentication | `true` |
| `NEXT_PUBLIC_APP_NAME` | Application name | `Banking Export Templates` |
| `NEXT_PUBLIC_MOCK_API` | Use mock API responses | `false` |
| `NEXT_PUBLIC_DEBUG_MODE` | Enable debug logging | `false` |

## Deployment

### Docker Deployment

1. **Build Docker image**:
   ```bash
   docker build -t banking-export-ui .
   ```

2. **Run container**:
   ```bash
   docker run -p 3000:3000 -e NEXT_PUBLIC_API_BASE_URL=https://api.bank.com/v1 banking-export-ui
   ```

### Vercel Deployment

1. **Connect repository to Vercel**
2. **Configure environment variables**
3. **Deploy automatically on push**

### Static Export

```bash
npm run build
npm run export
```

## Troubleshooting

### Common Issues

1. **API Connection Errors**:
   - Check `NEXT_PUBLIC_API_BASE_URL` configuration
   - Verify API server is running
   - Check CORS settings

2. **Authentication Issues**:
   - Verify JWT token is valid
   - Check token expiration
   - Ensure proper token format

3. **Build Errors**:
   - Run `npm run type-check` for TypeScript errors
   - Check for missing dependencies
   - Verify environment variables

### Debug Mode

Enable debug mode for detailed logging:

```env
NEXT_PUBLIC_DEBUG_MODE=true
```

### Performance Issues

- Check React Query DevTools in development
- Monitor network requests in browser DevTools
- Use React Profiler for component performance

## Contributing

1. **Code Style**: Follow ESLint and Prettier configurations
2. **Testing**: Write tests for new features
3. **Documentation**: Update README for new features
4. **Type Safety**: Maintain TypeScript coverage

## Support

For technical support or questions:

- **Email**: platform-team@bank.com
- **Documentation**: Internal wiki
- **Issue Tracking**: JIRA project

## License

Proprietary - Banking Platform Team

---

**Version**: 1.0.0  
**Last Updated**: 2024-01-13  
**Maintained by**: Banking Platform Team
# Banking Message System UI

A modern, accessible, and responsive frontend application for displaying and managing standardized banking system messages. Built with Next.js, TypeScript, and Tailwind CSS.

## 🚀 Features

- **Standardized Message Display**: Consistent UI components for authentication, authorization, validation, and operation confirmation messages
- **Toast Notification System**: Real-time notifications with queue management and auto-dismiss
- **Responsive Design**: Mobile-first approach with support for all device sizes
- **Dark Mode Support**: System preference detection with manual toggle
- **Accessibility**: WCAG 2.1 AA compliant with screen reader support
- **Type Safety**: Full TypeScript implementation with strict type checking
- **API Integration**: Typed API client with error handling, retries, and caching
- **Testing**: Comprehensive unit and integration tests with MSW mocking
- **Storybook**: Interactive component documentation and testing
- **Performance**: Optimized bundle size with code splitting and lazy loading

## 🛠️ Tech Stack

- **Framework**: Next.js 14 with App Router
- **Language**: TypeScript
- **Styling**: Tailwind CSS with custom design system
- **State Management**: React Query for server state, React Context for client state
- **API Mocking**: MSW (Mock Service Worker)
- **Testing**: Jest, React Testing Library, Playwright
- **Documentation**: Storybook
- **Linting**: ESLint, Prettier
- **Build**: Next.js with SWC
- **Deployment**: Docker with multi-stage builds

## 📋 Prerequisites

- Node.js 18.x or higher
- npm 9.x or higher
- Git

## 🚀 Quick Start

### Development Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd banking-message-ui/ui
   ```

2. **Install dependencies**
   ```bash
   npm install
   ```

3. **Set up environment variables**
   ```bash
   cp .env.example .env.local
   # Edit .env.local with your configuration
   ```

4. **Start the development server**
   ```bash
   npm run dev
   ```

5. **Open your browser**
   Navigate to [http://localhost:3000](http://localhost:3000)

### Available Scripts

| Command | Description |
|---------|-------------|
| `npm run dev` | Start development server |
| `npm run build` | Build for production |
| `npm run start` | Start production server |
| `npm run lint` | Run ESLint |
| `npm run lint:fix` | Fix ESLint issues |
| `npm run type-check` | Run TypeScript type checking |
| `npm run test` | Run unit tests |
| `npm run test:watch` | Run tests in watch mode |
| `npm run test:coverage` | Run tests with coverage |
| `npm run storybook` | Start Storybook |
| `npm run build-storybook` | Build Storybook |
| `npm run preview` | Build and preview production |

## 🏗️ Project Structure

```
ui/
├── src/
│   ├── app/                 # Next.js App Router
│   │   ├── globals.css      # Global styles
│   │   ├── layout.tsx       # Root layout
│   │   ├── page.tsx         # Home page
│   │   └── providers.tsx    # App providers
│   ├── components/          # React components
│   │   ├── ui/              # Reusable UI components
│   │   │   ├── Button.tsx
│   │   │   ├── Input.tsx
│   │   │   ├── Modal.tsx
│   │   │   └── Toast.tsx
│   │   └── messages/        # Message-specific components
│   │       ├── MessageDisplay.tsx
│   │       └── MessageList.tsx
│   ├── hooks/               # Custom React hooks
│   │   └── useMessages.ts
│   ├── lib/                 # Utility libraries
│   │   └── queryClient.ts
│   ├── mocks/               # MSW mock handlers
│   │   ├── browser.ts
│   │   ├── handlers.ts
│   │   └── server.ts
│   ├── services/            # API services
│   │   └── api.ts
│   ├── types/               # TypeScript type definitions
│   │   └── api.ts
│   └── utils/               # Utility functions
├── __tests__/               # Test files
├── stories/                 # Storybook stories
├── public/                  # Static assets
├── .storybook/              # Storybook configuration
└── ...
```

## 🧪 Testing

### Unit Tests

```bash
# Run all tests
npm run test

# Run tests in watch mode
npm run test:watch

# Run tests with coverage
npm run test:coverage
```

### E2E Tests

```bash
# Install Playwright browsers
npx playwright install

# Run E2E tests
npx playwright test

# Run E2E tests with UI
npx playwright test --ui
```

### Storybook Testing

```bash
# Start Storybook
npm run storybook

# Build Storybook
npm run build-storybook
```

## 📚 Component Documentation

Components are documented using Storybook. Start the Storybook server to explore components interactively:

```bash
npm run storybook
```

Visit [http://localhost:6006](http://localhost:6006) to view the component library.

## 🔧 API Integration

The application integrates with the Banking Message API using a typed client:

```typescript
import { MessageApiService } from '@/services/api';

// Get messages with filters
const messages = await MessageApiService.getMessages({
  type: 'AUTHENTICATION',
  severity: 'ERROR',
  page: 0,
  size: 20
});

// Create a new message
const newMessage = await MessageApiService.createMessage({
  type: 'USER_NOTIFICATION',
  severity: 'INFO',
  operation: 'PROFILE_UPDATE',
  title: 'Profile Updated',
  content: 'Your profile has been successfully updated.'
});
```

## 🎨 Design System

The application uses a custom design system built with Tailwind CSS:

- **Colors**: Semantic color palette for banking UI
- **Typography**: Inter font family with consistent sizing
- **Spacing**: 8px grid system
- **Components**: Reusable UI components with consistent styling
- **Dark Mode**: Automatic system preference detection

## ♿ Accessibility

The application follows WCAG 2.1 AA guidelines:

- **Keyboard Navigation**: Full keyboard support
- **Screen Readers**: ARIA labels and semantic HTML
- **Color Contrast**: Minimum 4.5:1 contrast ratio
- **Focus Management**: Visible focus indicators
- **Responsive Text**: Scalable up to 200%

## 🚀 Deployment

### Docker

```bash
# Build the Docker image
docker build -t banking-message-ui .

# Run the container
docker run -p 3000:3000 banking-message-ui
```

### Docker Compose

```bash
# Start all services
docker-compose up

# Start in development mode
docker-compose --profile development up

# Start in production mode
docker-compose --profile production up
```

### Environment Variables

Copy `.env.example` to `.env.local` and configure:

```bash
# Required
NEXT_PUBLIC_API_BASE_URL=https://api.bank.com/v1

# Optional
NEXT_PUBLIC_API_TIMEOUT=10000
NEXT_PUBLIC_APP_VERSION=1.0.0
NEXT_PUBLIC_ENABLE_MSW=true
```

## 🔍 Monitoring

### Performance

- **Lighthouse**: Automated performance auditing
- **Web Vitals**: Core Web Vitals monitoring
- **Bundle Analysis**: Bundle size optimization

### Error Tracking

- **Sentry**: Error tracking and performance monitoring
- **Console Logging**: Structured logging for debugging

### Analytics

- **Google Analytics**: User behavior tracking
- **Hotjar**: User experience insights

## 🤝 Contributing

1. **Fork the repository**
2. **Create a feature branch**: `git checkout -b feature/amazing-feature`
3. **Make your changes**
4. **Run tests**: `npm run test`
5. **Run linting**: `npm run lint`
6. **Commit changes**: `git commit -m 'Add amazing feature'`
7. **Push to branch**: `git push origin feature/amazing-feature`
8. **Open a Pull Request**

### Code Style

- Use TypeScript for all new code
- Follow the existing code style (Prettier + ESLint)
- Write tests for new features
- Update documentation as needed
- Use semantic commit messages

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🆘 Support

For support and questions:

- **Documentation**: Check this README and Storybook
- **Issues**: Create a GitHub issue
- **Email**: api-support@bank.com

## 🔄 Changelog

See [CHANGELOG.md](CHANGELOG.md) for a list of changes.

## 🙏 Acknowledgments

- Next.js team for the amazing framework
- Tailwind CSS for the utility-first CSS framework
- React Query team for excellent data fetching
- MSW team for API mocking capabilities
- All contributors and maintainers

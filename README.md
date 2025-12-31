# Sanatan Blog Platform

A modern, responsive blog platform for Sanatan Dharma articles with real-time chat, comments, likes, and view tracking.

## Tech Stack

### Backend
- **Java 17** + **Spring Boot 3.2**
- **MongoDB** for data persistence
- **Redis** (optional) for caching and pub/sub
- **JWT** for authentication
- **WebSocket (STOMP)** for real-time features

### Frontend
- **Next.js 14** (React)
- **TypeScript**
- **Tailwind CSS** for styling
- **TanStack Query** for data fetching
- **Zustand** for state management
- **SockJS + STOMP** for WebSocket client

## Features

- ✅ User authentication (register/login with JWT)
- ✅ Article browsing and reading
- ✅ Comments with nested replies
- ✅ Like/unlike articles and comments
- ✅ View tracking (unique views per 24h)
- ✅ Real-time chat per article
- ✅ Real-time notifications
- ✅ Admin moderation (hide comments, ban users)
- ✅ Responsive, mobile-first UI

## Prerequisites

- Java 17+
- Maven 3.6+
- MongoDB 4.4+
- Node.js 18+
- Redis (optional, for scaling)

## Setup Instructions

### Backend Setup

1. Navigate to backend directory:
```bash
cd backend
```

2. Ensure MongoDB is running:
```bash
# macOS
brew services start mongodb-community

# Or using Docker
docker run -d -p 27017:27017 --name mongodb mongo:latest
```

3. (Optional) Start Redis:
```bash
# macOS
brew services start redis

# Or using Docker
docker run -d -p 6379:6379 --name redis redis:latest
```

4. Configure JWT secret in `src/main/resources/application.yml`:
```yaml
jwt:
  secret: your-256-bit-secret-key-change-this-in-production-minimum-32-characters
```

5. Build and run:
```bash
mvn clean install
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

### Frontend Setup

1. Navigate to frontend directory:
```bash
cd frontend
```

2. Install dependencies:
```bash
npm install
```

3. Run development server:
```bash
npm run dev
```

The frontend will start on `http://localhost:3000`

## Test Accounts

The backend automatically seeds these test accounts on first run:

| Username | Email | Password | Role |
|----------|-------|----------|------|
| admin | admin@example.com | AdminPass123! | ADMIN |
| sheetanshu | sheetanshu@gauritechtrade.com | Password123! | USER |
| siddharth | siddharth@gauritechtrade.com | Password123! | USER |
| ayushmaan | ayushmaan@gauritechtrade.com | Password123! | USER |

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login user

### Articles
- `GET /api/articles` - List articles (paginated)
- `GET /api/articles/{slug}` - Get article by slug
- `POST /api/articles/{id}/view` - Record view
- `POST /api/articles/{id}/like` - Toggle like (auth required)

### Comments
- `GET /api/articles/{id}/comments` - Get comments
- `POST /api/articles/{id}/comments` - Create comment (auth required)
- `PUT /api/comments/{id}` - Update comment (owner)
- `DELETE /api/comments/{id}` - Delete comment (owner/admin)

### WebSocket
- Connect to `/ws` endpoint
- Subscribe to `/topic/article/{roomId}/chat` for chat messages
- Subscribe to `/user/queue/notifications` for personal notifications

## Project Structure

```
sanatan-blog/
├── backend/
│   ├── src/main/java/com/sanatan/blog/
│   │   ├── config/          # Configuration (Security, WebSocket, etc.)
│   │   ├── controller/       # REST controllers
│   │   ├── dto/             # Data Transfer Objects
│   │   ├── model/           # MongoDB models
│   │   ├── repository/      # Spring Data repositories
│   │   ├── security/        # Security filters
│   │   ├── service/         # Business logic
│   │   └── util/            # Utilities (JWT, etc.)
│   └── pom.xml
├── frontend/
│   ├── components/          # React components
│   ├── lib/                 # API clients and utilities
│   ├── pages/               # Next.js pages
│   └── styles/              # CSS/Tailwind styles
└── README.md
```

## Development

### Running Tests

Backend:
```bash
cd backend
mvn test
```

Frontend:
```bash
cd frontend
npm test
```

### Building for Production

Backend:
```bash
cd backend
mvn clean package
java -jar target/blog-backend-1.0.0.jar
```

Frontend:
```bash
cd frontend
npm run build
npm start
```

## Deployment

### Backend (EC2)

1. Build JAR:
```bash
mvn clean package
```

2. Copy to EC2:
```bash
scp target/blog-backend-1.0.0.jar user@ec2-instance:/opt/sanatan-blog/
```

3. Run on EC2:
```bash
java -jar -Dspring.profiles.active=prod blog-backend-1.0.0.jar
```

### Frontend (Vercel/Netlify)

1. Connect repository to Vercel/Netlify
2. Set environment variables:
   - `NEXT_PUBLIC_API_URL`
   - `NEXT_PUBLIC_WS_URL`
3. Deploy

## License

MIT


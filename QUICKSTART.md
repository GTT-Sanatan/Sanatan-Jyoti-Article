# Quick Start Guide

## Prerequisites Check

```bash
# Check Java version (need 17+)
java -version

# Check Maven
mvn -version

# Check Node.js (need 18+)
node -v

# Check MongoDB
mongod --version
```

## Step 1: Start MongoDB

```bash
# macOS with Homebrew
brew services start mongodb-community

# Or using Docker
docker run -d -p 27017:27017 --name mongodb mongo:latest
```

## Step 2: Start Backend

```bash
cd backend

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

Backend will be available at: `http://localhost:8080`

**Note:** On first run, the application will automatically seed test users and articles.

## Step 3: Start Frontend

Open a new terminal:

```bash
cd frontend

# Install dependencies (first time only)
npm install

# Start development server
npm run dev
```

Frontend will be available at: `http://localhost:3000`

## Step 4: Test the Application

1. Open `http://localhost:3000` in your browser
2. You should see the article list
3. Click on an article to read it
4. Register a new account or login with:
   - Email: `admin@example.com`
   - Password: `AdminPass123!`
5. Try commenting, liking, and using the chat feature

## Troubleshooting

### Backend won't start
- Check MongoDB is running: `mongod --version`
- Check port 8080 is not in use
- Check Java version is 17+

### Frontend won't start
- Run `npm install` again
- Check Node.js version is 18+
- Clear `.next` folder: `rm -rf .next`

### Can't connect to backend
- Verify backend is running on port 8080
- Check CORS settings in `SecurityConfig.java`
- Check `NEXT_PUBLIC_API_URL` in frontend

### WebSocket not working
- Verify backend WebSocket endpoint: `http://localhost:8080/ws`
- Check browser console for WebSocket errors
- Ensure JWT token is being sent in WebSocket connection

## Next Steps

- Customize JWT secret in `backend/src/main/resources/application.yml`
- Add more articles via admin panel
- Configure Redis for production scaling
- Deploy to EC2 (backend) and Vercel/Netlify (frontend)


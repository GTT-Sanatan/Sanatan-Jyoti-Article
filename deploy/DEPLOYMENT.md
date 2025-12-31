# EC2 Deployment Guide

This guide will help you deploy the Sanatan Blog application to an EC2 instance.

## Prerequisites

- EC2 instance running Ubuntu
- SSH access to EC2 instance
- SSH key file (`GTT-Snatan-key.pem`)
- EC2 Security Group configured to allow:
  - Port 22 (SSH)
  - Port 8080 (Backend API)
  - Port 3000 (Frontend)
  - Port 27017 (MongoDB - optional, only if accessing from outside)

## EC2 Instance Details

- **Host**: `172.31.26.197`
- **User**: `ubuntu`
- **SSH Key**: `GTT-Snatan-key.pem`

## Step 1: Initial EC2 Setup (One-time)

First, SSH into your EC2 instance and run the setup script:

```bash
# From your local machine
cd /Users/gk/Documents/work/sanatan-blog
chmod +x deploy/ec2-setup.sh

# Copy setup script to EC2
scp -i ../GTT-Snatan-key.pem deploy/ec2-setup.sh ubuntu@172.31.26.197:/tmp/

# SSH into EC2 and run setup
ssh -i ../GTT-Snatan-key.pem ubuntu@172.31.26.197
bash /tmp/ec2-setup.sh
```

This will install:
- Java 17
- Maven
- Node.js 18.x
- MongoDB 7.0
- PM2 (process manager)

## Step 2: Configure Security Groups

In AWS Console, ensure your EC2 Security Group allows:

| Type | Protocol | Port Range | Source |
|------|----------|------------|--------|
| SSH | TCP | 22 | Your IP |
| Custom TCP | TCP | 8080 | 0.0.0.0/0 (or specific IPs) |
| Custom TCP | TCP | 3000 | 0.0.0.0/0 (or specific IPs) |

## Step 3: Update CORS Configuration

Before deploying, update the CORS configuration in `backend/src/main/java/com/sanatan/blog/config/SecurityConfig.java` to include your EC2 IP:

```java
configuration.setAllowedOrigins(List.of(
    "http://localhost:3000", 
    "http://localhost:3001",
    "http://172.31.26.197:3000",
    "http://172.31.26.197"
));
```

## Step 4: Deploy Application

From your local machine, run the deployment script:

```bash
cd /Users/gk/Documents/work/sanatan-blog
chmod +x deploy/deploy-to-ec2.sh
./deploy/deploy-to-ec2.sh
```

This script will:
1. Build the backend JAR file
2. Build the frontend Next.js application
3. Transfer all files to EC2
4. Set up systemd services
5. Start both backend and frontend services

## Step 5: Verify Deployment

After deployment, verify services are running:

```bash
# SSH into EC2
ssh -i ../GTT-Snatan-key.pem ubuntu@172.31.26.197

# Check backend status
sudo systemctl status sanatan-blog-backend

# Check frontend status
sudo systemctl status sanatan-blog-frontend

# Check MongoDB status
sudo systemctl status mongod
```

## Accessing the Application

- **Frontend**: http://172.31.26.197:3000
- **Backend API**: http://172.31.26.197:8080

## Managing Services

### View Logs

```bash
# Backend logs
sudo journalctl -u sanatan-blog-backend -f

# Frontend logs
sudo journalctl -u sanatan-blog-frontend -f

# Or check log files
tail -f /opt/sanatan-blog/logs/backend.log
tail -f /opt/sanatan-blog/logs/frontend.log
```

### Restart Services

```bash
# Restart backend
sudo systemctl restart sanatan-blog-backend

# Restart frontend
sudo systemctl restart sanatan-blog-frontend

# Restart both
sudo systemctl restart sanatan-blog-backend sanatan-blog-frontend
```

### Stop Services

```bash
sudo systemctl stop sanatan-blog-backend
sudo systemctl stop sanatan-blog-frontend
```

### Start Services

```bash
sudo systemctl start sanatan-blog-backend
sudo systemctl start sanatan-blog-frontend
```

## Updating the Application

To update the application after making changes:

1. Make your changes locally
2. Run the deployment script again:
   ```bash
   ./deploy/deploy-to-ec2.sh
   ```

The script will rebuild and redeploy everything automatically.

## Troubleshooting

### Backend not starting

1. Check logs: `sudo journalctl -u sanatan-blog-backend -n 50`
2. Verify MongoDB is running: `sudo systemctl status mongod`
3. Check if port 8080 is in use: `sudo lsof -i :8080`

### Frontend not starting

1. Check logs: `sudo journalctl -u sanatan-blog-frontend -n 50`
2. Verify Node.js is installed: `node -v`
3. Check if port 3000 is in use: `sudo lsof -i :3000`

### MongoDB connection issues

1. Check MongoDB status: `sudo systemctl status mongod`
2. Check MongoDB logs: `sudo tail -f /var/log/mongodb/mongod.log`
3. Verify MongoDB is listening: `sudo lsof -i :27017`

### CORS errors in browser

1. Update CORS configuration in `SecurityConfig.java` to include your domain
2. Rebuild and redeploy
3. Clear browser cache

## Environment Variables

You can set environment variables for the services by editing the systemd service files:

```bash
sudo systemctl edit sanatan-blog-backend
```

Add:
```ini
[Service]
Environment="JWT_SECRET=your-production-secret-key-here"
```

Then restart:
```bash
sudo systemctl daemon-reload
sudo systemctl restart sanatan-blog-backend
```

## Production Recommendations

1. **Set a strong JWT secret**: Update `JWT_SECRET` environment variable
2. **Use HTTPS**: Set up nginx reverse proxy with SSL certificate
3. **Configure firewall**: Use AWS Security Groups to restrict access
4. **Set up monitoring**: Use CloudWatch or similar for monitoring
5. **Backup MongoDB**: Set up regular backups of MongoDB data
6. **Use domain name**: Configure DNS to point to your EC2 instance

## Manual Deployment (Alternative)

If you prefer to deploy manually:

```bash
# 1. Build backend
cd backend
mvn clean package -DskipTests
scp target/blog-backend-1.0.0.jar ubuntu@172.31.26.197:/opt/sanatan-blog/backend/

# 2. Build frontend
cd frontend
npm install
npm run build
scp -r .next ubuntu@172.31.26.197:/opt/sanatan-blog/frontend/
scp package.json ubuntu@172.31.26.197:/opt/sanatan-blog/frontend/

# 3. On EC2, start services
ssh ubuntu@172.31.26.197
cd /opt/sanatan-blog/backend
java -jar -Dspring.profiles.active=prod blog-backend-1.0.0.jar &
cd /opt/sanatan-blog/frontend
npm start &
```





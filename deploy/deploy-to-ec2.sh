#!/bin/bash
# Deployment Script - Transfer code and deploy to EC2
# Usage: ./deploy-to-ec2.sh

set -e

# Configuration
EC2_USER="ubuntu"
EC2_HOST="172.31.26.197"
EC2_KEY="GTT-Snatan-key.pem"
EC2_APP_DIR="/opt/sanatan-blog"
LOCAL_PROJECT_DIR="$(cd "$(dirname "$0")/.." && pwd)"

echo "========================================="
echo "Sanatan Blog - EC2 Deployment"
echo "========================================="
echo "EC2 Host: $EC2_HOST"
echo "App Directory: $EC2_APP_DIR"
echo "========================================="

# Check if key file exists
KEY_PATH=""
if [ -f "$LOCAL_PROJECT_DIR/../$EC2_KEY" ]; then
    KEY_PATH="$(cd "$(dirname "$LOCAL_PROJECT_DIR")" && pwd)/$EC2_KEY"
elif [ -f "$HOME/$EC2_KEY" ]; then
    KEY_PATH="$HOME/$EC2_KEY"
elif [ -f "./$EC2_KEY" ]; then
    KEY_PATH="$(pwd)/$EC2_KEY"
else
    echo "Error: SSH key file not found: $EC2_KEY"
    echo "Please ensure the key file is accessible"
    exit 1
fi

echo "Using SSH key: $KEY_PATH"

# Build backend JAR
echo "Building backend JAR..."
cd "$LOCAL_PROJECT_DIR/backend"
mvn clean package -DskipTests
JAR_FILE=$(find target -name "*.jar" ! -name "*sources.jar" ! -name "*javadoc.jar" | head -1)
echo "Built JAR: $JAR_FILE"

# Build frontend with production API URL
echo "Building frontend with production API URL..."
cd "$LOCAL_PROJECT_DIR/frontend"
npm install
NEXT_PUBLIC_API_URL="https://article.apis.sanatanjyoti.com" NEXT_PUBLIC_WS_URL="https://article.apis.sanatanjyoti.com" npm run build
echo "Frontend built successfully with production API URL"

# Create deployment package (exclude node_modules, target, etc.)
echo "Creating deployment package..."
cd "$LOCAL_PROJECT_DIR"
tar --exclude='node_modules' \
    --exclude='target' \
    --exclude='.next' \
    --exclude='mongodb' \
    --exclude='.git' \
    --exclude='*.log' \
    -czf /tmp/sanatan-blog-deploy.tar.gz \
    backend/ frontend/ deploy/

# Transfer files to EC2
echo "Transferring files to EC2..."
scp -i "$KEY_PATH" /tmp/sanatan-blog-deploy.tar.gz $EC2_USER@$EC2_HOST:/tmp/

# Copy JAR file separately
scp -i "$KEY_PATH" "$LOCAL_PROJECT_DIR/backend/$JAR_FILE" $EC2_USER@$EC2_HOST:/tmp/blog-backend.jar

# Create frontend package on EC2
echo "Packaging frontend files..."
cd "$LOCAL_PROJECT_DIR/frontend"
tar --exclude='node_modules' \
    --exclude='.next/cache' \
    -czf /tmp/frontend-deploy.tar.gz \
    .next/ pages/ components/ lib/ styles/ \
    package.json package-lock.json next.config.js \
    tsconfig.json tailwind.config.js postcss.config.js \
    next-env.d.ts

scp -i "$KEY_PATH" /tmp/frontend-deploy.tar.gz $EC2_USER@$EC2_HOST:/tmp/

# Execute deployment on EC2
echo "Executing deployment on EC2..."
ssh -i "$KEY_PATH" $EC2_USER@$EC2_HOST << 'ENDSSH'
set -e

EC2_APP_DIR="/opt/sanatan-blog"
EC2_IP="172.31.26.197"

echo "Extracting deployment package..."
cd /tmp
tar -xzf sanatan-blog-deploy.tar.gz -C /tmp

echo "Setting up backend..."
sudo mkdir -p $EC2_APP_DIR/backend
sudo cp -r /tmp/backend/* $EC2_APP_DIR/backend/
sudo cp /tmp/blog-backend.jar $EC2_APP_DIR/backend/blog-backend.jar
sudo chown -R $USER:$USER $EC2_APP_DIR/backend

echo "Setting up frontend..."
sudo mkdir -p $EC2_APP_DIR/frontend
sudo chown -R $USER:$USER $EC2_APP_DIR/frontend
cd /tmp
tar -xzf frontend-deploy.tar.gz -C $EC2_APP_DIR/frontend/
chown -R $USER:$USER $EC2_APP_DIR/frontend

cd $EC2_APP_DIR/frontend
npm install --production

echo "Updating backend configuration for production..."
sudo sed -i "s|mongodb://localhost:27017/sanatan-blog|mongodb://localhost:27017/sanatan-blog|g" $EC2_APP_DIR/backend/src/main/resources/application.yml
sudo sed -i "s|server.port: 8080|server.port: 8080|g" $EC2_APP_DIR/backend/src/main/resources/application.yml

echo "Creating logs directory..."
sudo mkdir -p $EC2_APP_DIR/logs
sudo chown -R $USER:$USER $EC2_APP_DIR/logs

echo "Creating systemd service files..."
sudo tee /etc/systemd/system/sanatan-blog-backend.service > /dev/null << 'EOF'
[Unit]
Description=Sanatan Blog Backend Service
After=network.target mongod.service

[Service]
Type=simple
User=ubuntu
WorkingDirectory=/opt/sanatan-blog/backend
ExecStart=/usr/bin/java -jar -Dspring.profiles.active=prod /opt/sanatan-blog/backend/blog-backend.jar
Restart=always
RestartSec=10
StandardOutput=append:/opt/sanatan-blog/logs/backend.log
StandardError=append:/opt/sanatan-blog/logs/backend-error.log

[Install]
WantedBy=multi-user.target
EOF

sudo tee /etc/systemd/system/sanatan-blog-frontend.service > /dev/null << 'EOF'
[Unit]
Description=Sanatan Blog Frontend Service
After=network.target

[Service]
Type=simple
User=ubuntu
WorkingDirectory=/opt/sanatan-blog/frontend
Environment="NODE_ENV=production"
Environment="NEXT_PUBLIC_API_URL=http://172.31.26.197:8080"
Environment="NEXT_PUBLIC_WS_URL=http://172.31.26.197:8080"
ExecStart=/usr/bin/npm start
Restart=always
RestartSec=10
StandardOutput=append:/opt/sanatan-blog/logs/frontend.log
StandardError=append:/opt/sanatan-blog/logs/frontend-error.log

[Install]
WantedBy=multi-user.target
EOF

echo "Reloading systemd..."
sudo systemctl daemon-reload

echo "Starting services..."
sudo systemctl stop sanatan-blog-backend 2>/dev/null || true
sudo systemctl stop sanatan-blog-frontend 2>/dev/null || true

sudo systemctl enable sanatan-blog-backend
sudo systemctl enable sanatan-blog-frontend

sudo systemctl start sanatan-blog-backend
sleep 5
sudo systemctl start sanatan-blog-frontend

echo "Checking service status..."
sudo systemctl status sanatan-blog-backend --no-pager -l
sudo systemctl status sanatan-blog-frontend --no-pager -l

echo "========================================="
echo "Deployment completed!"
echo "========================================="
echo "Backend: http://$EC2_IP:8080"
echo "Frontend: http://$EC2_IP:3000"
echo "========================================="
echo "To check logs:"
echo "  sudo journalctl -u sanatan-blog-backend -f"
echo "  sudo journalctl -u sanatan-blog-frontend -f"
echo "========================================="

ENDSSH

echo "========================================="
echo "Deployment script completed!"
echo "========================================="


#!/bin/bash
# EC2 Setup Script - Install all required dependencies
# Run this script on EC2 instance first: bash ec2-setup.sh

set -e

echo "========================================="
echo "Sanatan Blog - EC2 Setup Script"
echo "========================================="

# Update system
echo "Updating system packages..."
sudo apt-get update
sudo apt-get upgrade -y

# Install Java 17
echo "Installing Java 17..."
sudo apt-get install -y openjdk-17-jdk
java -version

# Install Maven
echo "Installing Maven..."
sudo apt-get install -y maven
mvn -version

# Install Node.js 18.x
echo "Installing Node.js 18.x..."
curl -fsSL https://deb.nodesource.com/setup_18.x | sudo -E bash -
sudo apt-get install -y nodejs
node -v
npm -v

# Install MongoDB
echo "Installing MongoDB..."
wget -qO - https://www.mongodb.org/static/pgp/server-7.0.asc | sudo apt-key add -
echo "deb [ arch=amd64,arm64 ] https://repo.mongodb.org/apt/ubuntu jammy/mongodb-org/7.0 multiverse" | sudo tee /etc/apt/sources.list.d/mongodb-org-7.0.list
sudo apt-get update
sudo apt-get install -y mongodb-org

# Start MongoDB
echo "Starting MongoDB..."
sudo systemctl start mongod
sudo systemctl enable mongod
sudo systemctl status mongod --no-pager

# Install PM2 for process management (optional but recommended)
echo "Installing PM2..."
sudo npm install -g pm2

# Create application directory
echo "Creating application directory..."
sudo mkdir -p /opt/sanatan-blog
sudo chown -R $USER:$USER /opt/sanatan-blog

# Create data directories
mkdir -p /opt/sanatan-blog/mongodb-data
mkdir -p /opt/sanatan-blog/logs

echo "========================================="
echo "Setup completed successfully!"
echo "========================================="
echo "Next steps:"
echo "1. Transfer your code to EC2"
echo "2. Run the deployment script"
echo "========================================="





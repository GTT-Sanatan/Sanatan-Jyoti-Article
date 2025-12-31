#!/bin/bash
# Quick deployment script - combines setup and deployment
# Usage: ./quick-deploy.sh

set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"

echo "========================================="
echo "Sanatan Blog - Quick EC2 Deployment"
echo "========================================="

# Check if setup is needed
read -p "Is this the first time deploying? (y/n): " first_time

# Find SSH key
KEY_PATH=""
if [ -f "$PROJECT_DIR/../GTT-Snatan-key.pem" ]; then
    KEY_PATH="$PROJECT_DIR/../GTT-Snatan-key.pem"
elif [ -f "$HOME/GTT-Snatan-key.pem" ]; then
    KEY_PATH="$HOME/GTT-Snatan-key.pem"
else
    echo "Error: SSH key file not found: GTT-Snatan-key.pem"
    exit 1
fi

if [ "$first_time" = "y" ] || [ "$first_time" = "Y" ]; then
    echo "Step 1: Running EC2 setup..."
    scp -i "$KEY_PATH" "$SCRIPT_DIR/ec2-setup.sh" ubuntu@172.31.26.197:/tmp/
    ssh -i "$KEY_PATH" ubuntu@172.31.26.197 "bash /tmp/ec2-setup.sh"
    echo "Setup completed!"
fi

echo "Step 2: Deploying application..."
cd "$PROJECT_DIR"
"$SCRIPT_DIR/deploy-to-ec2.sh"

echo "========================================="
echo "Deployment completed!"
echo "========================================="
echo "Access your application:"
echo "  Frontend: http://172.31.26.197:3000"
echo "  Backend:  http://172.31.26.197:8080"
echo "========================================="


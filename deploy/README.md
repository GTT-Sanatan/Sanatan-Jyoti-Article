# EC2 Deployment Scripts

This directory contains scripts to deploy the Sanatan Blog application to an EC2 instance.

## Files

- `ec2-setup.sh` - Initial EC2 setup (install dependencies)
- `deploy-to-ec2.sh` - Deploy application to EC2
- `quick-deploy.sh` - Combined setup and deployment
- `DEPLOYMENT.md` - Detailed deployment guide

## Quick Start

### First Time Deployment

```bash
cd /Users/gk/Documents/work/sanatan-blog
./deploy/quick-deploy.sh
```

This will:
1. Run EC2 setup (install Java, Maven, Node.js, MongoDB)
2. Build and deploy the application
3. Start services on EC2

### Subsequent Deployments

```bash
cd /Users/gk/Documents/work/sanatan-blog
./deploy/deploy-to-ec2.sh
```

## Manual Steps

### Step 1: Setup EC2 (One-time)

```bash
# Copy setup script to EC2
scp -i ../GTT-Snatan-key.pem deploy/ec2-setup.sh ubuntu@172.31.26.197:/tmp/

# SSH and run setup
ssh -i ../GTT-Snatan-key.pem ubuntu@172.31.26.197
bash /tmp/ec2-setup.sh
```

### Step 2: Deploy Application

```bash
cd /Users/gk/Documents/work/sanatan-blog
./deploy/deploy-to-ec2.sh
```

## Configuration

### EC2 Details

- **Host**: `172.31.26.197`
- **User**: `ubuntu`
- **SSH Key**: `GTT-Snatan-key.pem` (should be in parent directory)

### Application URLs

- **Frontend**: http://172.31.26.197:3000
- **Backend API**: http://172.31.26.197:8080

## Troubleshooting

See `DEPLOYMENT.md` for detailed troubleshooting guide.

## Security Notes

1. Ensure EC2 Security Group allows:
   - Port 22 (SSH)
   - Port 8080 (Backend)
   - Port 3000 (Frontend)

2. Update CORS in `SecurityConfig.java` if using a different domain

3. Set strong JWT secret in production:
   ```bash
   sudo systemctl edit sanatan-blog-backend
   # Add: Environment="JWT_SECRET=your-secret-here"
   ```





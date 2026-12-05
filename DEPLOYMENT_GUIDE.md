# Car Rental Application - Deployment Guide

## Architecture Overview

```
Internet -> AWS Application Load Balancer -> ECS Fargate Tasks -> MySQL RDS
```

## Prerequisites

1. AWS Account (Free Tier eligible)
2. AWS CLI configured
3. Docker installed locally
4. Maven installed

## Deployment Options

### Option 1: AWS ECS Fargate (Recommended - Free Tier Eligible)

ECS Fargate provides serverless containers that scale automatically.

### Option 2: AWS Elastic Beanstalk (Simpler Setup)

Elastic Beanstalk provides Platform-as-a-Service with less configuration.

## Option 1: ECS Fargate Deployment

### Step 1: Create ECR Repository

```bash
# Create ECR repository
aws ecr create-repository --repository-name car-rental-app

# Authenticate Docker to ECR
aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin YOUR_ACCOUNT_ID.dkr.ecr.us-east-1.amazonaws.com

# Build and tag image
docker build -t car-rental-app .
docker tag car-rental-app:latest YOUR_ACCOUNT_ID.dkr.ecr.us-east-1.amazonaws.com/car-rental-app:latest

# Push to ECR
docker push YOUR_ACCOUNT_ID.dkr.ecr.us-east-1.amazonaws.com/car-rental-app:latest
```

### Step 2: Create Task Definition

```json
{
  "family": "car-rental-app",
  "networkMode": "awsvpc",
  "requiresCompatibilities": ["FARGATE"],
  "cpu": "512",
  "memory": "1024",
  "executionRoleArn": "arn:aws:iam::YOUR_ACCOUNT_ID:role/ecsTaskExecutionRole",
  "containerDefinitions": [
    {
      "name": "car-rental-app",
      "image": "YOUR_ACCOUNT_ID.dkr.ecr.us-east-1.amazonaws.com/car-rental-app:latest",
      "portMappings": [
        {
          "containerPort": 8080,
          "protocol": "tcp"
        }
      ],
      "environment": [
        {
          "name": "SPRING_DATASOURCE_URL",
          "value": "jdbc:mysql://YOUR_DB_ENDPOINT:3306/car_rental_db?useSSL=false&serverTimezone=Asia/Kolkata"
        },
        {
          "name": "SPRING_DATASOURCE_USERNAME",
          "value": "admin"
        },
        {
          "name": "SPRING_DATASOURCE_PASSWORD",
          "value": "your-db-password"
        }
      ],
      "essential": true,
      "logConfiguration": {
        "logDriver": "awslogs",
        "options": {
          "awslogs-group": "/ecs/car-rental-app",
          "awslogs-region": "us-east-1",
          "awslogs-stream-prefix": "ecs"
        }
      }
    }
  ]
}
```

### Step 3: Deploy via AWS CLI

```bash
# Create cluster
aws ecs create-cluster --cluster-name car-rental-cluster

# Register task definition
aws ecs register-task-definition --cli-input-json file://task-definition.json

# Create service
aws ecs create-service \
    --cluster car-rental-cluster \
    --service-name car-rental-service \
    --task-definition car-rental-app \
    --desired-count 1 \
    --launch-type FARGATE \
    --network-configuration "awsvpcConfiguration={subnets=[subnet-YOUR_SUBNET],securityGroups=[sg-YOUR_SG],assignPublicIp=ENABLED}" \
    --load-balancer "targetGroupArn=arn:aws:elasticloadbalancing:YOUR_REGION:YOUR_ACCOUNT:targetgroup/car-rental-tg,containerName=car-rental-app,containerPort=8080"
```

### Step 4: Create Load Balancer and Target Group

```bash
# Create target group
aws elbv2 create-target-group \
    --name car-rental-tg \
    --protocol HTTP \
    --port 8080 \
    --vpc-id vpc-YOUR_VPC \
    --target-type ip

# Create load balancer
aws elbv2 create-load-balancer \
    --name car-rental-alb \
    --subnets subnet-YOUR_SUBNET1 subnet-YOUR_SUBNET2 \
    --security-groups sg-YOUR_SG
```

## Option 2: AWS Elastic Beanstalk Deployment

### Step 1: Install EB CLI

```bash
pip install awsebcli
```

### Step 2: Initialize EB Application

```bash
cd /path/to/car-rental-app
eb init -p docker car-rental-app

# Create environment
eb create car-rental-env

# Deploy
eb deploy
```

### Step 3: Configure Environment

```bash
# Set environment variables
eb setenv SPRING_DATASOURCE_URL="jdbc:mysql://YOUR_DB_ENDPOINT:3306/car_rental_db"
eb setenv SPRING_DATASOURCE_USERNAME="admin"
eb setenv SPRING_DATASOURCE_PASSWORD="your-password"
```

## Database Setup (RDS)

### Create MySQL Database

1. Sign in to AWS RDS Console
2. Create database:
   - Engine: MySQL 8.0
   - Template: Free Tier
   - DB instance identifier: car-rental-db
   - Master username: admin
   - Master password: [set your password]
   - Publicly accessible: Yes
   - VPC Security Group: Allow inbound on port 3306

3. Create database:
   ```sql
   CREATE DATABASE car_rental_db;
   ```

## Environment Variables

| Variable | Description | Value |
|----------|-------------|-------|
| SPRING_DATASOURCE_URL | JDBC connection URL | jdbc:mysql://host:3306/car_rental_db |
| SPRING_DATASOURCE_USERNAME | DB username | admin |
| SPRING_DATASOURCE_PASSWORD | DB password | [secure password] |

## Free Tier Eligibility

- **ECS Fargate**: 50 GB-hours storage, 750 hours compute per month
- **RDS**: 750 hours db.t2.micro, 20 GB storage per month
- **ECR**: 500 MB storage
- **Load Balancer**: 750 hours/month

## Deployment Checklist

- [ ] Create ECR repository
- [ ] Push Docker image to ECR
- [ ] Create RDS MySQL database
- [ ] Create ECS cluster
- [ ] Register task definition
- [ ] Create Load Balancer
- [ ] Deploy ECS service
- [ ] Configure environment variables
- [ ] Test application

## Troubleshooting

### Common Issues

1. **Database Connection Failed**
   - Check security group allows inbound on port 3306
   - Verify RDS endpoint and credentials

2. **Container Health Check Failed**
   - Check application logs: `docker logs <container_id>`
   - Verify application starts correctly locally

3. **Out of Memory**
   - Increase task memory allocation
   - Check for memory leaks in application

### Logs Access

```bash
# ECS logs
aws logs get-log-events --log-group-name /ecs/car-rental-app --log-stream-name <stream-name>

# EB logs
eb logs
```

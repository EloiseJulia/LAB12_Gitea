#!/bin/bash

# Build the application JAR
echo "Building application..."
mvn clean package -DskipTests

# Build Docker image
echo "Building Docker image..."
docker build -t movie-api:latest .

echo "Build completed!"

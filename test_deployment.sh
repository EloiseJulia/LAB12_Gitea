#!/bin/bash

# Gitea Deployment Test Script
# Tests all components of the Gitea deployment

set -e  # Exit on any error

echo "=== Gitea Deployment Tests ==="

# Test 1: Check if containers are running
echo "1. Checking container status..."
if docker-compose ps | grep -q "Up"; then
    echo "✅ Containers are running"
else
    echo "❌ Containers are not running"
    exit 1
fi

# Test 2: Test web interface accessibility
echo "2. Testing web interface (port 3000)..."
if curl -s -f http://localhost:3000 > /dev/null; then
    echo "✅ Web interface is accessible"
else
    echo "❌ Web interface is not accessible"
fi

# Test 3: Test SSH port accessibility  
echo "3. Testing SSH port (2222)..."
if nc -z localhost 2222; then
    echo "✅ SSH port is accessible"
else
    echo "❌ SSH port is not accessible"
fi

# Test 4: Test service connectivity
echo "4. Testing service connectivity..."
if docker-compose exec gitea ping -c 1 db > /dev/null 2>&1; then
    echo "✅ Gitea can reach database"
else
    echo "❌ Gitea cannot reach database"
fi

# Test 5: Check volume usage
echo "5. Checking volume usage..."
docker system df -v | grep -E "(postgres-data|gitea-data)"

echo ""
echo "=== Basic Tests Complete ==="
echo "For full testing:"
echo "1. Access http://localhost:3000 in browser"
echo "2. Create a test repository" 
echo "3. Clone via: git clone ssh://git@localhost:2222/username/repo.git"
echo "4. Test commit and push operations"

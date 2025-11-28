#!/bin/bash

echo "🚀 Starting Gitea deployment..."

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker is not running, please start Docker service"
    exit 1
fi

# Create .env file if it doesn't exist
if [ ! -f .env ]; then
    echo "📝 Creating .env file..."
    cp .env.example .env
    echo "⚠️  Please edit .env file and set secure passwords!"
    echo "   Run: nano .env"
    exit 1
fi

# Validate .env file
if grep -q "changeme" .env; then
    echo "❌ Please modify the default passwords in .env file!"
    exit 1
fi

# Start services
echo "🐳 Starting Docker services..."
docker compose up -d

echo "⏳ Waiting for services to start..."
sleep 30

# Check service status
echo "🔍 Checking service status..."
docker compose ps

# Test Web UI
echo "🌐 Testing Web UI access..."
if curl -s -f http://localhost:3000 > /dev/null; then
    echo "✅ Web UI accessible: http://localhost:3000"
else
    echo "❌ Web UI not accessible"
    docker compose logs gitea
fi

# Test SSH port
echo "🔑 Testing SSH port..."
if nc -z localhost 2222; then
    echo "✅ SSH port accessible: localhost:2222"
else
    echo "❌ SSH port not accessible"
fi

echo ""
echo "🎉 Deployment completed!"
echo "📖 Visit http://localhost:3000 to complete initial setup"
echo "🔑 SSH address: ssh://git@localhost:2222/username/repo.git"
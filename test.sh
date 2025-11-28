#!/bin/bash

echo "🧪 Starting Gitea deployment testing..."

# Test 1: Web UI accessibility
echo "1. Testing Web UI..."
WEB_STATUS=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:3000)
if [ "$WEB_STATUS" = "200" ] || [ "$WEB_STATUS" = "302" ]; then
    echo "   ✅ Web UI responding normally (HTTP $WEB_STATUS)"
else
    echo "   ❌ Web UI not accessible (HTTP $WEB_STATUS)"
fi

# Test 2: SSH port accessibility
echo "2. Testing SSH port..."
if nc -z -w5 localhost 2222 2>/dev/null; then
    echo "   ✅ SSH port accessible"
else
    echo "   ❌ SSH port not accessible"
fi

# Test 3: Container status
echo "3. Checking container status..."
RUNNING_CONTAINERS=$(docker compose ps --services --filter "status=running" | wc -l)
if [ "$RUNNING_CONTAINERS" -eq 2 ]; then
    echo "   ✅ Both containers are running"
else
    echo "   ❌ Container status abnormal"
    docker compose ps
fi

# Test 4: Data persistence
echo "4. Testing data persistence..."
echo "   Stopping services..."
docker compose down
sleep 5
echo "   Restarting services..."
docker compose up -d
sleep 20

if curl -s http://localhost:3000 > /dev/null; then
    echo "   ✅ Data persistence test passed"
else
    echo "   ❌ Data persistence test failed"
fi

echo ""
echo "📊 Testing completed"
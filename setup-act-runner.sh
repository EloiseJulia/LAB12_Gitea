#!/bin/bash

echo "=== Act Runner Quick Setup Script ==="
echo ""

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker is not running. Please start Docker first"
    exit 1
fi

echo "Please follow these steps:"
echo ""
echo "1. Get Registration Token from Gitea:"
echo "   - Visit http://localhost:3000"
echo "   - Login and go to repository: MajorKane/lab12_-gitea"
echo "   - Click Settings → Actions → Runners"
echo "   - Copy the 'Registration Token'"
echo ""
read -p "2. Please enter Registration Token: " TOKEN

if [ -z "$TOKEN" ]; then
    echo "❌ Token cannot be empty"
    exit 1
fi

echo ""
echo "3. Starting Act Runner container..."

# Stop and remove existing container
docker stop act_runner 2>/dev/null
docker rm act_runner 2>/dev/null

# Create configuration directory
mkdir -p act-runner-data

# Run Act Runner
docker run -d \
  --name act_runner \
  --restart always \
  -v /var/run/docker.sock:/var/run/docker.sock \
  -v $(pwd)/act-runner-data:/data \
  -e GITEA_INSTANCE_URL=http://host.docker.internal:3000 \
  -e GITEA_RUNNER_REGISTRATION_TOKEN="$TOKEN" \
  --add-host=host.docker.internal:host-gateway \
  gitea/act_runner:latest

echo ""
echo "✅ Act Runner container started"
echo ""
echo "4. Check Runner status:"
echo "   - Wait a few seconds for Runner to register"
echo "   - Check in Gitea: Settings → Actions → Runners"
echo "   - Runner should show as 'Online' status"
echo ""
echo "5. View Runner logs:"
echo "   docker logs -f act_runner"
echo ""
echo "If Runner doesn't show as Online, check logs and ensure:"
echo "  - Gitea server is accessible (http://localhost:3000)"
echo "  - Token is correct"
echo "  - Docker socket is properly mounted"

#!/bin/bash
# test_student.sh - Automated testing for Exercise 2
# Usage: ./test_student.sh 2023123456

STUDENT_ID=$1

if [ -z "$STUDENT_ID" ]; then
    echo "Usage: ./test_student.sh <student_id>"
    echo "Example: ./test_student.sh 2023123456"
    exit 1
fi

echo "=========================================="
echo "Testing Student: $STUDENT_ID"
echo "=========================================="

# Clean up any previous test
cd /tmp
rm -rf gitea-test-$STUDENT_ID

# Clone and checkout student branch
echo "📥 Cloning repository..."
if ! git clone https://gitee.com/professor_baptiste/lab12_-gitea.git gitea-test-$STUDENT_ID 2>/dev/null; then
    echo "❌ Failed to clone repository"
    exit 1
fi

cd gitea-test-$STUDENT_ID

echo "📂 Checking out branch: $STUDENT_ID"
if ! git checkout $STUDENT_ID 2>/dev/null; then
    echo "❌ Branch $STUDENT_ID not found!"
    echo "   Student may not have pushed their branch"
    exit 1
fi

# Initialize score
SCORE=0
MAX_SCORE=13

echo ""
echo "=========================================="
echo "AUTOMATED TESTS"
echo "=========================================="

# Detect compose command: prefer 'docker compose' (v2), fallback to 'docker-compose' (v1)
COMPOSE_CMD=""
if docker compose version >/dev/null 2>&1; then
    COMPOSE_CMD="docker compose"
elif docker-compose version >/dev/null 2>&1; then
    COMPOSE_CMD="docker-compose"
else
    echo "Neither 'docker compose' nor 'docker-compose' available. Please install Docker Compose." >&2
    cd /tmp
    rm -rf gitea-test-$STUDENT_ID
    exit 1
fi
echo "Using compose command: $COMPOSE_CMD"

# Test 1: Required files present (2 points)
echo ""
echo "Test 1: Checking required files..."
FILES_PRESENT=true
for file in docker-compose.yml .env.example .gitignore README.md PLAN.md; do
    if [ -f "$file" ]; then
        echo "  ✅ $file found"
    else
        echo "  ❌ $file MISSING"
        FILES_PRESENT=false
    fi
done

if [ "$FILES_PRESENT" = true ]; then
    echo "✅ All files present: 2/2 points"
    SCORE=$((SCORE + 2))
else
    echo "❌ Missing files: 0/2 points"
    echo "   Cannot continue testing without required files"
    exit 1
fi

# Test 2: docker-compose.yml syntax validation (2 points)
echo ""
echo "Test 2: Validating docker-compose.yml syntax..."
if $COMPOSE_CMD config > /dev/null 2>&1; then
    echo "✅ Valid docker-compose.yml syntax: 2/2 points"
    SCORE=$((SCORE + 2))
else
    echo "❌ Invalid docker-compose.yml syntax: 0/2 points"
    echo "   Errors:"
    $COMPOSE_CMD config 2>&1 | head -5
    echo "   Cannot continue testing with invalid docker-compose.yml"
    cd /tmp
    rm -rf gitea-test-$STUDENT_ID
    exit 1
fi

# Test 3: .env file check
echo ""
echo "Test 3: Checking .env configuration..."
if [ -f .env ]; then
    echo "⚠️  WARNING: .env file found in repository!"
    echo "   This should be in .gitignore (security issue)"
fi

# Create .env from template
echo "  Creating .env from .env.example..."
cp .env.example .env

# Generate secure password
SECURE_PASS=$(openssl rand -base64 32 | tr -d '/+=' | cut -c1-32)

# Replace placeholder passwords
sed -i "s/changeme[_a-zA-Z0-9]*/gitea_test_${SECURE_PASS}/g" .env

echo "  ✅ .env file created with secure password"

# Test 4: Deploy containers (2 points)
echo ""
echo "Test 4: Deploying containers..."
echo "  Running: $COMPOSE_CMD up -d"

if $COMPOSE_CMD up -d > /dev/null 2>&1; then
    echo "  ✅ Containers started"
    CONTAINERS_STARTED=true
else
    echo "  ❌ Failed to start containers"
    echo "  Logs:"
    $COMPOSE_CMD logs 2>&1 | tail -20
    CONTAINERS_STARTED=false
fi

# Wait for services to initialize
echo "  ⏳ Waiting 45 seconds for services to initialize..."
sleep 45

# Test 5: Check containers are running (2 points)
echo ""
echo "Test 5: Checking container status..."

CONTAINER_IDS=$($COMPOSE_CMD ps -q 2>/dev/null || true)
if [ -z "$CONTAINER_IDS" ]; then
    RUNNING_CONTAINERS=0
else
    RUNNING_CONTAINERS=$(docker inspect -f '{{.State.Running}}' $CONTAINER_IDS 2>/dev/null | grep -c true || echo 0)
fi

if [ "$RUNNING_CONTAINERS" -ge 2 ]; then
    echo "  ✅ Both containers running: 2/2 points"
    SCORE=$((SCORE + 2))
    $COMPOSE_CMD ps
else
    echo "  ❌ Containers not running properly: 0/2 points"
    $COMPOSE_CMD ps
fi

# Test 6: Web UI accessibility (2 points)
echo ""
echo "Test 6: Testing web UI accessibility (port 3000)..."
if curl -f -s -o /dev/null -w "%{http_code}" http://localhost:3000 2>/dev/null | grep -q "^[23]"; then
    echo "  ✅ Web UI accessible: 2/2 points"
    SCORE=$((SCORE + 2))
else
    echo "  ❌ Web UI not accessible: 0/2 points"
    echo "  Checking if port is mapped..."
    $COMPOSE_CMD ps | grep "3000"
fi

# Test 7: SSH port accessibility (2 points)
echo ""
echo "Test 7: Testing SSH port (2222)..."
if nc -z -w5 localhost 2222 2>/dev/null; then
    echo "  ✅ SSH port accessible: 2/2 points"
    SCORE=$((SCORE + 2))
else
    echo "  ❌ SSH port not accessible: 0/2 points"
    echo "  Checking if port is mapped..."
    $COMPOSE_CMD ps | grep "2222"
fi

# Test 8: Data persistence (3 points)
echo ""
echo "Test 8: Testing data persistence..."
echo "  Stopping containers..."
${COMPOSE_CMD} down > /dev/null 2>&1
sleep 5

echo "  Restarting containers..."
if $COMPOSE_CMD up -d > /dev/null 2>&1; then
    sleep 30
    RUNNING_AFTER_RESTART=$($COMPOSE_CMD ps --format json 2>/dev/null | grep -c '"State":"running"' || echo "0")

    if [ "$RUNNING_AFTER_RESTART" -ge 2 ]; then
        echo "  ✅ Containers restarted successfully"

        # Check if web UI still accessible
        if curl -f -s -o /dev/null http://localhost:3000 2>/dev/null; then
            echo "  ✅ Data persistence verified: 3/3 points"
            SCORE=$((SCORE + 3))
        else
            echo "  ⚠️  Containers running but web UI not responding: 1/3 points"
            SCORE=$((SCORE + 1))
        fi
    else
        echo "  ❌ Failed to restart: 0/3 points"
    fi
else
    echo "  ❌ Failed to restart containers: 0/3 points"
fi
    CONTAINER_IDS=$($COMPOSE_CMD ps -q 2>/dev/null || true)
    if [ -z "$CONTAINER_IDS" ]; then
        RUNNING_AFTER_RESTART=0
    else
        RUNNING_AFTER_RESTART=$(docker inspect -f '{{.State.Running}}' $CONTAINER_IDS 2>/dev/null | grep -c true || echo 0)
    fi

# Clean up
echo ""
echo "🧹 Cleaning up..."
${COMPOSE_CMD} down -v > /dev/null 2>&1
cd /tmp
rm -rf gitea-test-$STUDENT_ID

echo ""
echo "=========================================="
echo "AUTOMATED TEST RESULTS"
echo "=========================================="
echo "Student ID: $STUDENT_ID"
echo "Automated Score: $SCORE/$MAX_SCORE points"
echo ""
echo "MANUAL REVIEW NEEDED (5 points):"
echo "  [ ] README complete instructions (2 pts)"
echo "  [ ] Real troubleshooting documented (2 pts)"
echo "  [ ] Personal reflection included (1 pt)"
echo ""
echo "TOTAL: $SCORE/13 + (manual review)/5 = ?/18"
echo "=========================================="

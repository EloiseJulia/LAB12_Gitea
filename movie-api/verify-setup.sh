#!/bin/bash

echo "=== Movie API Project Verification Script ==="
echo ""
echo "This script verifies that all necessary files and configurations are present"
echo "for the project to run on any machine (including professor's computer)."
echo ""

ERRORS=0
WARNINGS=0

# Check required files
echo "1. Checking required files..."
REQUIRED_FILES=(
    "pom.xml"
    "Dockerfile"
    "docker-compose.yml"
    "README.md"
    ".env.example"
    ".gitignore"
)

for file in "${REQUIRED_FILES[@]}"; do
    if [ -f "$file" ]; then
        echo "   ✅ $file exists"
    else
        echo "   ❌ $file is missing!"
        ((ERRORS++))
    fi
done

# Check source code structure
echo ""
echo "2. Checking source code structure..."
if [ -d "src/main/java/com/movies" ]; then
    echo "   ✅ Source code directory exists"
else
    echo "   ❌ Source code directory missing!"
    ((ERRORS++))
fi

if [ -d "src/test/java/com/movies" ]; then
    echo "   ✅ Test code directory exists"
else
    echo "   ❌ Test code directory missing!"
    ((ERRORS++))
fi

# Check for hardcoded paths
echo ""
echo "3. Checking for hardcoded paths or personal information..."
if grep -r "/Users/" src/ 2>/dev/null | grep -v ".git" > /dev/null; then
    echo "   ⚠️  Found hardcoded /Users/ paths (may need review)"
    ((WARNINGS++))
else
    echo "   ✅ No hardcoded /Users/ paths found"
fi

if grep -r "majorkan\|kane" src/ 2>/dev/null | grep -v ".git" > /dev/null; then
    echo "   ⚠️  Found personal usernames (may need review)"
    ((WARNINGS++))
else
    echo "   ✅ No personal usernames in source code"
fi

# Check .env.example
echo ""
echo "4. Checking .env.example file..."
if [ -f ".env.example" ]; then
    if grep -q "your_username_here\|your_password_here" .env.example; then
        echo "   ✅ .env.example has placeholder values"
    else
        echo "   ⚠️  .env.example may contain real credentials"
        ((WARNINGS++))
    fi
fi

# Check .gitignore
echo ""
echo "5. Checking .gitignore..."
if [ -f ".gitignore" ]; then
    if grep -q "\.env" .gitignore; then
        echo "   ✅ .env is in .gitignore"
    else
        echo "   ⚠️  .env not in .gitignore (security risk!)"
        ((WARNINGS++))
    fi
    
    if grep -q "target/" .gitignore; then
        echo "   ✅ target/ is in .gitignore"
    else
        echo "   ⚠️  target/ not in .gitignore"
        ((WARNINGS++))
    fi
else
    echo "   ❌ .gitignore missing!"
    ((ERRORS++))
fi

# Check Docker configuration
echo ""
echo "6. Checking Docker configuration..."
if [ -f "Dockerfile" ]; then
    if grep -q "FROM.*maven" Dockerfile && grep -q "FROM.*eclipse-temurin\|openjdk" Dockerfile; then
        echo "   ✅ Dockerfile uses multi-stage build"
    else
        echo "   ⚠️  Dockerfile may not use multi-stage build"
        ((WARNINGS++))
    fi
fi

if [ -f "docker-compose.yml" ]; then
    if grep -q "postgres" docker-compose.yml; then
        echo "   ✅ docker-compose.yml includes PostgreSQL"
    else
        echo "   ⚠️  docker-compose.yml may be missing PostgreSQL"
        ((WARNINGS++))
    fi
fi

# Check README
echo ""
echo "7. Checking README.md..."
if [ -f "README.md" ]; then
    README_SIZE=$(wc -l < README.md)
    if [ "$README_SIZE" -gt 50 ]; then
        echo "   ✅ README.md exists and has content ($README_SIZE lines)"
    else
        echo "   ⚠️  README.md seems too short"
        ((WARNINGS++))
    fi
else
    echo "   ❌ README.md missing!"
    ((ERRORS++))
fi

# Summary
echo ""
echo "=== Verification Summary ==="
echo "Errors: $ERRORS"
echo "Warnings: $WARNINGS"
echo ""

if [ $ERRORS -eq 0 ] && [ $WARNINGS -eq 0 ]; then
    echo "✅ All checks passed! Project should run on any machine."
    exit 0
elif [ $ERRORS -eq 0 ]; then
    echo "⚠️  Project has warnings but should still work."
    echo "   Review warnings above for potential improvements."
    exit 0
else
    echo "❌ Project has errors that need to be fixed!"
    echo "   Please fix the errors above before submission."
    exit 1
fi


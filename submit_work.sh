#!/bin/bash

# Submission Script for Gitea Exercise
# Copies work files to Git repository and pushes to remote

set -e  # Exit on any error

# === CONFIGURATION ===
STUDENT_ID="2023901706"  # Your student ID
# === END CONFIGURATION ===

echo "=== Submitting Gitea Exercise ==="
echo "Student ID: $STUDENT_ID"
echo "Current directory: $(pwd)"

# Check if this is a Git repository
if [ ! -d ".git" ]; then
    echo "❌ This is not a Git repository!"
    echo "Please run this script from your Git repository directory"
    exit 1
fi

# Check if required files exist in current directory
required_files=("docker-compose.yml" ".env.example" ".gitignore" "README.md" "PLAN.md")
missing_files=()

for file in "${required_files[@]}"; do
    if [ ! -f "$file" ]; then
        missing_files+=("$file")
    fi
done

if [ ${#missing_files[@]} -ne 0 ]; then
    echo "❌ Missing required files in current directory:"
    for file in "${missing_files[@]}"; do
        echo "   - $file"
    done
    echo "Please create these files in the current directory first"
    exit 1
fi

# Check if on correct branch
CURRENT_BRANCH=$(git branch --show-current 2>/dev/null || echo "")
if [ "$CURRENT_BRANCH" != "$STUDENT_ID" ]; then
    echo "Switching to branch: $STUDENT_ID"
    # Try to checkout existing branch, if fails create new branch
    git checkout "$STUDENT_ID" 2>/dev/null || git checkout -b "$STUDENT_ID"
else
    echo "Already on branch: $STUDENT_ID"
fi

# Add files to git
echo "Adding files to git..."
git add docker-compose.yml .env.example .gitignore README.md PLAN.md

# Check what will be committed
echo "Files to be committed:"
git status --short

# Confirm before committing
read -p "Do you want to proceed with commit and push? (y/n): " -n 1 -r
echo
if [[ ! $REPLY =~ ^[Yy]$ ]]; then
    echo "Operation cancelled."
    exit 0
fi

# Commit changes
echo "Committing changes..."
git commit -m "Complete Exercise 2: Gitea deployment

- Deployed Gitea with PostgreSQL database
- Configured SSH port mapping (2222:22) 
- Implemented health checks and service dependencies
- Tested web UI and Git operations
- Documented deployment process and troubleshooting
- Completed architecture planning"

# Push to remote
echo "Pushing to remote repository..."
git push origin "$STUDENT_ID"

echo ""
echo "✅ Submission complete!"
echo "✅ Files pushed to branch: $STUDENT_ID"
echo "✅ Verify at: https://gitee.com/professor_baptiste/lab12-exercise2-gitea"
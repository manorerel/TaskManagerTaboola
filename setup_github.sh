#!/bin/bash

echo "=========================================="
echo "GitHub Setup Helper"
echo "=========================================="
echo ""

# Check if git is initialized
if [ ! -d ".git" ]; then
    echo "Initializing git repository..."
    git init
    echo ""
fi

# Get GitHub username
echo "Enter your GitHub username:"
read -r GITHUB_USERNAME

if [ -z "$GITHUB_USERNAME" ]; then
    echo "Error: Username cannot be empty"
    exit 1
fi

# Remove existing origin if it exists
git remote remove origin 2>/dev/null

# Add the correct remote
REPO_URL="https://github.com/$GITHUB_USERNAME/TaskManagerTaboola.git"
echo ""
echo "Adding remote: $REPO_URL"
git remote add origin "$REPO_URL"

echo ""
echo "✅ Remote added successfully!"
echo ""
echo "Repository URL: $REPO_URL"
echo ""

# Check if there are uncommitted changes
if ! git diff-index --quiet HEAD -- 2>/dev/null; then
    echo "⚠️  You have uncommitted changes. Run:"
    echo "   git add ."
    echo "   git commit -m 'Task Manager: Spring Boot + H2 + React UI with tests'"
elif ! git rev-parse HEAD >/dev/null 2>&1; then
    echo "⚠️  No commits yet. Run:"
    echo "   git add ."
    echo "   git commit -m 'Task Manager: Spring Boot + H2 + React UI with tests'"
fi

echo ""
echo "Next steps:"
echo "1. Make sure your repository exists on GitHub:"
echo "   https://github.com/$GITHUB_USERNAME/TaskManagerTaboola"
echo ""
echo "2. Push your code:"
echo "   git branch -M main"
echo "   git push -u origin main"
echo ""
echo "3. When prompted, use:"
echo "   - Username: $GITHUB_USERNAME"
echo "   - Password: Your Personal Access Token (NOT your GitHub password!)"
echo ""
echo "Don't have a token? Get one here:"
echo "https://github.com/settings/tokens (select 'repo' scope)"
echo ""
echo "=========================================="


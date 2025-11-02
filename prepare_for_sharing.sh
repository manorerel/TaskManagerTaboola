#!/bin/bash

echo "=========================================="
echo "Preparing Task Manager Project for Sharing"
echo "=========================================="
echo ""

cd /home/manor/dev/TaskManagerTaboola

# Clean build artifacts
echo "1. Cleaning build artifacts..."
./gradlew clean
rm -rf .gradle build tmp /tmp/taskmanager*.log

# Option 1: Initialize Git and push to GitHub
echo ""
echo "=========================================="
echo "Option 1: Push to GitHub"
echo "=========================================="
echo ""
echo "Run these commands:"
echo ""
echo "  git init"
echo "  git add ."
echo "  git commit -m 'Initial commit: Task Manager with Spring Boot and React UI'"
echo ""
echo "Then create a repository on GitHub and run:"
echo "  git remote add origin https://github.com/YOUR_USERNAME/TaskManagerTaboola.git"
echo "  git branch -M main"
echo "  git push -u origin main"
echo ""

# Option 2: Create ZIP file
echo "=========================================="
echo "Option 2: Create ZIP file"
echo "=========================================="
echo ""
read -p "Do you want to create a ZIP file? (y/n) " -n 1 -r
echo
if [[ $REPLY =~ ^[Yy]$ ]]
then
    echo "Creating ZIP file..."
    cd ..
    zip -r TaskManagerTaboola.zip TaskManagerTaboola \
        -x "TaskManagerTaboola/.gradle/*" \
        -x "TaskManagerTaboola/build/*" \
        -x "TaskManagerTaboola/.idea/*" \
        -x "TaskManagerTaboola/frontend/node_modules/*" \
        -x "TaskManagerTaboola/frontend/build/*" \
        -x "TaskManagerTaboola/.git/*" \
        -x "*.log"

    echo ""
    echo "✅ ZIP file created: ../TaskManagerTaboola.zip"
    echo "   Size: $(du -h ../TaskManagerTaboola.zip | cut -f1)"
    echo ""
    echo "Upload this file to:"
    echo "  - Google Drive"
    echo "  - Dropbox"
    echo "  - WeTransfer (wetransfer.com)"
    echo ""
fi

echo "=========================================="
echo "Next Steps"
echo "=========================================="
echo ""
echo "1. Copy the email template from EMAIL_TEMPLATE.txt"
echo "2. Replace [YOUR_NAME], [INTERVIEWER_NAME], and [YOUR_LINK]"
echo "3. Send the email!"
echo ""
echo "Need help? Check HOW_TO_SHARE.md for detailed instructions"
echo ""
echo "Good luck with your interview! 🚀"
echo "=========================================="


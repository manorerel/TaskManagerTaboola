#!/bin/bash

echo "=========================================="
echo "Task Manager - Startup Script"
echo "=========================================="
echo ""

# Kill any existing backend process
echo "Stopping any existing backend..."
pkill -9 -f "java.*TaskManagerTaboola" 2>/dev/null
sleep 2

# Start backend
echo "Starting backend server..."
cd /home/manor/dev/TaskManagerTaboola
nohup ./gradlew bootRun > /tmp/taskmanager-backend.log 2>&1 &
BACKEND_PID=$!

echo "Backend starting (PID: $BACKEND_PID)..."
echo "Waiting for backend to be ready..."

# Wait for backend to start
MAX_WAIT=60
WAIT_TIME=0
while [ $WAIT_TIME -lt $MAX_WAIT ]; do
    if curl -s http://localhost:8080/api/tasks -H "X-User-Id: 1" > /dev/null 2>&1; then
        echo "✅ Backend is ready!"
        break
    fi
    sleep 2
    WAIT_TIME=$((WAIT_TIME + 2))
    echo "  Still waiting... ($WAIT_TIME seconds)"
done

if [ $WAIT_TIME -ge $MAX_WAIT ]; then
    echo "⚠️  Backend took too long to start. Check logs: tail -f /tmp/taskmanager-backend.log"
    exit 1
fi

echo ""
echo "=========================================="
echo "✅ Task Manager is Ready!"
echo "=========================================="
echo ""
echo "Backend:"
echo "  URL: http://localhost:8080"
echo "  H2 Console: http://localhost:8080/h2-console"
echo "  Logs: tail -f /tmp/taskmanager-backend.log"
echo ""
echo "Frontend:"
echo "  Open this file in your browser:"
echo "  file:///home/manor/dev/TaskManagerTaboola/frontend/index.html"
echo ""
echo "  Or start a web server:"
echo "  cd /home/manor/dev/TaskManagerTaboola/frontend"
echo "  python3 -m http.server 3000"
echo "  Then open: http://localhost:3000"
echo ""
echo "Sample Users:"
echo "  - admin (ID: 1) - ADMIN role"
echo "  - manager (ID: 2) - USER role with team"
echo "  - john (ID: 3) - USER role"
echo "  - jane (ID: 4) - USER role"
echo ""
echo "To stop backend:"
echo "  pkill -9 -f 'java.*TaskManagerTaboola'"
echo ""
echo "=========================================="


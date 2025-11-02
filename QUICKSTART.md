# 🚀 Task Manager - Quick Start Card

## Start the Application

```bash
cd /home/manor/dev/TaskManagerTaboola
./gradlew bootRun
```

Then open: `file:///home/manor/dev/TaskManagerTaboola/frontend/index.html`

## URLs

- **Frontend UI:** Open `frontend/index.html` in browser
- **Backend API:** http://localhost:8080/api/tasks
- **H2 Console:** http://localhost:8080/h2-console (sa / no password)

## 📋 Where to Find Logs

### Backend Logs (if started with nohup):
```bash
tail -f /tmp/taskmanager-backend.log
```

### Backend Logs (if started with ./gradlew bootRun):
Logs appear directly in the terminal where you ran the command

### Check if Backend is Running:
```bash
# Test the API
curl http://localhost:8080/api/tasks -H "X-User-Id: 1"

# Check running processes
ps aux | grep java | grep TaskManagerTaboola
```

### Browser Console Logs (for UI errors):
1. Open browser (Chrome/Firefox)
2. Press **F12** to open Developer Tools
3. Click on **Console** tab
4. Try the action again and see the error details
5. Click on **Network** tab to see failed requests

## Sample Users

| User | ID | Role | Can Do |
|------|----|----|--------|
| admin | 1 | ADMIN | See & manage ALL tasks |
| manager | 2 | USER | Own tasks + team view |
| john | 3 | USER | Only own tasks |
| jane | 4 | USER | Only own tasks |

## Quick Test

1. Select "admin" → See all 11 tasks
2. Select "john" → See only john's tasks
3. Select "manager" → Check "Show team tasks" → See team's tasks
4. Click "+ New Task" → Create a task
5. Change status dropdown → Update task
6. Click 🗑️ Delete → Delete task

## Features

✅ Create, Read, Update, Delete tasks
✅ User permissions (ADMIN vs USER)
✅ Manager team view
✅ Status filtering (TODO, IN_PROGRESS, DONE)
✅ Beautiful responsive UI
✅ Real-time updates

## ❌ Troubleshooting "Failed to Fetch" Error

### Problem: UI shows "failed to fetch tasks" error

**Solution Steps:**

1. **Check if backend is running:**
   ```bash
   curl http://localhost:8080/api/tasks -H "X-User-Id: 1"
   ```
   
   If you get data (JSON array), backend is running ✅
   
   If you get "Connection refused" or no response, backend is NOT running ❌

2. **Start the backend if not running:**
   ```bash
   cd /home/manor/dev/TaskManagerTaboola
   ./gradlew bootRun
   ```
   
   Wait for: "Started Main in X seconds" message

3. **Check backend logs for errors:**
   ```bash
   # If started in background
   tail -f /tmp/taskmanager-backend.log
   
   # Check for port conflicts
   lsof -i :8080
   ```

4. **Open browser console (F12) to see the actual error:**
   - Press **F12** in your browser
   - Go to **Console** tab
   - Look for red error messages
   - Go to **Network** tab to see failed requests
   - Check the request URL and response

5. **Common causes:**
   - ❌ Backend not started → Run `./gradlew bootRun`
   - ❌ Backend crashed → Check logs in terminal
   - ❌ Port 8080 in use → Kill old process: `pkill -9 -f java.*TaskManagerTaboola`
   - ❌ Wrong URL in frontend → Should be `http://localhost:8080` not `https`
   - ❌ CORS not enabled → Check CorsConfig.java exists
   - ❌ Browser cache → Hard refresh (Ctrl+Shift+R or Cmd+Shift+R)

## Stop Backend

```bash
pkill -9 -f "java.*TaskManagerTaboola"
```

## Help

- Detailed guide: `FRONTEND_GUIDE.md`
- API docs: `README.md`
- Complete info: `COMPLETE_IMPLEMENTATION.md`


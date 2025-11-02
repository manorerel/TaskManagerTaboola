# Task Manager - Complete Setup Guide

## 🚀 Quick Start

### Backend (Spring Boot + H2)

1. **Start the backend server:**
   ```bash
   cd /home/manor/dev/TaskManagerTaboola
   ./gradlew bootRun
   ```
   
   The server will start on `http://localhost:8080`

### Frontend (Standalone HTML/JavaScript)

2. **Open the frontend in your browser:**
   ```bash
   # Simply open the file in any web browser
   cd /home/manor/dev/TaskManagerTaboola/frontend
   # Then open index.html in your browser
   ```
   
   Or you can start a simple HTTP server:
   ```bash
   cd /home/manor/dev/TaskManagerTaboola/frontend
   python3 -m http.server 3000
   ```
   Then open `http://localhost:3000`

## ✨ Features

### User Interface
- **Modern, Responsive Design** - Beautiful gradient background with card-based layout
- **User Switching** - Switch between different users to test permissions
- **Real-time Updates** - Instant feedback for all operations
- **Status Management** - Quick status changes with color-coded badges
- **Filtering** - Filter tasks by status (TODO, IN_PROGRESS, DONE)
- **Manager View** - Special view for managers to see team tasks

### Users Available

| User ID | Username | Role | Permissions |
|---------|----------|------|-------------|
| 1 | admin | ADMIN | Can view and manage ALL tasks |
| 2 | manager | USER | Can manage own tasks + view team tasks |
| 3 | john | USER | Can only manage own tasks (reports to manager) |
| 4 | jane | USER | Can only manage own tasks (reports to manager) |

### Sample Data

The backend automatically creates:
- **4 users** (admin, manager, john, jane) with manager-employee relationships
- **11 sample tasks** with different statuses distributed across all users:
  - 3 tasks for manager (TODO, IN_PROGRESS, DONE)
  - 4 tasks for john (mix of statuses)
  - 4 tasks for jane (mix of statuses)

## 🎯 Usage Examples

### 1. As Admin (View All Tasks)
- Select "admin (ADMIN)" from the dropdown
- You'll see ALL tasks from all users
- You can modify or delete any task

### 2. As Regular User (john)
- Select "john (USER)" from the dropdown
- You'll only see john's own tasks
- Try to change john's task status - ✅ works
- Switch to another user and notice you can't see john's tasks anymore

### 3. As Manager (View Team Tasks)
- Select "manager (USER)" from the dropdown
- Check the "Show team tasks" checkbox
- You'll see manager's tasks + john's tasks + jane's tasks
- This demonstrates the manager hierarchy feature

### 4. Create a New Task
- Click "+ New Task" button
- Fill in the title (required)
- Optionally add description and select status
- Click "Create Task"
- The task appears immediately

### 5. Update Task Status
- Use the dropdown in each task card
- Changes apply immediately
- Try with different users to test permissions

### 6. Delete a Task
- Click the "🗑️ Delete" button
- Confirm the deletion
- Works only if you have permission

## 🔒 Permission Testing

### Test Scenario 1: Regular User Permissions
1. Select "john (USER)"
2. Create a task as john
3. Switch to "jane (USER)"
4. Notice you DON'T see john's task (permission denied)
5. Switch to "admin (ADMIN)"
6. Now you CAN see john's task (admin sees all)

### Test Scenario 2: Manager Team View
1. Select "manager (USER)"
2. Check "Show team tasks"
3. You see tasks from: manager, john, jane
4. Uncheck "Show team tasks"
5. You only see manager's own tasks

### Test Scenario 3: Admin Powers
1. Select "admin (ADMIN)"
2. You see all tasks from all users
3. Filter by status "IN_PROGRESS"
4. You see IN_PROGRESS tasks from ALL users
5. Modify or delete any task - it works!

## 🎨 UI Features

### Color-Coded Status Badges
- 🟠 **Orange** - TODO tasks
- 🔵 **Blue** - IN_PROGRESS tasks
- 🟢 **Green** - DONE tasks

### Responsive Design
- Works on desktop, tablet, and mobile
- Cards automatically adjust to screen size
- Touch-friendly buttons and controls

### Smooth Animations
- Cards fade in when loading
- Hover effects on tasks
- Slide-in animation for error messages
- Smooth transitions on all interactions

## 🔧 Technical Details

### Backend API Endpoints
```
GET    /api/tasks              - Get all tasks (filtered by user)
GET    /api/tasks/team         - Get manager's team tasks
GET    /api/tasks?status=TODO  - Filter by status
POST   /api/tasks              - Create new task
PUT    /api/tasks/{id}         - Update task
DELETE /api/tasks/{id}         - Delete task
```

### Frontend Technology
- **Vanilla JavaScript** - No frameworks required
- **Fetch API** - For HTTP requests
- **CSS3** - Modern styling with animations
- **Responsive Grid** - Card layout

### Backend Technology
- **Spring Boot 3.1.5** - Java framework
- **H2 Database** - In-memory database
- **Spring Data JPA** - ORM and repositories
- **Lombok** - Boilerplate reduction
- **CORS Enabled** - Allows frontend requests

## 📊 Database Access

You can also access the H2 database console:

1. Open `http://localhost:8080/h2-console`
2. Enter:
   - JDBC URL: `jdbc:h2:mem:taskdb`
   - Username: `sa`
   - Password: (leave empty)
3. Click "Connect"
4. Run SQL queries:
   ```sql
   SELECT * FROM users;
   SELECT * FROM tasks;
   SELECT t.*, u.username 
   FROM tasks t 
   JOIN users u ON t.owner_id = u.id;
   ```

## 🐛 Troubleshooting

### Frontend can't connect to backend
**Problem:** API requests fail with network error

**Solution:**
1. Make sure backend is running: `./gradlew bootRun`
2. Check backend is on port 8080: `http://localhost:8080/api/tasks`
3. Verify CORS is enabled (CorsConfig.java created)
4. Check browser console (F12) for error details

### No tasks showing
**Problem:** Empty task list

**Solution:**
1. Select "admin (ADMIN)" to see all tasks
2. Check that sample data was initialized (check backend logs)
3. Create a new task manually
4. Verify the backend is running and database is initialized

### Permission denied errors
**Problem:** "You don't have permission to view/modify this task"

**Solution:**
- This is expected! The permission system is working
- Regular users can only see their own tasks
- Try switching to admin to see all tasks
- Or switch to the task owner user

### Backend won't start
**Problem:** Port 8080 already in use

**Solution:**
```bash
# Kill existing process
pkill -9 -f "java.*TaskManagerTaboola"

# Or change port in application.properties:
# server.port=8081
```

## 🎓 Learning Points

This project demonstrates:

1. **RESTful API Design** - Standard HTTP methods (GET, POST, PUT, DELETE)
2. **Permission System** - Role-based access control (ADMIN vs USER)
3. **Database Relationships** - User-Task ownership, Manager-Employee hierarchy
4. **CORS Configuration** - Enabling cross-origin requests
5. **Frontend-Backend Integration** - API consumption with Fetch
6. **Responsive UI** - Modern CSS with Grid and Flexbox
7. **Error Handling** - Proper error messages and user feedback
8. **Spring Data JPA** - Automatic repository implementation
9. **H2 Database** - In-memory database for rapid development

## 📝 Next Steps

To enhance this application, consider:

- Add user authentication (JWT tokens)
- Implement task search functionality
- Add due dates and priorities
- Enable task assignments to other users
- Add real-time updates with WebSockets
- Create task categories/tags
- Add file attachments
- Implement activity logs
- Add email notifications
- Create a dashboard with statistics

## 🎉 Enjoy!

You now have a fully functional Task Manager with:
- ✅ Working backend with Spring Boot + H2
- ✅ Beautiful, responsive UI
- ✅ Complete CRUD operations
- ✅ Permission system
- ✅ Manager hierarchy support
- ✅ Sample data pre-loaded
- ✅ Real-time updates
- ✅ Error handling

Test it out and explore the different features!


# Task Manager Frontend

A modern, responsive React UI for the Task Manager backend.

## Features

✅ **User Management**
- Switch between different users (admin, manager, john, jane)
- View tasks based on user permissions

✅ **Task Operations**
- Create new tasks
- Update task status, title, and description
- Delete tasks (with permissions)
- Filter tasks by status (TODO, IN_PROGRESS, DONE)

✅ **Manager Features**
- View team tasks (for manager user)
- See all tasks from employees who report to the manager

✅ **Real-time Updates**
- Instant task status changes
- Visual feedback for all actions
- Error handling with user-friendly messages

## Prerequisites

- Node.js 14+ and npm
- Backend server running on http://localhost:8080

## Installation

```bash
cd frontend
npm install
```

## Running the Application

```bash
npm start
```

The application will start on `http://localhost:3000`

## Usage

### 1. Select User
Use the dropdown in the header to switch between users:
- **admin** (ADMIN role) - Can see and manage all tasks
- **manager** (USER role) - Can manage own tasks + view team tasks
- **john** (USER role) - Can only manage own tasks
- **jane** (USER role) - Can only manage own tasks

### 2. Create Tasks
- Click the "+ New Task" button
- Fill in the form (title is required)
- Select initial status
- Click "Create Task"

### 3. Manage Tasks
- **Change Status**: Use the dropdown in each task card
- **Edit**: Click the "✏️ Edit" button to modify title and description
- **Delete**: Click the "🗑️ Delete" button (with confirmation)

### 4. Filter Tasks
- Use the "Filter by status" dropdown to show only:
  - All tasks
  - TODO tasks
  - IN_PROGRESS tasks
  - DONE tasks

### 5. Manager View (for manager user only)
- Check "Show team tasks" to see tasks from all team members
- This includes tasks from john and jane (who report to the manager)

## Permission System

### Regular Users (john, jane)
- ✅ Can create tasks
- ✅ Can view own tasks
- ✅ Can update own tasks
- ✅ Can delete own tasks
- ❌ Cannot view other users' tasks
- ❌ Cannot modify other users' tasks

### Manager (manager)
- ✅ All regular user permissions
- ✅ Can view team tasks (employees reporting to them)
- ❌ Cannot modify team members' tasks (only view)

### Admin (admin)
- ✅ Can view all tasks from all users
- ✅ Can modify any task
- ✅ Can delete any task
- ✅ Full system access

## Technology Stack

- **React 18** - UI framework
- **Axios** - HTTP client for API calls
- **CSS3** - Modern styling with animations
- **Responsive Design** - Works on desktop and mobile

## API Integration

The frontend communicates with the backend through these endpoints:

- `GET /api/tasks` - Get all tasks (filtered by user permissions)
- `GET /api/tasks/team` - Get tasks for manager's team
- `GET /api/tasks/{id}` - Get specific task
- `POST /api/tasks` - Create new task
- `PUT /api/tasks/{id}` - Update task
- `DELETE /api/tasks/{id}` - Delete task

All requests include the `X-User-Id` header for authentication.

## Development

### Project Structure
```
frontend/
├── public/
│   └── index.html
├── src/
│   ├── App.js          # Main application component
│   ├── App.css         # Application styles
│   ├── index.js        # Entry point
│   └── index.css       # Global styles
├── package.json
└── README.md
```

### Building for Production

```bash
npm run build
```

This creates an optimized production build in the `build/` directory.

## Troubleshooting

### Backend Connection Issues
- Ensure the backend is running on `http://localhost:8080`
- Check that CORS is enabled in the backend
- Verify the backend database has sample users initialized

### Tasks Not Loading
- Open browser console (F12) to check for errors
- Verify the correct user is selected
- Check network tab for failed API calls

### Permission Errors
- Make sure you're logged in as the correct user
- Admin can do everything
- Regular users can only manage their own tasks

## Screenshots

The UI includes:
- Modern gradient background
- Card-based task layout
- Color-coded status badges (Orange=TODO, Blue=IN_PROGRESS, Green=DONE)
- Smooth animations and transitions
- Responsive design for mobile and desktop

## Future Enhancements

- User authentication (JWT)
- Real-time updates (WebSocket)
- Task search functionality
- Due dates and priorities
- Task assignments
- Activity history
- Dark mode toggle


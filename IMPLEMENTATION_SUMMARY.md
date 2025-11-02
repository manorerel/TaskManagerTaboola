# Task Manager Backend - Implementation Summary

## ✅ Completed Implementation

I've successfully implemented a minimal Task Manager backend in **Java** with Spring Boot, H2 database, and full CRUD operations with user permission management.

## 🏗️ Architecture

### Tech Stack
- **Java 17**
- **Spring Boot 3.1.5** (Web, Data JPA)
- **H2 Database** (in-memory)
- **Lombok** (for cleaner code)
- **Gradle 8.5** (build tool)

### Project Structure

```
src/main/java/org/example/
├── Main.java                          # Spring Boot application entry
├── config/
│   └── DataInitializer.java          # Initializes sample users on startup
├── controller/
│   └── TaskController.java           # REST API endpoints (CRUD)
├── dto/
│   ├── TaskCreateRequest.java        # Request DTO for creating tasks
│   ├── TaskUpdateRequest.java        # Request DTO for updating tasks
│   └── TaskResponse.java             # Response DTO with task data
├── exception/
│   └── GlobalExceptionHandler.java   # Centralized error handling
├── model/
│   ├── Task.java                     # Task entity with JPA annotations
│   └── User.java                     # User entity with Role enum
├── repository/
│   ├── TaskRepository.java           # Spring Data JPA repository for tasks
│   └── UserRepository.java           # Spring Data JPA repository for users
└── service/
    └── TaskService.java              # Business logic with permission checks
```

## 🔐 Permission System

### User Roles
1. **ADMIN** - Full access to all tasks
   - Can view all tasks from all users
   - Can modify/delete any task
   - Filtering works across all tasks

2. **USER** - Limited to own tasks
   - Can only view their own tasks
   - Can only modify/delete their own tasks
   - Filtering only applies to their tasks
   - Returns 403 Forbidden when accessing others' tasks

### Sample Users (Auto-created on startup)
- **User ID 1**: `admin` (ADMIN role)
- **User ID 2**: `john` (USER role)
- **User ID 3**: `jane` (USER role)

## 📡 API Endpoints

All endpoints use header: `X-User-Id: {userId}` for authentication

### 1. GET /api/tasks
Get all tasks visible to the user (with optional status filter)

**Query Parameters:**
- `status` (optional): `TODO`, `IN_PROGRESS`, or `DONE`

**Example:**
```bash
curl -X GET "http://localhost:8080/api/tasks?status=TODO" -H "X-User-Id: 1"
```

### 2. GET /api/tasks/{id}
Get a specific task by ID (if user has permission)

**Example:**
```bash
curl -X GET http://localhost:8080/api/tasks/1 -H "X-User-Id: 2"
```

### 3. POST /api/tasks
Create a new task owned by the requesting user

**Body:**
```json
{
  "title": "Task Title",
  "description": "Task Description",
  "status": "TODO"
}
```

**Example:**
```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 2" \
  -d '{"title": "New Task", "description": "Details", "status": "TODO"}'
```

### 4. PUT /api/tasks/{id}
Update an existing task (if user has permission)

**Body (all fields optional):**
```json
{
  "title": "Updated Title",
  "description": "Updated Description",
  "status": "IN_PROGRESS"
}
```

**Example:**
```bash
curl -X PUT http://localhost:8080/api/tasks/1 \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 2" \
  -d '{"status": "DONE"}'
```

### 5. DELETE /api/tasks/{id}
Delete a task (if user has permission)

**Example:**
```bash
curl -X DELETE http://localhost:8080/api/tasks/1 -H "X-User-Id: 2"
```

## ✨ Key Features Implemented

### 1. Complete CRUD Operations
- ✅ Create tasks
- ✅ Read tasks (single and list)
- ✅ Update tasks
- ✅ Delete tasks

### 2. User Permission Management
- ✅ Role-based access control (ADMIN vs USER)
- ✅ Task ownership tracking
- ✅ Permission validation on every operation
- ✅ Proper error responses (403 Forbidden, 404 Not Found)

### 3. Filtering Support
- ✅ Filter by task status
- ✅ Permission-aware filtering (users see only their filtered tasks)

### 4. Data Validation
- ✅ Input validation using Bean Validation
- ✅ Required field checks
- ✅ Proper error messages

### 5. Error Handling
- ✅ Global exception handler
- ✅ Structured error responses with timestamps
- ✅ Validation error details
- ✅ HTTP status codes (400, 403, 404, 500)

### 6. Database
- ✅ H2 in-memory database
- ✅ JPA entities with relationships
- ✅ Automatic schema generation
- ✅ H2 console for debugging

## 🚀 Running the Application

### Start the server:
```bash
./gradlew bootRun
```

Server runs on: **http://localhost:8080**

### Run tests:
```bash
./test_api.sh
```

### Access H2 Console:
**URL:** http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:taskdb`
- Username: `sa`
- Password: (empty)

## 📊 Test Results

The implementation has been tested and verified:

✅ **Permission Tests:**
- Regular users can only see their own tasks
- Admins can see all tasks
- Users cannot access others' tasks (403 Forbidden)
- Admins can access any task

✅ **CRUD Tests:**
- Tasks created successfully with proper owner assignment
- Tasks updated successfully (only by owner or admin)
- Tasks deleted successfully (only by owner or admin)
- Tasks retrieved with proper filtering

✅ **Filtering Tests:**
- Status filtering works correctly
- Filtered results respect permission boundaries

## 🔍 Who Can See Which Tasks?

### Scenario Examples:

1. **John (USER) creates a task** → Only John and Admin can see it
2. **Jane (USER) creates a task** → Only Jane and Admin can see it
3. **Admin views all tasks** → Sees John's + Jane's tasks
4. **John tries to view Jane's task** → 403 Forbidden
5. **Admin tries to view Jane's task** → Success
6. **John filters by status=TODO** → Only sees his own TODO tasks
7. **Admin filters by status=TODO** → Sees all TODO tasks from all users

## 📝 Additional Notes

- The implementation uses a simplified authentication mechanism (X-User-Id header) for demonstration
- In production, replace with proper authentication (JWT, OAuth2, Spring Security)
- The H2 database is in-memory, so data is lost on restart
- For production, migrate to PostgreSQL, MySQL, or another persistent database
- The repositories are Spring Data JPA interfaces - no manual implementation needed
- Lombok generates boilerplate code (getters, setters, constructors)

## 🎯 Summary

This is a fully functional Task Manager backend with:
- Complete CRUD operations
- Role-based permission system
- User ownership tracking
- Status filtering
- Proper error handling
- RESTful API design
- H2 database integration
- Automatic data initialization

The system correctly enforces permissions: regular users can only manage their own tasks, while admins have full access to all tasks.


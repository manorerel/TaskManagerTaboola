# Task Manager Backend

A minimal Task Manager REST API built with Spring Boot, H2 database, and user permission management.

## Features

- **CRUD Operations**: Create, Read, Update, Delete tasks
- **User Permissions**: 
  - `ADMIN` role: Can view and manage all tasks
  - `USER` role: Can only view and manage their own tasks
- **Filter Support**: Filter tasks by status (TODO, IN_PROGRESS, DONE)
- **H2 In-Memory Database**: Quick setup with no external database needed

## Technologies

- Java 17
- Spring Boot 3.1.5
- Spring Data JPA
- H2 Database
- Lombok
- Gradle

## Getting Started

### Prerequisites

- Java 17 or higher
- Gradle (or use the included wrapper)

### Build and Run

```bash
# Build the project
./gradlew build

# Run the application
./gradlew bootRun
```

The server will start on `http://localhost:8080`

### H2 Console

Access the H2 database console at: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:taskdb`
- Username: `sa`
- Password: (leave empty)

## API Endpoints

All endpoints require the `X-User-Id` header to identify the user making the request.

### Sample Users (Created on Startup)

- User ID `1`: admin (ADMIN role) - Can see all tasks
- User ID `2`: john (USER role) - Can only see their own tasks
- User ID `3`: jane (USER role) - Can only see their own tasks

### Endpoints

#### 1. Get All Tasks

```http
GET /api/tasks
Header: X-User-Id: 1
Query Params (optional): status=TODO|IN_PROGRESS|DONE
```

**Response:**
```json
[
  {
    "id": 1,
    "title": "Task Title",
    "description": "Task Description",
    "status": "TODO",
    "ownerId": 2,
    "ownerUsername": "john",
    "createdAt": "2024-01-01T10:00:00",
    "updatedAt": "2024-01-01T10:00:00"
  }
]
```

#### 2. Get Task by ID

```http
GET /api/tasks/{id}
Header: X-User-Id: 1
```

#### 3. Create Task

```http
POST /api/tasks
Header: X-User-Id: 2
Content-Type: application/json

{
  "title": "New Task",
  "description": "Task description",
  "status": "TODO"
}
```

#### 4. Update Task

```http
PUT /api/tasks/{id}
Header: X-User-Id: 2
Content-Type: application/json

{
  "title": "Updated Title",
  "description": "Updated description",
  "status": "IN_PROGRESS"
}
```

All fields are optional in update requests.

#### 5. Delete Task

```http
DELETE /api/tasks/{id}
Header: X-User-Id: 2
```

## Permission Rules

### For Regular Users (USER role)

- Can only see their own tasks
- Can only modify/delete their own tasks
- Will receive 403 Forbidden if trying to access other users' tasks

### For Admin Users (ADMIN role)

- Can see all tasks from all users
- Can modify/delete any task
- When filtering by status, sees all matching tasks regardless of owner

## Example Usage with curl

### Create a task as user 'john' (ID: 2)

```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 2" \
  -d '{
    "title": "My First Task",
    "description": "This is a test task",
    "status": "TODO"
  }'
```

### Get all tasks as admin (ID: 1)

```bash
curl -X GET http://localhost:8080/api/tasks \
  -H "X-User-Id: 1"
```

### Get only your own tasks as john (ID: 2)

```bash
curl -X GET http://localhost:8080/api/tasks \
  -H "X-User-Id: 2"
```

### Filter tasks by status

```bash
curl -X GET "http://localhost:8080/api/tasks?status=TODO" \
  -H "X-User-Id: 1"
```

### Update a task

```bash
curl -X PUT http://localhost:8080/api/tasks/1 \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 2" \
  -d '{
    "status": "IN_PROGRESS"
  }'
```

### Delete a task

```bash
curl -X DELETE http://localhost:8080/api/tasks/1 \
  -H "X-User-Id: 2"
```

## Error Responses

### 400 Bad Request
```json
{
  "status": 400,
  "message": "Validation failed",
  "errors": {
    "title": "Title is required"
  },
  "timestamp": "2024-01-01T10:00:00"
}
```

### 403 Forbidden
```json
{
  "status": 403,
  "message": "You don't have permission to view this task",
  "timestamp": "2024-01-01T10:00:00"
}
```

### 404 Not Found
```json
{
  "status": 404,
  "message": "Task not found with id: 999",
  "timestamp": "2024-01-01T10:00:00"
}
```

## Project Structure

```
src/main/java/org/example/
├── Main.java                          # Spring Boot application entry point
├── config/
│   └── DataInitializer.java          # Initializes sample users
├── controller/
│   └── TaskController.java           # REST API endpoints
├── dto/
│   ├── TaskCreateRequest.java        # DTO for creating tasks
│   ├── TaskUpdateRequest.java        # DTO for updating tasks
│   └── TaskResponse.java             # DTO for task responses
├── exception/
│   └── GlobalExceptionHandler.java   # Global error handling
├── model/
│   ├── Task.java                     # Task entity
│   └── User.java                     # User entity
├── repository/
│   ├── TaskRepository.java           # Task data access
│   └── UserRepository.java           # User data access
└── service/
    └── TaskService.java              # Business logic and permissions
```

## Notes

- This is a simplified implementation using a custom `X-User-Id` header for authentication
- In a production environment, you should use proper authentication (JWT, OAuth2, etc.)
- The H2 database is in-memory, so all data is lost when the application stops
- For production, replace H2 with a persistent database (PostgreSQL, MySQL, etc.)


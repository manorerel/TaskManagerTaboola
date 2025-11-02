# Quick Reference Guide

## 🚀 Start/Stop Application

### Start the server:
```bash
./gradlew bootRun
```

### Stop the server:
Press `Ctrl+C` in the terminal

### Build without running:
```bash
./gradlew build
```

### Clean build:
```bash
./gradlew clean build
```

## 📋 Sample Users

| User ID | Username | Role  | Permissions |
|---------|----------|-------|-------------|
| 1       | admin    | ADMIN | See and manage ALL tasks |
| 2       | john     | USER  | See and manage only own tasks |
| 3       | jane     | USER  | See and manage only own tasks |

## 🔗 Quick API Commands

### Create a task:
```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 2" \
  -d '{"title": "My Task", "description": "Details", "status": "TODO"}'
```

### Get all tasks (as admin):
```bash
curl -X GET http://localhost:8080/api/tasks -H "X-User-Id: 1"
```

### Get my tasks (as regular user):
```bash
curl -X GET http://localhost:8080/api/tasks -H "X-User-Id: 2"
```

### Filter by status:
```bash
curl -X GET "http://localhost:8080/api/tasks?status=TODO" -H "X-User-Id: 1"
```

### Get specific task:
```bash
curl -X GET http://localhost:8080/api/tasks/1 -H "X-User-Id: 2"
```

### Update a task:
```bash
curl -X PUT http://localhost:8080/api/tasks/1 \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 2" \
  -d '{"status": "DONE"}'
```

### Delete a task:
```bash
curl -X DELETE http://localhost:8080/api/tasks/1 -H "X-User-Id: 2"
```

## 📊 Task Statuses

- `TODO` - Not started
- `IN_PROGRESS` - Work in progress
- `DONE` - Completed

## 🔍 H2 Database Console

**URL:** http://localhost:8080/h2-console

**Settings:**
- JDBC URL: `jdbc:h2:mem:taskdb`
- Username: `sa`
- Password: (leave empty)

**Useful SQL queries:**
```sql
-- View all users
SELECT * FROM users;

-- View all tasks
SELECT * FROM tasks;

-- View tasks with owner info
SELECT t.*, u.username 
FROM tasks t 
JOIN users u ON t.owner_id = u.id;
```

## ⚙️ Configuration Files

### application.properties
Location: `src/main/resources/application.properties`

Change server port:
```properties
server.port=8081
```

Enable more SQL logging:
```properties
spring.jpa.show-sql=true
logging.level.org.hibernate.SQL=DEBUG
```

## 🧪 Testing

### Run all tests:
```bash
./gradlew test
```

### Run integration test script:
```bash
./test_api.sh
```

## 📁 Important Files

| File | Purpose |
|------|---------|
| `build.gradle.kts` | Dependencies and build configuration |
| `src/main/java/org/example/Main.java` | Application entry point |
| `src/main/java/org/example/controller/TaskController.java` | REST API endpoints |
| `src/main/java/org/example/service/TaskService.java` | Business logic + permissions |
| `src/main/java/org/example/model/Task.java` | Task entity |
| `src/main/java/org/example/model/User.java` | User entity |
| `src/main/resources/application.properties` | Configuration |

## 🐛 Troubleshooting

### Port already in use:
```bash
# Find what's using port 8080
lsof -i :8080

# Kill the process
kill -9 <PID>

# Or change the port in application.properties
```

### Application won't start:
```bash
# Clean and rebuild
./gradlew clean build
./gradlew bootRun
```

### Database issues:
- H2 is in-memory, data is lost on restart
- Check H2 console to verify data
- Look at application logs for SQL statements

## 📖 Documentation

- `README.md` - Full API documentation
- `IMPLEMENTATION_SUMMARY.md` - Implementation details
- `REPOSITORY_EXPLANATION.md` - How repositories work
- `test_api.sh` - Automated API tests

## 🎯 Common Scenarios

### As a regular user (john):
```bash
# Create my task
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" -H "X-User-Id: 2" \
  -d '{"title": "My Task", "status": "TODO"}'

# See only my tasks
curl -X GET http://localhost:8080/api/tasks -H "X-User-Id: 2"

# Update my task
curl -X PUT http://localhost:8080/api/tasks/1 \
  -H "Content-Type: application/json" -H "X-User-Id: 2" \
  -d '{"status": "DONE"}'
```

### As admin:
```bash
# See everyone's tasks
curl -X GET http://localhost:8080/api/tasks -H "X-User-Id: 1"

# Modify anyone's task
curl -X PUT http://localhost:8080/api/tasks/1 \
  -H "Content-Type: application/json" -H "X-User-Id: 1" \
  -d '{"status": "DONE"}'

# Delete anyone's task
curl -X DELETE http://localhost:8080/api/tasks/1 -H "X-User-Id: 1"
```

## 🔐 Security Note

This implementation uses a simple `X-User-Id` header for demonstration. In production:
- Implement proper authentication (JWT, OAuth2)
- Use Spring Security
- Add password hashing
- Add session management
- Add HTTPS/TLS

## 💡 Next Steps

To enhance this application, consider adding:
- User authentication (Spring Security + JWT)
- Task assignments (assign to other users)
- Task priorities
- Due dates
- Task comments
- File attachments
- Email notifications
- Pagination for large datasets
- Search functionality
- Task categories/tags


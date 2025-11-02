# Task Manager - Project Summary

## 🎯 Project Goal
Build a minimal Task Manager backend in Java with Spring Boot, H2 database, and a working UI to demonstrate CRUD operations with user permissions.

## ✅ What Was Delivered

### Backend Implementation
- **Framework:** Spring Boot 3.1.5 with Java 17
- **Database:** H2 in-memory database
- **Architecture:** Clean layered architecture (Controller → Service → Repository)
- **API:** RESTful endpoints for task management
- **Features:**
  - Complete CRUD operations for tasks
  - User management with role-based permissions
  - Manager-employee hierarchy support
  - Status filtering (TODO, IN_PROGRESS, DONE)
  - Global exception handling
  - CORS configuration for frontend integration

### Frontend Implementation
- **Technology:** Standalone HTML/JavaScript with modern CSS
- **Features:**
  - User switching to test different permission levels
  - Real-time task operations
  - Status filtering
  - Manager team view
  - Responsive design with animations
  - Error handling with user feedback

### Testing
- Unit tests for UserService with Mockito
- Integration tests possible through API
- Manual testing script included

## 📊 Technical Specifications

### Entities
**User**
- ID, username, email, role (ADMIN/USER), managerId

**Task**
- ID, title, description, status, owner, timestamps

### API Endpoints
```
GET    /api/tasks              - Get all tasks (filtered by user permissions)
GET    /api/tasks/team         - Get manager's team tasks
GET    /api/tasks/{id}         - Get specific task
POST   /api/tasks              - Create new task
PUT    /api/tasks/{id}         - Update task
DELETE /api/tasks/{id}         - Delete task
```

### Permission System
- **ADMIN:** Can view/modify all tasks
- **USER:** Can only view/modify own tasks
- **Manager:** Can view team members' tasks (via /api/tasks/team)

## 🏗️ Architecture Decisions

### 1. Service Layer Split
- **UserService:** Handles all user-related operations
- **TaskService:** Handles all task-related operations
- **Benefit:** Single Responsibility Principle, easier testing and maintenance

### 2. H2 Database
- **Why:** Easy setup, no external dependencies
- **Alternative:** Can easily switch to PostgreSQL/MySQL

### 3. Manager Hierarchy
- Added `managerId` field to User entity
- Enables future features like:
  - View all team tasks
  - Task delegation
  - Team performance metrics

### 4. Standalone HTML UI
- **Why:** Works immediately without npm install
- **Alternative:** React app also included in `frontend/src/`

## 📈 Sample Data
The application initializes with:
- **4 Users:**
  - admin (ADMIN role)
  - manager (USER role, reports to admin)
  - john (USER role, reports to manager)
  - jane (USER role, reports to manager)

- **11 Tasks:** Distributed across all users with different statuses

## 🧪 Testing Examples

### Test Permission System
```bash
# As admin - see all tasks
curl http://localhost:8080/api/tasks -H "X-User-Id: 1"

# As john - see only john's tasks
curl http://localhost:8080/api/tasks -H "X-User-Id: 3"

# As manager - see team tasks
curl http://localhost:8080/api/tasks/team -H "X-User-Id: 2"
```

### Test CRUD Operations
```bash
# Create
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 2" \
  -d '{"title": "New Task", "status": "TODO"}'

# Update
curl -X PUT http://localhost:8080/api/tasks/1 \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 2" \
  -d '{"status": "DONE"}'

# Delete
curl -X DELETE http://localhost:8080/api/tasks/1 -H "X-User-Id: 2"
```

## 🔑 Key Features

1. **Role-Based Access Control**
   - Users can only see/modify their own tasks
   - Admins have full access
   - Permissions enforced at service layer

2. **Manager Hierarchy**
   - Manager can view all team members' tasks
   - Employee-manager relationships tracked
   - Foundation for team management features

3. **Clean Architecture**
   - Separated concerns (Controller, Service, Repository)
   - Dependency injection throughout
   - Easy to test and extend

4. **Comprehensive Documentation**
   - API documentation
   - Architecture diagrams
   - Setup instructions
   - Testing guidelines

## 📚 Documentation Files

- `README.md` - Main documentation with API details
- `QUICKSTART.md` - Quick start guide
- `SERVICE_REFACTORING.md` - Architecture explanation
- `ARCHITECTURE.md` - System design
- `CORS_FIX.md` - Frontend integration notes
- `HOW_TO_SHARE.md` - Guide for sharing the project

## 🚀 Running the Application

```bash
# 1. Start backend
./gradlew bootRun

# 2. Open frontend
# Simply open frontend/index.html in your browser
```

## 💪 Strengths

✅ Clean, maintainable code  
✅ Well-documented  
✅ Follows SOLID principles  
✅ Production-ready patterns  
✅ Easy to extend  
✅ Comprehensive error handling  
✅ Unit tests included  
✅ Beautiful, functional UI  

## 🔮 Possible Future Enhancements

- JWT-based authentication
- Task assignment to other users
- Task priorities and due dates
- Task comments/notes
- File attachments
- Email notifications
- Activity logs/audit trail
- Task categories/tags
- Search functionality
- Dashboard with statistics
- WebSocket for real-time updates

## 🎓 Technologies Used

- **Backend:** Java 17, Spring Boot 3.1.5, Spring Data JPA, H2 Database
- **Frontend:** HTML5, CSS3, Vanilla JavaScript
- **Testing:** JUnit 5, Mockito, AssertJ
- **Build Tool:** Gradle 8.5
- **Development:** Lombok for boilerplate reduction

## 📞 Questions to Expect

**"Why H2 instead of PostgreSQL?"**
- Easy setup for demo/interview
- No external dependencies
- Can easily switch to PostgreSQL by changing properties

**"Why split UserService and TaskService?"**
- Single Responsibility Principle
- Easier testing and maintenance
- Clear separation of concerns

**"How does the permission system work?"**
- Simulated via X-User-Id header
- Service layer checks user role and ownership
- ADMIN sees all, USER sees only own

**"Why standalone HTML instead of full React app?"**
- Works immediately without build process
- Demonstrates frontend skills
- React version also included for comparison

## ⏱️ Development Time

Estimated: 6-8 hours for a complete, production-ready implementation
- Backend: 3-4 hours
- Frontend: 2-3 hours  
- Testing: 1 hour
- Documentation: 1 hour

---

**Total:** Fully functional task manager with backend, frontend, tests, and documentation ready for review.


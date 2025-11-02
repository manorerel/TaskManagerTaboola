# Task Manager - Architecture Overview

## System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                        FRONTEND (UI)                        │
│                   HTML + JavaScript + CSS                   │
│                    Port: Browser/File                       │
├─────────────────────────────────────────────────────────────┤
│  Features:                                                  │
│  • User selection (admin, manager, john, jane)             │
│  • Create/Update/Delete tasks                              │
│  • Filter by status                                        │
│  • Manager team view                                       │
│  • Beautiful responsive design                             │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       │ HTTP Requests
                       │ (Fetch API)
                       │ Headers: X-User-Id
                       │
                       ↓
┌─────────────────────────────────────────────────────────────┐
│                    CORS Configuration                        │
│                 Allows Frontend Access                       │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       ↓
┌─────────────────────────────────────────────────────────────┐
│                  BACKEND (Spring Boot)                      │
│                        Port: 8080                           │
├─────────────────────────────────────────────────────────────┤
│  ┌───────────────────────────────────────────────────────┐ │
│  │            REST API (TaskController)                  │ │
│  │  • GET /api/tasks                                    │ │
│  │  • GET /api/tasks/team                               │ │
│  │  • GET /api/tasks/{id}                               │ │
│  │  • POST /api/tasks                                   │ │
│  │  • PUT /api/tasks/{id}                               │ │
│  │  • DELETE /api/tasks/{id}                            │ │
│  └─────────────────────┬─────────────────────────────────┘ │
│                        │                                    │
│                        ↓                                    │
│  ┌───────────────────────────────────────────────────────┐ │
│  │         Business Logic (TaskService)                  │ │
│  │  • Permission checks (canViewTask, canModifyTask)    │ │
│  │  • Task operations (CRUD)                            │ │
│  │  • Manager team task retrieval                       │ │
│  │  • Status filtering                                  │ │
│  └─────────────────────┬─────────────────────────────────┘ │
│                        │                                    │
│                        ↓                                    │
│  ┌───────────────────────────────────────────────────────┐ │
│  │    Repositories (Spring Data JPA)                     │ │
│  │  • TaskRepository (auto-implemented)                 │ │
│  │    - findByOwner()                                   │ │
│  │    - findByStatus()                                  │ │
│  │    - findByOwnerIn()                                 │ │
│  │  • UserRepository (auto-implemented)                 │ │
│  │    - findById()                                      │ │
│  │    - findByManagerId()                               │ │
│  └─────────────────────┬─────────────────────────────────┘ │
│                        │                                    │
│                        ↓                                    │
│  ┌───────────────────────────────────────────────────────┐ │
│  │           JPA/Hibernate (ORM)                         │ │
│  │  • Entity mapping                                     │ │
│  │  • Relationship management                            │ │
│  │  • SQL generation                                     │ │
│  └─────────────────────┬─────────────────────────────────┘ │
│                        │                                    │
└────────────────────────┼────────────────────────────────────┘
                         │
                         ↓
┌─────────────────────────────────────────────────────────────┐
│               H2 In-Memory Database                         │
│                   jdbc:h2:mem:taskdb                        │
├─────────────────────────────────────────────────────────────┤
│  Tables:                                                    │
│  • users (id, username, email, role, manager_id)           │
│  • tasks (id, title, description, status, owner_id, ...)   │
│                                                             │
│  Relationships:                                             │
│  • tasks.owner_id → users.id                               │
│  • users.manager_id → users.id                             │
└─────────────────────────────────────────────────────────────┘
```

## Data Flow

### 1. Create Task Flow
```
User (Frontend)
    │
    │ POST /api/tasks
    │ Body: {title, description, status}
    │ Header: X-User-Id: 2
    ↓
TaskController
    │ getUserById(2) → manager
    │
    ↓
TaskService.createTask()
    │ Create Task entity
    │ Set owner = manager
    │
    ↓
TaskRepository.save()
    │
    ↓
H2 Database
    │ INSERT INTO tasks ...
    │
    ↓
Response
    │ Task created with ID
    │
    ↓
Frontend updates UI
```

### 2. Get Tasks with Permissions
```
User (Frontend)
    │ Selected: john (ID: 3)
    │
    │ GET /api/tasks
    │ Header: X-User-Id: 3
    ↓
TaskController
    │ getUserById(3) → john (USER role)
    │
    ↓
TaskService.getAllTasksForUser()
    │ Check role: USER
    │ Apply permission filter
    │
    ↓
TaskRepository.findByOwner(john)
    │ SELECT * FROM tasks WHERE owner_id = 3
    │
    ↓
H2 Database
    │ Returns only john's tasks
    │
    ↓
Response
    │ JSON array of john's tasks only
    │
    ↓
Frontend displays tasks
```

### 3. Manager Team View
```
User (Frontend)
    │ Selected: manager (ID: 2)
    │ Checked: "Show team tasks"
    │
    │ GET /api/tasks/team
    │ Header: X-User-Id: 2
    ↓
TaskController.getTeamTasks()
    │
    ↓
TaskService.getTasksForManagerTeam()
    │ Find employees: findByManagerId(2)
    │   → Returns: [john, jane]
    │ Add manager to list: [john, jane, manager]
    │
    ↓
TaskRepository.findByOwnerIn([john, jane, manager])
    │ SELECT * FROM tasks 
    │ WHERE owner_id IN (2, 3, 4)
    │
    ↓
H2 Database
    │ Returns all team tasks
    │
    ↓
Response
    │ JSON array with all team tasks
    │
    ↓
Frontend displays team tasks
```

## Permission Matrix

```
┌──────────┬─────────────────┬─────────────────┬─────────────────┐
│   User   │   View Tasks    │  Create Tasks   │  Modify/Delete  │
├──────────┼─────────────────┼─────────────────┼─────────────────┤
│  admin   │  ALL tasks      │  ✅ Any user    │  ALL tasks      │
│ (ADMIN)  │                 │                 │                 │
├──────────┼─────────────────┼─────────────────┼─────────────────┤
│ manager  │  Own tasks      │  ✅ Own tasks   │  Own tasks      │
│ (USER)   │  + Team tasks*  │                 │                 │
├──────────┼─────────────────┼─────────────────┼─────────────────┤
│  john    │  Own tasks      │  ✅ Own tasks   │  Own tasks      │
│ (USER)   │  only           │                 │  only           │
├──────────┼─────────────────┼─────────────────┼─────────────────┤
│  jane    │  Own tasks      │  ✅ Own tasks   │  Own tasks      │
│ (USER)   │  only           │                 │  only           │
└──────────┴─────────────────┴─────────────────┴─────────────────┘

* Team tasks visible via /api/tasks/team endpoint
```

## Technology Stack

```
┌─────────────────────────────────────────────────────────────┐
│                        FRONTEND                             │
├─────────────────────────────────────────────────────────────┤
│  • HTML5                  • Fetch API                       │
│  • CSS3 (Grid, Flexbox)   • Vanilla JavaScript             │
│  • Responsive Design      • No build tools needed          │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                        BACKEND                              │
├─────────────────────────────────────────────────────────────┤
│  • Java 17                • Spring Data JPA                 │
│  • Spring Boot 3.1.5      • Lombok                          │
│  • Spring Web             • Hibernate                       │
│  • Bean Validation        • CORS Configuration              │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                        DATABASE                             │
├─────────────────────────────────────────────────────────────┤
│  • H2 In-Memory Database                                    │
│  • JPA/Hibernate ORM                                        │
│  • Automatic schema generation                              │
└─────────────────────────────────────────────────────────────┘
```

## Key Design Decisions

1. **Standalone HTML UI** - No npm/build required, works immediately
2. **H2 Database** - Fast development, no setup needed
3. **Spring Data JPA** - Repositories auto-implemented
4. **Lombok** - Reduces boilerplate code
5. **CORS Configuration** - Allows frontend-backend communication
6. **Permission in Service Layer** - Centralized business logic
7. **Header-based Auth** - Simple X-User-Id for demo purposes
8. **Manager Hierarchy** - Foreign key relationship in User table

This architecture ensures:
- ✅ Clean separation of concerns
- ✅ Easy to test and maintain
- ✅ Scalable design
- ✅ Modern best practices
- ✅ Quick setup and deployment


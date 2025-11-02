package org.example.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.dto.TaskCreateRequest;
import org.example.dto.TaskResponse;
import org.example.dto.TaskUpdateRequest;
import org.example.model.Task;
import org.example.model.User;
import org.example.service.TaskService;
import org.example.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;
    private final UserService userService;

    /**
     * Get all tasks (filtered by permissions and optional status filter)
     * Header: X-User-Id (required)
     * Query param: status (optional)
     */
    @GetMapping
    public ResponseEntity<List<TaskResponse>> getAllTasks(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(required = false) Task.Status status) {

        User user = getUserById(userId);
        List<Task> tasks = taskService.getAllTasksForUser(user, status);

        List<TaskResponse> response = tasks.stream()
                .map(TaskResponse::fromTask)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    /**
     * Get all tasks for manager's team (all employees who report to this manager)
     * Header: X-User-Id (required - must be the manager's ID)
     * Query param: status (optional)
     */
    @GetMapping("/team")
    public ResponseEntity<List<TaskResponse>> getTeamTasks(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(required = false) Task.Status status) {

        User manager = getUserById(userId);
        List<Task> tasks = taskService.getTasksForManagerTeam(manager, status);

        List<TaskResponse> response = tasks.stream()
                .map(TaskResponse::fromTask)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    /**
     * Get a specific task by ID
     * Header: X-User-Id (required)
     */
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {

        User user = getUserById(userId);
        Task task = taskService.getTaskById(id, user);

        return ResponseEntity.ok(TaskResponse.fromTask(task));
    }

    /**
     * Create a new task
     * Header: X-User-Id (required)
     */
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody TaskCreateRequest request) {

        User user = getUserById(userId);
        Task task = taskService.createTask(request, user);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(TaskResponse.fromTask(task));
    }

    /**
     * Update an existing task
     * Header: X-User-Id (required)
     */
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody TaskUpdateRequest request) {

        User user = getUserById(userId);
        Task task = taskService.updateTask(id, request, user);

        return ResponseEntity.ok(TaskResponse.fromTask(task));
    }

    /**
     * Delete a task
     * Header: X-User-Id (required)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {

        User user = getUserById(userId);
        taskService.deleteTask(id, user);

        return ResponseEntity.noContent().build();
    }

    private User getUserById(Long userId) {
        return userService.getUserById(userId);
    }
}


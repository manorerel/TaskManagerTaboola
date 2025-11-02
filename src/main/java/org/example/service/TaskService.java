package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.dto.TaskCreateRequest;
import org.example.dto.TaskUpdateRequest;
import org.example.model.Task;
import org.example.model.User;
import org.example.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserService userService;

    /**
     * Check if a user has permission to view a task
     * ADMIN can see all tasks, USER can only see their own tasks
     */
    public boolean canViewTask(User user, Task task) {
        return user.getRole() == User.Role.ADMIN || task.getOwner().getId().equals(user.getId());
    }

    /**
     * Check if a user has permission to modify/delete a task
     * ADMIN can modify all tasks, USER can only modify their own tasks
     */
    public boolean canModifyTask(User user, Task task) {
        return user.getRole() == User.Role.ADMIN || task.getOwner().getId().equals(user.getId());
    }

    /**
     * Get all tasks visible to the user
     * ADMIN sees all tasks, USER sees only their own tasks
     */
    public List<Task> getAllTasksForUser(User user, Task.Status statusFilter) {
        if (user.getRole() == User.Role.ADMIN) {
            // Admin sees all tasks
            if (statusFilter != null) {
                return taskRepository.findByStatus(statusFilter);
            }
            return taskRepository.findAll();
        } else {
            // Regular user sees only their own tasks
            if (statusFilter != null) {
                return taskRepository.findByOwnerAndStatus(user, statusFilter);
            }
            return taskRepository.findByOwner(user);
        }
    }

    /**
     * Get all tasks for a manager's team (all employees who report to this manager)
     * Includes the manager's own tasks as well
     */
    public List<Task> getTasksForManagerTeam(User manager, Task.Status statusFilter) {
        // Get all team members (employees + manager) using UserService
        List<User> teamMembers = userService.getTeamMembers(manager);

        // Get tasks for all team members
        if (statusFilter != null) {
            return taskRepository.findByOwnerInAndStatus(teamMembers, statusFilter);
        }
        return taskRepository.findByOwnerIn(teamMembers);
    }

    /**
     * Get a specific task if user has permission
     */
    public Task getTaskById(Long taskId, User user) {
        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        if (!canViewTask(user, task)) {
            throw new PermissionDeniedException("You don't have permission to view this task");
        }

        return task;
    }

    /**
     * Create a new task
     */
    @Transactional
    public Task createTask(TaskCreateRequest request, User owner) {
        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setOwner(owner);

        return taskRepository.save(task);
    }

    /**
     * Update a task if user has permission
     */
    @Transactional
    public Task updateTask(Long taskId, TaskUpdateRequest request, User user) {
        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        if (!canModifyTask(user, task)) {
            throw new PermissionDeniedException("You don't have permission to modify this task");
        }

        if (request.getTitle() != null) {
            task.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            task.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        }

        return taskRepository.save(task);
    }

    /**
     * Delete a task if user has permission
     */
    @Transactional
    public void deleteTask(Long taskId, User user) {
        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        if (!canModifyTask(user, task)) {
            throw new PermissionDeniedException("You don't have permission to delete this task");
        }

        taskRepository.delete(task);
    }

    // Custom exceptions
    public static class ResourceNotFoundException extends RuntimeException {
        public ResourceNotFoundException(String message) {
            super(message);
        }
    }

    public static class PermissionDeniedException extends RuntimeException {
        public PermissionDeniedException(String message) {
            super(message);
        }
    }
}


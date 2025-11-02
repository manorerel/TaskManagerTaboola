package org.example.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.model.Task;
import org.example.model.User;
import org.example.repository.TaskRepository;
import org.example.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            // Create an admin user
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@example.com");
            admin.setRole(User.Role.ADMIN);
            admin.setManagerId(null); // Admin has no manager
            userRepository.save(admin);
            log.info("Created admin user (ID: {})", admin.getId());

            // Create a manager user
            User manager = new User();
            manager.setUsername("manager");
            manager.setEmail("manager@example.com");
            manager.setRole(User.Role.USER);
            manager.setManagerId(admin.getId()); // Reports to admin
            userRepository.save(manager);
            log.info("Created manager user (ID: {})", manager.getId());

            // Create 2 regular users who report to the manager
            User john = new User();
            john.setUsername("john");
            john.setEmail("john@example.com");
            john.setRole(User.Role.USER);
            john.setManagerId(manager.getId()); // Reports to manager
            userRepository.save(john);
            log.info("Created user 'john' (ID: {}) reporting to manager (ID: {})", john.getId(), manager.getId());

            User jane = new User();
            jane.setUsername("jane");
            jane.setEmail("jane@example.com");
            jane.setRole(User.Role.USER);
            jane.setManagerId(manager.getId()); // Reports to manager
            userRepository.save(jane);
            log.info("Created user 'jane' (ID: {}) reporting to manager (ID: {})", jane.getId(), manager.getId());

            log.info("Database initialized with sample users and manager-employee relationships");
            log.info("Hierarchy: admin (ID: 1) -> manager (ID: 2) -> [john (ID: 3), jane (ID: 4)]");

            // Create sample tasks for the manager
            createTask("Review Q4 budget", "Analyze and approve the Q4 budget proposal", Task.Status.TODO, manager);
            createTask("Team meeting preparation", "Prepare agenda for weekly team sync", Task.Status.IN_PROGRESS, manager);
            createTask("Performance reviews", "Complete annual performance reviews for team", Task.Status.DONE, manager);

            // Create sample tasks for john
            createTask("Implement authentication", "Build JWT authentication for the API", Task.Status.IN_PROGRESS, john);
            createTask("Fix login bug", "Resolve issue with password reset flow", Task.Status.TODO, john);
            createTask("Update documentation", "Document new API endpoints", Task.Status.DONE, john);
            createTask("Code review", "Review pull requests from team members", Task.Status.TODO, john);

            // Create sample tasks for jane
            createTask("Database optimization", "Optimize slow queries in reports module", Task.Status.IN_PROGRESS, jane);
            createTask("Setup CI/CD pipeline", "Configure automated deployment pipeline", Task.Status.TODO, jane);
            createTask("Security audit", "Complete security review of user module", Task.Status.DONE, jane);
            createTask("Refactor user service", "Clean up legacy code in user service", Task.Status.IN_PROGRESS, jane);

            log.info("Created sample tasks for all users with different statuses");
        }
    }

    private void createTask(String title, String description, Task.Status status, User owner) {
        Task task = new Task();
        task.setTitle(title);
        task.setDescription(description);
        task.setStatus(status);
        task.setOwner(owner);
        taskRepository.save(task);
        log.info("Created task '{}' with status {} for user '{}'", title, status, owner.getUsername());
    }
}


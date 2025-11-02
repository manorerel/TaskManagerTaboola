package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.model.User;
import org.example.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    /**
     * Get a user by ID
     * @throws UserNotFoundException if user doesn't exist
     */
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
    }

    /**
     * Get a user by username
     * @throws UserNotFoundException if user doesn't exist
     */
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found with username: " + username));
    }

    /**
     * Get all employees who report to a manager
     */
    public List<User> getEmployeesByManagerId(Long managerId) {
        return userRepository.findByManagerId(managerId);
    }

    /**
     * Get all team members including the manager
     * Useful for getting all tasks in a team
     */
    public List<User> getTeamMembers(User manager) {
        List<User> employees = userRepository.findByManagerId(manager.getId());
        employees.add(manager); // Include the manager themselves
        return employees;
    }

    /**
     * Check if a user is an admin
     */
    public boolean isAdmin(User user) {
        return user.getRole() == User.Role.ADMIN;
    }

    /**
     * Check if a user is a manager (has employees)
     */
    public boolean isManager(User user) {
        return !userRepository.findByManagerId(user.getId()).isEmpty();
    }

    /**
     * Get all users (admin only)
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Custom exception
    public static class UserNotFoundException extends RuntimeException {
        public UserNotFoundException(String message) {
            super(message);
        }
    }
}


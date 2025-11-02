package org.example.service;

import org.example.model.User;
import org.example.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Tests")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User adminUser;
    private User managerUser;
    private User employeeUser1;
    private User employeeUser2;

    @BeforeEach
    void setUp() {
        // Setup admin user
        adminUser = new User();
        adminUser.setId(1L);
        adminUser.setUsername("admin");
        adminUser.setEmail("admin@example.com");
        adminUser.setRole(User.Role.ADMIN);
        adminUser.setManagerId(null);

        // Setup manager user
        managerUser = new User();
        managerUser.setId(2L);
        managerUser.setUsername("manager");
        managerUser.setEmail("manager@example.com");
        managerUser.setRole(User.Role.USER);
        managerUser.setManagerId(1L);

        // Setup employee users
        employeeUser1 = new User();
        employeeUser1.setId(3L);
        employeeUser1.setUsername("john");
        employeeUser1.setEmail("john@example.com");
        employeeUser1.setRole(User.Role.USER);
        employeeUser1.setManagerId(2L);

        employeeUser2 = new User();
        employeeUser2.setId(4L);
        employeeUser2.setUsername("jane");
        employeeUser2.setEmail("jane@example.com");
        employeeUser2.setRole(User.Role.USER);
        employeeUser2.setManagerId(2L);
    }

    @Test
    @DisplayName("Should get user by ID successfully")
    void shouldGetUserByIdSuccessfully() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(adminUser));

        // When
        User result = userService.getUserById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getUsername()).isEqualTo("admin");
        verify(userRepository).findById(1L);
    }

    @Test
    @DisplayName("Should throw exception when user not found by ID")
    void shouldThrowExceptionWhenUserNotFoundById() {
        // Given
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> userService.getUserById(999L))
                .isInstanceOf(UserService.UserNotFoundException.class)
                .hasMessageContaining("User not found with id: 999");
        verify(userRepository).findById(999L);
    }

    @Test
    @DisplayName("Should get user by username successfully")
    void shouldGetUserByUsernameSuccessfully() {
        // Given
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));

        // When
        User result = userService.getUserByUsername("admin");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("admin");
        assertThat(result.getRole()).isEqualTo(User.Role.ADMIN);
        verify(userRepository).findByUsername("admin");
    }

    @Test
    @DisplayName("Should throw exception when user not found by username")
    void shouldThrowExceptionWhenUserNotFoundByUsername() {
        // Given
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> userService.getUserByUsername("unknown"))
                .isInstanceOf(UserService.UserNotFoundException.class)
                .hasMessageContaining("User not found with username: unknown");
        verify(userRepository).findByUsername("unknown");
    }

    @Test
    @DisplayName("Should get employees by manager ID")
    void shouldGetEmployeesByManagerId() {
        // Given
        List<User> employees = Arrays.asList(employeeUser1, employeeUser2);
        when(userRepository.findByManagerId(2L)).thenReturn(employees);

        // When
        List<User> result = userService.getEmployeesByManagerId(2L);

        // Then
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(employeeUser1, employeeUser2);
        verify(userRepository).findByManagerId(2L);
    }

    @Test
    @DisplayName("Should return empty list when manager has no employees")
    void shouldReturnEmptyListWhenManagerHasNoEmployees() {
        // Given
        when(userRepository.findByManagerId(1L)).thenReturn(List.of());

        // When
        List<User> result = userService.getEmployeesByManagerId(1L);

        // Then
        assertThat(result).isEmpty();
        verify(userRepository).findByManagerId(1L);
    }

    @Test
    @DisplayName("Should get team members including manager")
    void shouldGetTeamMembersIncludingManager() {
        // Given
        List<User> employees = Arrays.asList(employeeUser1, employeeUser2);
        when(userRepository.findByManagerId(2L)).thenReturn(employees);

        // When
        List<User> result = userService.getTeamMembers(managerUser);

        // Then
        assertThat(result).hasSize(3);
        assertThat(result).contains(managerUser, employeeUser1, employeeUser2);
        verify(userRepository).findByManagerId(2L);
    }

    @Test
    @DisplayName("Should return only manager when they have no employees")
    void shouldReturnOnlyManagerWhenTheyHaveNoEmployees() {
        // Given
        when(userRepository.findByManagerId(2L)).thenReturn(List.of());

        // When
        List<User> result = userService.getTeamMembers(managerUser);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result).containsExactly(managerUser);
        verify(userRepository).findByManagerId(2L);
    }

    @Test
    @DisplayName("Should return true for admin user")
    void shouldReturnTrueForAdminUser() {
        // When
        boolean result = userService.isAdmin(adminUser);

        // Then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("Should return false for non-admin user")
    void shouldReturnFalseForNonAdminUser() {
        // When
        boolean result = userService.isAdmin(managerUser);

        // Then
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Should return true when user is a manager")
    void shouldReturnTrueWhenUserIsManager() {
        // Given
        List<User> employees = Arrays.asList(employeeUser1, employeeUser2);
        when(userRepository.findByManagerId(2L)).thenReturn(employees);

        // When
        boolean result = userService.isManager(managerUser);

        // Then
        assertThat(result).isTrue();
        verify(userRepository).findByManagerId(2L);
    }

    @Test
    @DisplayName("Should return false when user is not a manager")
    void shouldReturnFalseWhenUserIsNotManager() {
        // Given
        when(userRepository.findByManagerId(3L)).thenReturn(List.of());

        // When
        boolean result = userService.isManager(employeeUser1);

        // Then
        assertThat(result).isFalse();
        verify(userRepository).findByManagerId(3L);
    }

    @Test
    @DisplayName("Should get all users")
    void shouldGetAllUsers() {
        // Given
        List<User> allUsers = Arrays.asList(adminUser, managerUser, employeeUser1, employeeUser2);
        when(userRepository.findAll()).thenReturn(allUsers);

        // When
        List<User> result = userService.getAllUsers();

        // Then
        assertThat(result).hasSize(4);
        assertThat(result).containsExactly(adminUser, managerUser, employeeUser1, employeeUser2);
        verify(userRepository).findAll();
    }

    @Test
    @DisplayName("Should return empty list when no users exist")
    void shouldReturnEmptyListWhenNoUsersExist() {
        // Given
        when(userRepository.findAll()).thenReturn(List.of());

        // When
        List<User> result = userService.getAllUsers();

        // Then
        assertThat(result).isEmpty();
        verify(userRepository).findAll();
    }
}


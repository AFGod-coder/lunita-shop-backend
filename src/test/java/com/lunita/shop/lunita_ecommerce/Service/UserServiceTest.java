package com.lunita.shop.lunita_ecommerce.Service;

import com.lunita.shop.lunita_ecommerce.dto.User.UserRequest;
import com.lunita.shop.lunita_ecommerce.exceptions.PasswordPolicyException;
import com.lunita.shop.lunita_ecommerce.exceptions.ValidationException;
import com.lunita.shop.lunita_ecommerce.model.User;
import com.lunita.shop.lunita_ecommerce.repository.UserRepository;
import com.lunita.shop.lunita_ecommerce.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void getAllUsers_ShouldReturnPageOfUsers() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        User user = User.builder()
                .id(1L)
                .email("test@example.com")
                .fullName("Test User")
                .role(User.Role.CUSTOMER)
                .build();

        Page<User> expectedPage = new PageImpl<>(List.of(user));
        when(userRepository.findAll(pageable)).thenReturn(expectedPage);

        // Act
        Page<User> result = userService.getAllUsers(pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("test@example.com", result.getContent().get(0).getEmail());
        verify(userRepository, times(1)).findAll(pageable);
    }

    @Test
    void getUserById_WithExistingUser_ShouldReturnUser() {
        // Arrange
        Long userId = 1L;
        User user = User.builder()
                .id(userId)
                .email("test@example.com")
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act
        Optional<User> result = userService.getUserById(userId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(userId, result.get().getId());
        verify(userRepository, times(1)).findById(userId);
    }

    @Test
    void getUserById_WithNonExistentUser_ShouldReturnEmpty() {
        // Arrange
        Long userId = 999L;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act
        Optional<User> result = userService.getUserById(userId);

        // Assert
        assertFalse(result.isPresent());
        verify(userRepository, times(1)).findById(userId);
    }

    @Test
    void getUserByEmail_WithExistingUser_ShouldReturnUser() {
        // Arrange
        String email = "test@example.com";
        User user = User.builder()
                .id(1L)
                .email(email)
                .build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        // Act
        Optional<User> result = userService.getUserByEmail(email);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(email, result.get().getEmail());
        verify(userRepository, times(1)).findByEmail(email);
    }

    @Test
    void getUserByEmail_WithNonExistentUser_ShouldReturnEmpty() {
        // Arrange
        String email = "nonexistent@example.com";
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        // Act
        Optional<User> result = userService.getUserByEmail(email);

        // Assert
        assertFalse(result.isPresent());
        verify(userRepository, times(1)).findByEmail(email);
    }

    @Test
    void createUser_WithValidData_ShouldCreateAndReturnUser() {
        // Arrange
        UserRequest userRequest = new UserRequest(
                "test@example.com",
                "Test User",
                User.Role.CUSTOMER,
                "Password123"
        );

        User expectedUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .fullName("Test User")
                .role(User.Role.CUSTOMER)
                .password("encodedPassword")
                .build();

        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(expectedUser);

        // Act
        User result = userService.createUser(userRequest);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("test@example.com", result.getEmail());
        assertEquals("Test User", result.getFullName());
        assertEquals(User.Role.CUSTOMER, result.getRole());
        verify(userRepository, times(1)).existsByEmail("test@example.com");
        verify(passwordEncoder, times(1)).encode("Password123");
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void createUser_WithInvalidEmailFormat_ShouldThrowException() {
        // Arrange
        UserRequest userRequest = new UserRequest(
                "invalid-email",
                "Test User",
                User.Role.CUSTOMER,
                "Password123"
        );

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> userService.createUser(userRequest));

        assertEquals("Formato de email inválido", exception.getMessage());
        verify(userRepository, never()).existsByEmail(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void createUser_WithNullRole_ShouldThrowException() {
        // Arrange
        UserRequest userRequest = new UserRequest(
                "test@example.com",
                "Test User",
                null,
                "Password123"
        );

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> userService.createUser(userRequest));

        assertEquals("El rol es obligatorio", exception.getMessage());
        verify(userRepository, never()).existsByEmail(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void createUser_WithWeakPassword_ShouldThrowException() {
        // Arrange
        UserRequest userRequest = new UserRequest(
                "test@example.com",
                "Test User",
                User.Role.CUSTOMER,
                "weak"
        );

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> userService.createUser(userRequest));

        assertEquals("La contraseña debe contener al menos una mayúscula, una minúscula y un número", exception.getMessage());
        verify(userRepository, never()).existsByEmail(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void createUser_WithExistingEmail_ShouldThrowException() {
        // Arrange
        UserRequest userRequest = new UserRequest(
                "existing@example.com",
                "Test User",
                User.Role.CUSTOMER,
                "Password123"
        );

        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> userService.createUser(userRequest));

        assertEquals("El email ya está registrado", exception.getMessage());
        verify(userRepository, times(1)).existsByEmail("existing@example.com");
        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUser_WithValidData_ShouldUpdateAndReturnUser() {
        // Arrange
        Long userId = 1L;
        User existingUser = User.builder()
                .id(userId)
                .email("old@example.com")
                .fullName("Old Name")
                .role(User.Role.CUSTOMER)
                .password("oldEncodedPassword")
                .build();

        UserRequest userRequest = new UserRequest(
                "new@example.com",
                "New Name",
                User.Role.ADMIN,
                "NewPassword123"
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(passwordEncoder.encode("NewPassword123")).thenReturn("newEncodedPassword");
        when(userRepository.save(existingUser)).thenReturn(existingUser);

        // Act
        User result = userService.updateUser(userId, userRequest);

        // Assert
        assertNotNull(result);
        assertEquals("new@example.com", result.getEmail());
        assertEquals("New Name", result.getFullName());
        assertEquals(User.Role.ADMIN, result.getRole());
        assertEquals("newEncodedPassword", result.getPassword());
        verify(userRepository, times(1)).findById(userId);
        verify(userRepository, times(1)).existsByEmail("new@example.com");
        verify(passwordEncoder, times(1)).encode("NewPassword123");
        verify(userRepository, times(1)).save(existingUser);
    }

    @Test
    void updateUser_WithSameEmail_ShouldUpdateWithoutEmailCheck() {
        // Arrange
        Long userId = 1L;
        User existingUser = User.builder()
                .id(userId)
                .email("same@example.com")
                .fullName("Old Name")
                .role(User.Role.CUSTOMER)
                .build();

        UserRequest userRequest = new UserRequest(
                "same@example.com", // Mismo email
                "New Name",
                User.Role.ADMIN,
                null // Sin nueva contraseña
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(existingUser)).thenReturn(existingUser);

        // Act
        User result = userService.updateUser(userId, userRequest);

        // Assert
        assertNotNull(result);
        assertEquals("same@example.com", result.getEmail());
        assertEquals("New Name", result.getFullName());
        assertEquals(User.Role.ADMIN, result.getRole());
        verify(userRepository, times(1)).findById(userId);
        verify(userRepository, never()).existsByEmail(any()); // No debería verificar email
        verify(passwordEncoder, never()).encode(any()); // No debería codificar password
        verify(userRepository, times(1)).save(existingUser);
    }

    @Test
    void updateUser_WithNewEmailThatExists_ShouldThrowException() {
        // Arrange
        Long userId = 1L;
        User existingUser = User.builder()
                .id(userId)
                .email("old@example.com")
                .build();

        UserRequest userRequest = new UserRequest(
                "existing@example.com", // Email que ya existe
                "Test User",
                User.Role.CUSTOMER,
                null
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> userService.updateUser(userId, userRequest));

        assertEquals("El email ya está registrado", exception.getMessage());
        verify(userRepository, times(1)).findById(userId);
        verify(userRepository, times(1)).existsByEmail("existing@example.com");
        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUser_WithInvalidEmailFormat_ShouldThrowException() {
        // Arrange
        Long userId = 1L;
        User existingUser = User.builder()
                .id(userId)
                .email("old@example.com")
                .build();

        UserRequest userRequest = new UserRequest(
                "invalid-email",
                "Test User",
                User.Role.CUSTOMER,
                null
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> userService.updateUser(userId, userRequest));

        assertEquals("Formato de email inválido", exception.getMessage());
        verify(userRepository, times(1)).findById(userId);
        verify(userRepository, never()).existsByEmail(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUser_WithWeakNewPassword_ShouldThrowException() {
        // Arrange
        Long userId = 1L;
        User existingUser = User.builder()
                .id(userId)
                .email("test@example.com")
                .build();

        UserRequest userRequest = new UserRequest(
                "test@example.com",
                "Test User",
                User.Role.CUSTOMER,
                "weak" // Contraseña débil
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> userService.updateUser(userId, userRequest));

        assertEquals("La contraseña debe contener al menos una mayúscula, una minúscula y un número", exception.getMessage());
        verify(userRepository, times(1)).findById(userId);
        verify(userRepository, never()).existsByEmail(any());
        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUser_WithNullPassword_ShouldNotUpdatePassword() {
        // Arrange
        Long userId = 1L;
        User existingUser = User.builder()
                .id(userId)
                .email("test@example.com")
                .password("oldEncodedPassword")
                .build();

        UserRequest userRequest = new UserRequest(
                "test@example.com",
                "New Name",
                User.Role.ADMIN,
                null // Sin nueva contraseña
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(existingUser)).thenReturn(existingUser);

        // Act
        User result = userService.updateUser(userId, userRequest);

        // Assert
        assertNotNull(result);
        assertEquals("oldEncodedPassword", result.getPassword()); // Password no debería cambiar
        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, times(1)).save(existingUser);
    }

    @Test
    void updateUser_WithEmptyPassword_ShouldNotUpdatePassword() {
        // Arrange
        Long userId = 1L;
        User existingUser = User.builder()
                .id(userId)
                .email("test@example.com")
                .password("oldEncodedPassword")
                .build();

        UserRequest userRequest = new UserRequest(
                "test@example.com",
                "New Name",
                User.Role.ADMIN,
                "" // Password vacío
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(existingUser)).thenReturn(existingUser);

        // Act
        User result = userService.updateUser(userId, userRequest);

        // Assert
        assertNotNull(result);
        assertEquals("oldEncodedPassword", result.getPassword()); // Password no debería cambiar
        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, times(1)).save(existingUser);
    }

    @Test
    void deleteUser_WithExistingUser_ShouldDeleteUser() {
        // Arrange
        Long userId = 1L;
        User user = User.builder()
                .id(userId)
                .email("test@example.com")
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        doNothing().when(userRepository).delete(user);

        // Act
        userService.deleteUser(userId);

        // Assert
        verify(userRepository, times(1)).findById(userId);
        verify(userRepository, times(1)).delete(user);
    }

    @Test
    void deleteUser_WithNonExistentUser_ShouldThrowException() {
        // Arrange
        Long userId = 999L;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> userService.deleteUser(userId));

        assertEquals("Usuario no encontrado", exception.getMessage());
        verify(userRepository, times(1)).findById(userId);
        verify(userRepository, never()).delete(any());
    }

    @Test
    void countUsersByRole_ShouldReturnCount() {
        // Arrange
        User.Role role = User.Role.CUSTOMER;
        when(userRepository.countByRole(role)).thenReturn(50L);

        // Act
        long result = userService.countUsersByRole(role);

        // Assert
        assertEquals(50L, result);
        verify(userRepository, times(1)).countByRole(role);
    }

    @Test
    void searchUsers_ShouldReturnMatchingUsers() {
        // Arrange
        String query = "test";
        Pageable pageable = PageRequest.of(0, 10);

        User user = User.builder()
                .id(1L)
                .email("test@example.com")
                .fullName("Test User")
                .build();

        Page<User> expectedPage = new PageImpl<>(List.of(user));

        when(userRepository.findByEmailContainingOrFullNameContaining(query, query, pageable))
                .thenReturn(expectedPage);

        // Act
        Page<User> result = userService.searchUsers(query, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("test@example.com", result.getContent().get(0).getEmail());
        verify(userRepository, times(1)).findByEmailContainingOrFullNameContaining(query, query, pageable);
    }

    @Test
    void getUsersByRole_ShouldReturnUsersWithRole() {
        // Arrange
        User.Role role = User.Role.ADMIN;
        Pageable pageable = PageRequest.of(0, 10);

        User user = User.builder()
                .id(1L)
                .email("admin@example.com")
                .role(User.Role.ADMIN)
                .build();

        Page<User> expectedPage = new PageImpl<>(List.of(user));

        when(userRepository.findByRole(role, pageable)).thenReturn(expectedPage);

        // Act
        Page<User> result = userService.getUsersByRole(role, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(User.Role.ADMIN, result.getContent().get(0).getRole());
        verify(userRepository, times(1)).findByRole(role, pageable);
    }

    @Test
    void createUser_ShouldTrimAndLowerCaseEmail() {
        // Arrange
        UserRequest userRequest = new UserRequest(
                "  Test@Example.COM  ", // Con espacios y mayúsculas
                "Test User",
                User.Role.CUSTOMER,
                "Password123"
        );

        User expectedUser = User.builder()
                .id(1L)
                .email("test@example.com") // Debería estar en minúsculas y sin espacios
                .fullName("Test User")
                .role(User.Role.CUSTOMER)
                .password("encodedPassword")
                .build();

        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(expectedUser);

        // Act
        User result = userService.createUser(userRequest);

        // Assert
        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail()); // Verificar que se normalizó
        verify(userRepository, times(1)).existsByEmail("test@example.com");
    }

    @Test
    void createUser_ShouldTrimFullName() {
        // Arrange
        UserRequest userRequest = new UserRequest(
                "test@example.com",
                "  Test User  ", // Con espacios
                User.Role.CUSTOMER,
                "Password123"
        );

        User expectedUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .fullName("Test User") // Debería estar sin espacios
                .role(User.Role.CUSTOMER)
                .password("encodedPassword")
                .build();

        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(expectedUser);

        // Act
        User result = userService.createUser(userRequest);

        // Assert
        assertNotNull(result);
        assertEquals("Test User", result.getFullName()); // Verificar que se recortó
        verify(userRepository, times(1)).existsByEmail("test@example.com");
    }
}
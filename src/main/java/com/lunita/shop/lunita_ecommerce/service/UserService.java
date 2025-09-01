package com.lunita.shop.lunita_ecommerce.service;

import com.lunita.shop.lunita_ecommerce.dto.User.UserRequest;
import com.lunita.shop.lunita_ecommerce.exceptions.EmailAlreadyExistsException;
import com.lunita.shop.lunita_ecommerce.exceptions.PasswordPolicyException;
import com.lunita.shop.lunita_ecommerce.exceptions.ResourceNotFoundException;
import com.lunita.shop.lunita_ecommerce.exceptions.UserOperationException;
import com.lunita.shop.lunita_ecommerce.exceptions.ValidationException;
import com.lunita.shop.lunita_ecommerce.model.User;
import com.lunita.shop.lunita_ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public User getUserByIdOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", id));
    }

    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User getUserByEmailOrThrow(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", email));
    }

    public User createUser(UserRequest userRequest) {
        String normalizedEmail = userRequest.email().toLowerCase().trim();
        String normalizedFullName = userRequest.fullName().trim();

        validateEmailFormat(normalizedEmail);

        validateRole(userRequest.role());

        validateEmailUniqueness(normalizedEmail);

        validatePasswordStrength(userRequest.password());

        User user = User.builder()
                .email(normalizedEmail)
                .fullName(normalizedFullName)
                .role(userRequest.role())
                .password(passwordEncoder.encode(userRequest.password()))
                .build();

        return userRepository.save(user);
    }

    public User updateUser(Long id, UserRequest userRequest) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", id));

        String normalizedEmail = userRequest.email().toLowerCase().trim();
        String normalizedFullName = userRequest.fullName().trim();

        validateEmailFormat(normalizedEmail);

        validateEmailUniquenessForUpdate(user.getEmail(), normalizedEmail);

        user.setEmail(normalizedEmail);
        user.setFullName(normalizedFullName);
        user.setRole(userRequest.role());

        updatePasswordIfProvided(user, userRequest.password());

        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", id));

        validateNotLastAdmin(user);

        userRepository.delete(user);
    }

    public long countUsersByRole(User.Role role) {
        return userRepository.countByRole(role);
    }

    public Page<User> searchUsers(String query, Pageable pageable) {
        if (query == null || query.trim().isEmpty()) {
            throw new ValidationException("query", "El término de búsqueda no puede estar vacío");
        }

        return userRepository.findByEmailContainingOrFullNameContaining(query, query, pageable);
    }

    public Page<User> getUsersByRole(User.Role role, Pageable pageable) {
        return userRepository.findByRole(role, pageable);
    }

    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = getUserByIdOrThrow(userId);

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new SecurityException("La contraseña actual es incorrecta");
        }

        validatePasswordStrength(newPassword);

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public void resetPassword(String email, String newPassword) {
        User user = getUserByEmailOrThrow(email);

        validatePasswordStrength(newPassword);

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    private void validateEmailFormat(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        if (!Pattern.compile(emailRegex).matcher(email).matches()) {
            throw new ValidationException("email", "Formato de email inválido");
        }
    }

    private void validateRole(User.Role role) {
        if (role == null) {
            throw new ValidationException("role", "El rol es obligatorio");
        }
    }

    private void validateEmailUniqueness(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(email);
        }
    }

    private void validateEmailUniquenessForUpdate(String currentEmail, String newEmail) {
        if (!currentEmail.equals(newEmail) && userRepository.existsByEmail(newEmail)) {
            throw new EmailAlreadyExistsException(newEmail);
        }
    }

    private void validatePasswordStrength(String password) {
        if (password == null) {
            throw new ValidationException("password", "La contraseña es obligatoria");
        }

        if (password.length() < 6) {
            throw new PasswordPolicyException("longitud mínima", "La contraseña debe tener al menos 6 caracteres");
        }

        if (!password.matches(".*[a-z].*")) {
            throw new PasswordPolicyException("letra minúscula", "La contraseña debe contener al menos una letra minúscula");
        }

        if (!password.matches(".*[A-Z].*")) {
            throw new PasswordPolicyException("letra mayúscula", "La contraseña debe contener al menos una letra mayúscula");
        }

        if (!password.matches(".*\\d.*")) {
            throw new PasswordPolicyException("número", "La contraseña debe contener al menos un número");
        }
    }

    private void updatePasswordIfProvided(User user, String newPassword) {
        if (newPassword != null && !newPassword.trim().isEmpty()) {
            validatePasswordStrength(newPassword);
            user.setPassword(passwordEncoder.encode(newPassword.trim()));
        }
    }

    private void validateNotLastAdmin(User userToDelete) {
        if (userToDelete.getRole() == User.Role.ADMIN) {
            long adminCount = userRepository.countByRole(User.Role.ADMIN);
            if (adminCount <= 1) {
                throw new UserOperationException("eliminar", "No se puede eliminar el último administrador");
            }
        }
    }

    public boolean isEmailAvailable(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException("email", "El email no puede estar vacío");
        }

        String normalizedEmail = email.toLowerCase().trim();
        validateEmailFormat(normalizedEmail);

        return !userRepository.existsByEmail(normalizedEmail);
    }

}
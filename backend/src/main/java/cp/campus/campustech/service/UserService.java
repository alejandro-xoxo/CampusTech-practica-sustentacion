package cp.campus.campustech.service;

import cp.campus.campustech.dto.CreateUserRequest;
import cp.campus.campustech.dto.UserResponse;
import cp.campus.campustech.exception.BusinessRuleException;
import cp.campus.campustech.exception.ResourceNotFoundException;
import cp.campus.campustech.model.Role;
import cp.campus.campustech.model.User;
import cp.campus.campustech.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class UserService {
    private static final String DUPLICATE_EMAIL_MESSAGE = "Ya existe un usuario registrado con ese correo electrónico.";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Emails are stored trimmed and in lowercase so "Ana@Mail.com" and "ana@mail.com" are the same account.
     */
    public static String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new BusinessRuleException(DUPLICATE_EMAIL_MESSAGE);
        }

        User user = new User(request.name(), email, passwordEncoder.encode(request.password()), request.role());
        try {
            return UserResponse.from(userRepository.saveAndFlush(user));
        } catch (DataIntegrityViolationException exception) {
            // Two simultaneous requests with the same email: the unique constraint keeps only one.
            throw new BusinessRuleException(DUPLICATE_EMAIL_MESSAGE);
        }
    }

    // EJERCICIO 15: cambiar el rol de un usuario.
    // El ADMIN no puede cambiar su propio rol: si se quita el ADMIN, se queda sin acceso.
    @Transactional
    public UserResponse changeRole(Long id, Role newRole, String adminEmail) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe un usuario con id: " + id));
        if (user.getEmail().equals(adminEmail)) {
            throw new BusinessRuleException("No puedes cambiar tu propio rol.");
        }
        // No hace falta save: dentro de @Transactional, JPA guarda el cambio al terminar.
        user.setRole(newRole);
        return UserResponse.from(user);
    }
}

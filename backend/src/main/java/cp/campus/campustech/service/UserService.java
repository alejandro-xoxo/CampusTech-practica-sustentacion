package cp.campus.campustech.service;

import cp.campus.campustech.dto.CreateUserRequest;
import cp.campus.campustech.dto.UserResponse;
import cp.campus.campustech.exception.BusinessRuleException;
import cp.campus.campustech.exception.ResourceNotFoundException;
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

    // EJERCICIO 6: mi perfil. El correo llega del token, no de la URL.
    @Transactional(readOnly = true)
    public UserResponse findByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(UserResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el usuario de la sesión."));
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
}

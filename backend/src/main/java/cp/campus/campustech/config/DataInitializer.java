package cp.campus.campustech.config;

import cp.campus.campustech.model.Role;
import cp.campus.campustech.model.User;
import cp.campus.campustech.repository.UserRepository;
import cp.campus.campustech.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Creates the first ADMIN on startup when the database has none, so the platform can be used
 * without inserting users by hand.
 */
@Configuration
public class DataInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    public CommandLineRunner createInitialAdmin(UserRepository userRepository, PasswordEncoder passwordEncoder,
                                               @Value("${app.admin.name}") String adminName,
                                               @Value("${app.admin.email}") String adminEmail,
                                               @Value("${app.admin.password}") String adminPassword) {
        return args -> {
            if (userRepository.existsByRole(Role.ADMIN)) {
                return;
            }
            String email = UserService.normalizeEmail(adminEmail);
            if (userRepository.existsByEmail(email)) {
                LOGGER.warn("No ADMIN exists and {} already belongs to another user: initial ADMIN not created.", email);
                return;
            }
            userRepository.save(new User(adminName, email, passwordEncoder.encode(adminPassword), Role.ADMIN));
            LOGGER.info("Initial ADMIN created: {}", email);
        };
    }
}

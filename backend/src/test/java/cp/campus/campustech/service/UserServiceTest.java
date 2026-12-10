package cp.campus.campustech.service;

import cp.campus.campustech.dto.CreateUserRequest;
import cp.campus.campustech.dto.UserResponse;
import cp.campus.campustech.exception.BusinessRuleException;
import cp.campus.campustech.model.Role;
import cp.campus.campustech.model.User;
import cp.campus.campustech.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceTest {
    private final UserRepository userRepository = mock(UserRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final UserService userService = new UserService(userRepository, passwordEncoder);

    @Test
    void createsUserWithNormalizedEmailAndEncodedPassword() {
        when(passwordEncoder.encode("Secreta123")).thenReturn("encoded");
        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(call -> call.getArgument(0));

        UserResponse response = userService.createUser(
                new CreateUserRequest(" Ana ", " Ana@Mail.COM ", "Secreta123", Role.USER));

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getName()).isEqualTo("Ana");
        assertThat(saved.getValue().getEmail()).isEqualTo("ana@mail.com");
        assertThat(saved.getValue().getPasswordHash()).isEqualTo("encoded");
        assertThat(response.role()).isEqualTo(Role.USER);
    }

    @Test
    void rejectsAnEmailThatIsAlreadyRegistered() {
        when(userRepository.existsByEmail("ana@mail.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(
                new CreateUserRequest("Ana", "ANA@mail.com", "Secreta123", Role.USER)))
                .isInstanceOf(BusinessRuleException.class);
        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void simultaneousDuplicateBecomesABusinessConflict() {
        when(passwordEncoder.encode(any())).thenReturn("encoded");
        when(userRepository.saveAndFlush(any(User.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate key"));

        assertThatThrownBy(() -> userService.createUser(
                new CreateUserRequest("Ana", "ana@mail.com", "Secreta123", Role.USER)))
                .isInstanceOf(BusinessRuleException.class);
    }
}

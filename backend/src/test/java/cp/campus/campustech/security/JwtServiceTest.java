package cp.campus.campustech.security;

import cp.campus.campustech.model.Role;
import cp.campus.campustech.model.User;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {
    private static final String SECRET = "test-secret-with-at-least-32-characters!";
    private final User user = new User("Ana", "ana@mail.com", "hash", Role.USER);

    @Test
    void generatedTokenContainsTheUserEmail() {
        JwtService jwtService = new JwtService(SECRET, 60);

        String token = jwtService.generateToken(user);

        assertThat(jwtService.extractEmail(token)).contains("ana@mail.com");
    }

    @Test
    void tamperedTokenIsRejected() {
        JwtService jwtService = new JwtService(SECRET, 60);
        String token = jwtService.generateToken(user);
        String tampered = token.substring(0, token.length() - 2) + (token.endsWith("A") ? "BB" : "AA");

        assertThat(jwtService.extractEmail(tampered)).isEmpty();
        assertThat(jwtService.extractEmail("not-a-jwt")).isEmpty();
    }

    @Test
    void tokenSignedWithAnotherSecretIsRejected() {
        String token = new JwtService("another-secret-with-at-least-32-chars!!", 60).generateToken(user);

        assertThat(new JwtService(SECRET, 60).extractEmail(token)).isEmpty();
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService jwtService = new JwtService(SECRET, -1);

        assertThat(jwtService.extractEmail(jwtService.generateToken(user))).isEmpty();
    }

    @Test
    void shortSecretStopsTheApplication() {
        assertThatThrownBy(() -> new JwtService("too-short", 60))
                .isInstanceOf(IllegalStateException.class);
    }
}

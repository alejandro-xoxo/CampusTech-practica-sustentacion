package cp.campus.campustech.dto;

import cp.campus.campustech.model.Role;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class CreateUserRequestValidationTest {
    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void createValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        factory.close();
    }

    private Set<String> invalidFields(CreateUserRequest request) {
        return validator.validate(request).stream()
                .map(ConstraintViolation::getPropertyPath)
                .map(Object::toString)
                .collect(java.util.stream.Collectors.toSet());
    }

    @Test
    void acceptsAValidRequestWithSpacesAroundTheEmail() {
        assertThat(invalidFields(new CreateUserRequest("Ana", " ana@mail.com ", "Secreta123", Role.USER))).isEmpty();
    }

    @Test
    void acceptsA72BytePassword() {
        assertThat(invalidFields(new CreateUserRequest("Ana", "ana@mail.com", "a".repeat(72), Role.USER))).isEmpty();
    }

    @Test
    void rejectsAPasswordOver72BytesEvenWithFewerCharacters() {
        // 40 characters, 80 bytes: BCrypt would fail with a 500 if this reached the encoder.
        CreateUserRequest request = new CreateUserRequest("Ana", "ana@mail.com", "ñ".repeat(40), Role.USER);

        assertThat(invalidFields(request)).containsExactly("password");
    }

    @Test
    void rejectsMissingAndMalformedFields() {
        assertThat(invalidFields(new CreateUserRequest(" ", "no-email", "123", null)))
                .containsExactlyInAnyOrder("name", "email", "password", "role");
    }
}

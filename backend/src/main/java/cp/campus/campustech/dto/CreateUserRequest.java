package cp.campus.campustech.dto;

import cp.campus.campustech.model.Role;
import cp.campus.campustech.validation.MaxBytes;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Email @Size(max = 254) String email,
        // BCrypt only accepts up to 72 bytes, so the limit is checked in bytes as well as characters.
        @NotBlank @Size(min = 8, max = 72) @MaxBytes(72) String password,
        @NotNull Role role
) {
    public CreateUserRequest {
        // Trim before validation so " ana@mail.com " is accepted as a valid email.
        name = name == null ? null : name.trim();
        email = email == null ? null : email.trim();
    }
}

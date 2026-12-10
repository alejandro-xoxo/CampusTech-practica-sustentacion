package cp.campus.campustech.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password
) {
    public LoginRequest {
        // Trim before validation so " ana@mail.com " is accepted as a valid email.
        email = email == null ? null : email.trim();
    }
}

package cp.campus.campustech.dto;

import cp.campus.campustech.validation.MaxBytes;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// EJERCICIO 14: las mismas reglas de contraseña que CreateUserRequest (BCrypt acepta hasta 72 bytes).
public record ChangePasswordRequest(
        @NotBlank String currentPassword,
        @NotBlank @Size(min = 8, max = 72) @MaxBytes(72) String newPassword
) {
}

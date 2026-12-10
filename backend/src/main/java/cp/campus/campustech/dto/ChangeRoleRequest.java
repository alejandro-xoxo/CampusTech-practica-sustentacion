package cp.campus.campustech.dto;

import cp.campus.campustech.model.Role;
import jakarta.validation.constraints.NotNull;

// EJERCICIO 15: el cuerpo de PATCH /api/users/{id}/role. Si falta el rol o no es ADMIN ni USER, da 400.
public record ChangeRoleRequest(@NotNull Role role) {
}

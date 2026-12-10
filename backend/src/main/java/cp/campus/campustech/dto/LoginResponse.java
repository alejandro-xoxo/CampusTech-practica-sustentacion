package cp.campus.campustech.dto;

import cp.campus.campustech.model.Role;

public record LoginResponse(
        String token,
        String tokenType,
        String email,
        String name,
        Role role
) {
}

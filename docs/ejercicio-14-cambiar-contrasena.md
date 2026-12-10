# Ejercicio 14: Cambiar mi contraseña

**Tipo:** Ruta nueva que modifica datos, con DTO nuevo · **Nivel:** Difícil · **Etiqueta en el repo:** `ejercicio-14`

> Esta solución parte **solo del código del equipo** (etiqueta `base`). No usa nada de los otros ejercicios: aquí es la única función nueva.

## Qué te piden

> «Cada usuario debe poder cambiar su contraseña, escribiendo primero la actual.»

| Ruta | Quién puede | Respuestas |
|---|---|---|
| `PATCH /api/users/me/password` | ADMIN y USER | 204, 400, 401, 409 |

## La idea en una frase

El usuario sale del token. BCrypt no se descifra: se usa matches para comparar la contraseña actual con el hash, y encode para guardar la nueva.

## Cómo funciona, paso a paso

1. Swagger llama a PATCH /api/users/me/password con el token y {"currentPassword": "...", "newPassword": "..."}.
2. SecurityConfig deja pasar a ADMIN y USER.
3. @Valid revisa la nueva contraseña: de 8 a 72 caracteres y máximo 72 bytes. Si no cumple, 400.
4. El controller saca el correo del token con Authentication y llama al service.
5. El service busca al usuario y compara la contraseña actual con matches. Si no coincide, 409.
6. Cifra la nueva con encode y la pone en el usuario. Al terminar @Transactional, JPA guarda el cambio solo.
7. Se responde 204.

## Archivos que tocas, en este orden

| Orden | Archivo | |
|---|---|---|
| 1 | `dto/ChangePasswordRequest.java` | Archivo nuevo |
| 2 | `model/User.java` | Se modifica |
| 3 | `service/UserService.java` | Se modifica |
| 4 | `controller/UserController.java` | Se modifica |
| 5 | `config/SecurityConfig.java` | Se modifica |

## El código, archivo por archivo

### 1. ChangePasswordRequest.java

Ruta: `dto/ChangePasswordRequest.java`

Archivo nuevo. Un record con las mismas validaciones que CreateUserRequest, incluido el límite de 72 bytes de BCrypt.

```java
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
```

### 2. User.java

Ruta: `model/User.java`

La entidad no tenía forma de cambiar la contraseña. El setter recibe el hash ya cifrado, nunca la contraseña real.

```java
    // EJERCICIO 14: para cambiar la contraseña. Siempre recibe el hash, nunca la contraseña real.
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
```

### 3. UserService.java

Ruta: `service/UserService.java`

matches compara sin descifrar. No hace falta save: dentro de @Transactional, JPA detecta que la entidad cambió y la guarda al terminar. Hay que importar el DTO nuevo y ResourceNotFoundException.

```java
import cp.campus.campustech.dto.ChangePasswordRequest;
import cp.campus.campustech.exception.ResourceNotFoundException;

    // EJERCICIO 14: cambiar mi contraseña.
    // matches compara lo que escribió el usuario con el hash guardado (BCrypt no se descifra).
    // No hace falta save: dentro de @Transactional, JPA guarda solo los cambios de la entidad.
    @Transactional
    public void changePassword(String email, ChangePasswordRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el usuario de la sesión."));
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BusinessRuleException("La contraseña actual no es correcta.");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
    }
```

### 4. UserController.java

Ruta: `controller/UserController.java`

PATCH porque cambia solo una parte del usuario. @Valid activa las validaciones del DTO y Authentication da el correo del token. Hay que importar el DTO, PatchMapping y Authentication.

```java
import cp.campus.campustech.dto.ChangePasswordRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PatchMapping;

    // EJERCICIO 14: cambiar mi contraseña. PATCH /api/users/me/password, ADMIN y USER, 204.
    // El token sigue sirviendo hasta que venza: el servidor es STATELESS y no guarda sesiones.
    @PatchMapping("/me/password")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @Operation(summary = "Change my password",
            description = "Checks the current password and stores the new one encrypted with BCrypt.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Password changed"),
            @ApiResponse(responseCode = "400", description = "Invalid new password",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "The current password is wrong",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request,
                                               Authentication authentication) {
        userService.changePassword(authentication.getName(), request);
        return ResponseEntity.noContent().build();
    }
```

### 5. SecurityConfig.java

Ruta: `config/SecurityConfig.java`

La regla para cualquier rol con sesión.

```java
                        // EJERCICIO 14: cambiar mi contraseña, cualquier rol.
                        .requestMatchers(HttpMethod.PATCH, "/api/users/me/password").hasAnyRole("ADMIN", "USER")
```

## Cómo probarlo en Swagger

Abre `http://localhost:8080/swagger-ui.html`, haz login en `POST /api/auth/login`, copia el token y pégalo en **Authorize**. Luego prueba cada caso:

| Haz esto | Debe salir |
|---|---|
| Contraseña actual correcta y nueva válida | 204, y el login con la nueva funciona |
| Contraseña actual incorrecta | 409 «La contraseña actual no es correcta.» |
| Nueva de 5 caracteres | 400 |
| Sin token | 401 |

## Preguntas que te pueden hacer

| Pregunta | Respuesta |
|---|---|
| ¿Cómo compara si BCrypt no se descifra? | matches cifra lo que escribió el usuario con la misma sal y lo compara con el hash guardado. |
| ¿Por qué no llamaste a save? | Dentro de @Transactional, JPA guarda solo los cambios de la entidad al terminar. |
| ¿El token viejo sigue sirviendo? | Sí, hasta que venza. El servidor es STATELESS y no guarda sesiones para cerrarlas. |
| ¿Por qué PATCH y no PUT? | Se cambia solo una parte del usuario, no todo. |

## Cuidado con

- Nunca guardes la contraseña sin encode.
- No pidas el correo en el cuerpo: sale del token.

## Verlo y practicarlo en el repo

Ver solo lo que cambia en este ejercicio:

```bash
git show ejercicio-14
```

Practicarlo desde cero, sin la solución:

```bash
git switch -c practica-14 base
```

Comparar lo que escribiste con la solución:

```bash
git diff ejercicio-14
```

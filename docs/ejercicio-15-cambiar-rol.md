# Ejercicio 15: Cambiar el rol de un usuario

**Tipo:** Ruta nueva que modifica datos, con DTO nuevo · **Nivel:** Medio · **Etiqueta en el repo:** `ejercicio-15`

> Esta solución parte **solo del código del equipo** (etiqueta `base`). No usa nada de los otros ejercicios: aquí es la única función nueva.

## Qué te piden

> «El ADMIN debe poder volver ADMIN a un USER, o al revés. Pero no puede cambiar su propio rol.»

| Ruta | Quién puede | Respuestas |
|---|---|---|
| `PATCH /api/users/{id}/role` | Solo ADMIN | 200, 400, 401, 403, 404, 409 |

## La idea en una frase

Un record con el rol nuevo, un setter en User y un método en el service que busca al usuario, impide que el ADMIN se cambie a sí mismo y deja que JPA guarde el cambio.

## Cómo funciona, paso a paso

1. Swagger llama a PATCH /api/users/5/role con el token del ADMIN y el cuerpo {"role": "ADMIN"}.
2. SecurityConfig revisa la regla nueva: si no es ADMIN, 403.
3. @Valid revisa el cuerpo: si falta role, 400. Si el valor no es ADMIN ni USER, Jackson no puede leerlo y también da 400.
4. El controller saca el correo del ADMIN del token con Authentication.
5. El service busca al usuario por id. Si no existe, 404.
6. Si el usuario es el mismo ADMIN que hace la petición, 409.
7. Cambia el rol. Al terminar @Transactional, JPA guarda el cambio solo.
8. Se responde 200 con el usuario y su rol nuevo, sin la contraseña.

## Archivos que tocas, en este orden

| Orden | Archivo | |
|---|---|---|
| 1 | `dto/ChangeRoleRequest.java` | Archivo nuevo |
| 2 | `model/User.java` | Se modifica |
| 3 | `service/UserService.java` | Se modifica |
| 4 | `controller/UserController.java` | Se modifica |
| 5 | `config/SecurityConfig.java` | Se modifica |

## El código, archivo por archivo

### 1. ChangeRoleRequest.java

Ruta: `dto/ChangeRoleRequest.java`

Archivo nuevo. Un record con un solo campo. Como el tipo es el enum Role, Jackson solo acepta ADMIN o USER.

```java
package cp.campus.campustech.dto;

import cp.campus.campustech.model.Role;
import jakarta.validation.constraints.NotNull;

// EJERCICIO 15: el cuerpo de PATCH /api/users/{id}/role. Si falta el rol o no es ADMIN ni USER, da 400.
public record ChangeRoleRequest(@NotNull Role role) {
}
```

### 2. User.java

Ruta: `model/User.java`

La entidad tenía el rol, pero ningún método para cambiarlo.

```java
    // EJERCICIO 15: la entidad no tenía forma de cambiar el rol.
    public void setRole(Role role) {
        this.role = role;
    }
```

### 3. UserService.java

Ruta: `service/UserService.java`

La regla de negocio va en el service. Hay que importar Role y ResourceNotFoundException.

```java
import cp.campus.campustech.exception.ResourceNotFoundException;
import cp.campus.campustech.model.Role;

    // EJERCICIO 15: cambiar el rol de un usuario.
    // El ADMIN no puede cambiar su propio rol: si se quita el ADMIN, se queda sin acceso.
    @Transactional
    public UserResponse changeRole(Long id, Role newRole, String adminEmail) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe un usuario con id: " + id));
        if (user.getEmail().equals(adminEmail)) {
            throw new BusinessRuleException("No puedes cambiar tu propio rol.");
        }
        // No hace falta save: dentro de @Transactional, JPA guarda el cambio al terminar.
        user.setRole(newRole);
        return UserResponse.from(user);
    }
```

### 4. UserController.java

Ruta: `controller/UserController.java`

PATCH porque cambia solo una parte del usuario. El id va en la ruta y el rol en el cuerpo. Hay que importar el DTO, Authentication, PatchMapping y PathVariable.

```java
import cp.campus.campustech.dto.ChangeRoleRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;

    // EJERCICIO 15: cambiar el rol de un usuario. PATCH /api/users/{id}/role, solo ADMIN.
    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Change user role", description = "ADMIN only. Changes the role of another user.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Role changed"),
            @ApiResponse(responseCode = "400", description = "Missing or invalid role"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "The user is not an ADMIN"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "409", description = "An ADMIN cannot change their own role")
    })
    public ResponseEntity<UserResponse> changeRole(@PathVariable Long id,
                                                   @Valid @RequestBody ChangeRoleRequest request,
                                                   Authentication authentication) {
        return ResponseEntity.ok(userService.changeRole(id, request.role(), authentication.getName()));
    }
```

### 5. SecurityConfig.java

Ruta: `config/SecurityConfig.java`

La regla de permisos, junto a la de crear usuarios. Con el @PreAuthorize del controller es el doble candado.

```java
                        // EJERCICIO 15: cambiar el rol, solo ADMIN.
                        .requestMatchers(HttpMethod.PATCH, "/api/users/*/role").hasRole("ADMIN")
```

## Cómo probarlo en Swagger

Abre `http://localhost:8080/swagger-ui.html`, haz login en `POST /api/auth/login`, copia el token y pégalo en **Authorize**. Luego prueba cada caso:

| Haz esto | Debe salir |
|---|---|
| ADMIN cambia a un USER con {"role": "ADMIN"} | 200 con "role": "ADMIN" |
| Ese usuario hace login otra vez | Ahora puede crear talleres (su token nuevo dice ADMIN) |
| ADMIN intenta cambiar su propio rol | 409 «No puedes cambiar tu propio rol.» |
| Id que no existe, por ejemplo 999 | 404 |
| Cuerpo {"role": "JEFE"} o vacío | 400 |
| Token de USER | 403 |

## Preguntas que te pueden hacer

| Pregunta | Respuesta |
|---|---|
| ¿Por qué el ADMIN no puede cambiarse a sí mismo? | Si se quita el rol ADMIN y es el único, nadie podría volver a administrar. |
| ¿El token viejo del usuario cambia de rol? | No. El rol va dentro del token; el cambio se ve cuando vuelve a hacer login. |
| ¿Por qué no llamaste a save? | Dentro de @Transactional, JPA detecta que la entidad cambió y la guarda al terminar. |
| ¿Qué pasa si mandan "role": "JEFE"? | Jackson no puede convertirlo al enum Role y Spring responde 400. |

## Cuidado con

- Compara con el correo del token, no con un id que mande el cliente.
- Devuelve UserResponse, nunca la entidad User: tiene el hash de la contraseña.

## Verlo y practicarlo en el repo

Ver solo lo que cambia en este ejercicio:

```bash
git show ejercicio-15
```

Practicarlo desde cero, sin la solución:

```bash
git switch -c practica-15 base
```

Comparar lo que escribiste con la solución:

```bash
git diff ejercicio-15
```

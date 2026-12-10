# Ejercicio 6: Mi perfil

**Tipo:** Ruta nueva que consulta · **Nivel:** Fácil · **Etiqueta en el repo:** `ejercicio-6`

> Esta solución parte **solo del código del equipo** (etiqueta `base`). No usa nada de los otros ejercicios: aquí es la única función nueva.

## Qué te piden

> «Quiero que cada usuario pueda ver su propio perfil.»

| Ruta | Quién puede | Respuestas |
|---|---|---|
| `GET /api/users/me` | ADMIN y USER | 200, 401 |

## La idea en una frase

El usuario no viaja en la URL: sale del token. Spring entrega un objeto Authentication y su getName() es el correo.

## Cómo funciona, paso a paso

1. Swagger llama a GET /api/users/me con el token.
2. El filtro JWT valida el token y guarda al usuario en el contexto de seguridad.
3. SecurityConfig deja pasar a ADMIN y USER.
4. Spring le pasa al controller el objeto Authentication; getName() devuelve el correo del token.
5. El service busca al usuario por correo y lo convierte en UserResponse.
6. Se responde 200 con id, nombre, correo y rol.

## Archivos que tocas, en este orden

| Orden | Archivo | |
|---|---|---|
| 1 | `service/UserService.java` | Se modifica |
| 2 | `controller/UserController.java` | Se modifica |
| 3 | `config/SecurityConfig.java` | Se modifica |

## El código, archivo por archivo

### 1. UserService.java

Ruta: `service/UserService.java`

findByEmail ya existe en UserRepository. map convierte el usuario, y orElseThrow da 404 si no existe (por ejemplo, si lo borraron después del login).

```java
import cp.campus.campustech.exception.ResourceNotFoundException;

    // EJERCICIO 6: mi perfil. El correo llega del token, no de la URL.
    @Transactional(readOnly = true)
    public UserResponse findByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(UserResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el usuario de la sesión."));
    }
```

### 2. UserController.java

Ruta: `controller/UserController.java`

Authentication como parámetro: Spring lo llena solo. Es la misma técnica que usa EnrollmentController para saber quién se inscribe.

```java
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;

    // EJERCICIO 6: mi perfil. GET /api/users/me, para ADMIN y USER.
    // Spring llena Authentication con lo que dejó el filtro JWT; getName() es el correo del token.
    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @Operation(summary = "My profile", description = "Returns the account of the authenticated user.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile of the authenticated user"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<UserResponse> me(Authentication authentication) {
        return ResponseEntity.ok(userService.findByEmail(authentication.getName()));
    }
```

### 3. SecurityConfig.java

Ruta: `config/SecurityConfig.java`

La regla para cualquier rol con sesión. Si después agregas una regla GET /api/users/* solo para ADMIN, esta tiene que ir antes.

```java
                        // EJERCICIO 6: mi perfil, para cualquier rol.
                        .requestMatchers(HttpMethod.GET, "/api/users/me").hasAnyRole("ADMIN", "USER")
```

## Cómo probarlo en Swagger

Abre `http://localhost:8080/swagger-ui.html`, haz login en `POST /api/auth/login`, copia el token y pégalo en **Authorize**. Luego prueba cada caso:

| Haz esto | Debe salir |
|---|---|
| Token de USER | 200 con sus datos |
| Token de ADMIN | 200 con los datos del admin |
| Sin token | 401 |

## Preguntas que te pueden hacer

| Pregunta | Respuesta |
|---|---|
| ¿Por qué no GET /api/users/{id}? | Porque cualquiera podría pedir el id de otro. Con el token, cada uno solo ve el suyo. |
| ¿De dónde sale Authentication? | Lo llena el filtro JWT en cada petición, y Spring lo pasa al método. |
| ¿Qué devuelve getName()? | El subject del token, que en este proyecto es el correo. |

## Cuidado con

- No pidas el correo como parámetro: sería inseguro.

## Verlo y practicarlo en el repo

Ver solo lo que cambia en este ejercicio:

```bash
git show ejercicio-6
```

Practicarlo desde cero, sin la solución:

```bash
git switch -c practica-6 base
```

Comparar lo que escribiste con la solución:

```bash
git diff ejercicio-6
```

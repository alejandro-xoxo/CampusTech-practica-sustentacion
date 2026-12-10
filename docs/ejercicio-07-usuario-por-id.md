# Ejercicio 7: Ver un usuario por id

**Tipo:** Ruta nueva que consulta · **Nivel:** Fácil · **Etiqueta en el repo:** `ejercicio-7`

> Esta solución parte **solo del código del equipo** (etiqueta `base`). No usa nada de los otros ejercicios: aquí es la única función nueva.

## Qué te piden

> «El ADMIN debe poder ver un usuario por su id.»

| Ruta | Quién puede | Respuestas |
|---|---|---|
| `GET /api/users/{id}` | Solo ADMIN | 200, 401, 403, 404 |

## La idea en una frase

findById ya viene con JpaRepository y devuelve un Optional. Si está vacío, se lanza ResourceNotFoundException y el manejador responde 404.

## Cómo funciona, paso a paso

1. Swagger llama a GET /api/users/3 con el token de ADMIN.
2. SecurityConfig revisa la regla nueva: si es USER, 403.
3. @PathVariable toma el 3 de la URL. Si no es un número, Spring responde 400.
4. El service busca con findById. Si no existe, lanza ResourceNotFoundException.
5. El manejador de errores convierte esa excepción en 404 con el formato común.
6. Si existe, se responde 200 con el UserResponse.

## Archivos que tocas, en este orden

| Orden | Archivo | |
|---|---|---|
| 1 | `service/UserService.java` | Se modifica |
| 2 | `controller/UserController.java` | Se modifica |
| 3 | `config/SecurityConfig.java` | Se modifica |

## El código, archivo por archivo

### 1. UserService.java

Ruta: `service/UserService.java`

findById devuelve un Optional: map convierte si hay usuario y orElseThrow lanza la excepción si no lo hay.

```java
import cp.campus.campustech.exception.ResourceNotFoundException;

    // EJERCICIO 7: ver un usuario por id. Si no existe, 404.
    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        return userRepository.findById(id)
                .map(UserResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("El usuario solicitado no existe."));
    }
```

### 2. UserController.java

Ruta: `controller/UserController.java`

@PathVariable lee el {id} de la ruta. Hay que importar GetMapping y PathVariable.

```java
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

    // EJERCICIO 7: ver un usuario por id. GET /api/users/{id}, solo ADMIN.
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get user by ID", description = "ADMIN only.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "The user is not an ADMIN",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<UserResponse> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.findById(id));
    }
```

### 3. SecurityConfig.java

Ruta: `config/SecurityConfig.java`

El asterisco es un tramo: cubre /api/users/1, /api/users/2 y cualquier otro. Si algún día agregas /api/users/me para todos, esa regla tiene que ir antes que esta, porque Spring usa la primera que coincide.

```java
                        // EJERCICIO 7: ver un usuario por id, solo ADMIN.
                        .requestMatchers(HttpMethod.GET, "/api/users/*").hasRole("ADMIN")
```

## Cómo probarlo en Swagger

Abre `http://localhost:8080/swagger-ui.html`, haz login en `POST /api/auth/login`, copia el token y pégalo en **Authorize**. Luego prueba cada caso:

| Haz esto | Debe salir |
|---|---|
| Token de ADMIN e id 1 | 200 con el admin |
| Id 9999 | 404 |
| Token de USER | 403 |
| Sin token | 401 |

## Preguntas que te pueden hacer

| Pregunta | Respuesta |
|---|---|
| ¿Qué es un Optional? | Una caja que puede traer el usuario o venir vacía. Obliga a decidir qué hacer si no está. |
| ¿Por qué ResourceNotFoundException y no ResponseStatusException? | Las dos dan 404, pero ResourceNotFoundException la maneja el GlobalExceptionHandler con tu mensaje en español. |
| ¿Por qué importa el orden en SecurityConfig? | Spring usa la primera regla que coincide: una regla general antes de una específica la tapa. |

## Cuidado con

- Sin la regla, anyRequest().authenticated() dejaría entrar a un USER si olvidas @PreAuthorize.

## Verlo y practicarlo en el repo

Ver solo lo que cambia en este ejercicio:

```bash
git show ejercicio-7
```

Practicarlo desde cero, sin la solución:

```bash
git switch -c practica-7 base
```

Comparar lo que escribiste con la solución:

```bash
git diff ejercicio-7
```

# Ejercicio 2: Listar los usuarios

**Tipo:** Ruta nueva que consulta · **Nivel:** Fácil · **Etiqueta en el repo:** `ejercicio-2`

> Esta solución parte **solo del código del equipo** (etiqueta `base`). No usa nada de los otros ejercicios: aquí es la única función nueva.

## Qué te piden

> «El ADMIN necesita ver la lista de usuarios registrados.»

| Ruta | Quién puede | Respuestas |
|---|---|---|
| `GET /api/users` | Solo ADMIN | 200, 401, 403 |

## La idea en una frase

findAll ya viene con JpaRepository: solo hay que convertir cada User en UserResponse, para no exponer la contraseña, y proteger la ruta para ADMIN.

## Cómo funciona, paso a paso

1. Swagger llama a GET /api/users con el token.
2. El filtro JWT identifica al usuario y su rol.
3. SecurityConfig revisa la regla nueva: si no es ADMIN, responde 403 aquí mismo.
4. El controller vuelve a revisar con @PreAuthorize (el doble candado) y llama al service.
5. El service trae todos los usuarios con findAll y convierte cada uno con UserResponse.from.
6. Se responde 200 con id, nombre, correo y rol. El passwordHash nunca sale.

## Archivos que tocas, en este orden

| Orden | Archivo | |
|---|---|---|
| 1 | `service/UserService.java` | Se modifica |
| 2 | `controller/UserController.java` | Se modifica |
| 3 | `config/SecurityConfig.java` | Se modifica |

## El código, archivo por archivo

### 1. UserService.java

Ruta: `service/UserService.java`

findAll viene gratis con JpaRepository. UserResponse.from ya existe y copia solo id, nombre, correo y rol. readOnly = true avisa que el método solo lee.

```java
    // EJERCICIO 2: listar usuarios. UserResponse nunca incluye el passwordHash.
    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAll()
                .stream()
                .map(UserResponse::from)
                .toList();
    }
```

### 2. UserController.java

Ruta: `controller/UserController.java`

La ruta GET sobre /api/users. Este controller importa clase por clase, así que hay que agregar los imports de GetMapping y List.

```java
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

    // EJERCICIO 2: listar usuarios. GET /api/users, solo ADMIN (doble candado con SecurityConfig).
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List users", description = "ADMIN only. Returns every account without passwords.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User list"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "The user is not an ADMIN",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<List<UserResponse>> listUsers() {
        return ResponseEntity.ok(userService.findAll());
    }
```

### 3. SecurityConfig.java

Ruta: `config/SecurityConfig.java`

La regla de la ruta, junto a la de POST /api/users. Con @PreAuthorize en el controller ya estaría protegida, pero el proyecto pone siempre las dos: es el doble candado.

```java
                        // EJERCICIO 2: listar usuarios, solo ADMIN.
                        .requestMatchers(HttpMethod.GET, "/api/users").hasRole("ADMIN")
```

## Cómo probarlo en Swagger

Abre `http://localhost:8080/swagger-ui.html`, haz login en `POST /api/auth/login`, copia el token y pégalo en **Authorize**. Luego prueba cada caso:

| Haz esto | Debe salir |
|---|---|
| Token de ADMIN | 200 con la lista, sin contraseñas |
| Token de USER | 403 |
| Sin token | 401 |

## Preguntas que te pueden hacer

| Pregunta | Respuesta |
|---|---|
| ¿Por qué no devolver la entidad User? | Porque lleva el passwordHash. El DTO UserResponse controla qué sale. |
| ¿Qué es el doble candado? | La regla en SecurityConfig y además @PreAuthorize en el controller. Si alguien cambia una, la otra sigue protegiendo. |
| ¿Para qué readOnly = true? | Le dice a Spring y a la base que el método solo lee, y evita cambios por accidente. |

## Cuidado con

- Si olvidas los imports, no compila: este controller no usa el asterisco.
- Sin la regla ni @PreAuthorize, cualquier USER vería la lista por anyRequest().authenticated().

## Verlo y practicarlo en el repo

Ver solo lo que cambia en este ejercicio:

```bash
git show ejercicio-2
```

Practicarlo desde cero, sin la solución:

```bash
git switch -c practica-2 base
```

Comparar lo que escribiste con la solución:

```bash
git diff ejercicio-2
```

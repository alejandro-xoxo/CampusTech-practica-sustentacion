# Ejercicio 3: Próximos talleres

**Tipo:** Ruta nueva que consulta · **Nivel:** Medio · **Etiqueta en el repo:** `ejercicio-3`

> Esta solución parte **solo del código del equipo** (etiqueta `base`). No usa nada de los otros ejercicios: aquí es la única función nueva.

## Qué te piden

> «En el inicio quiero mostrar solo los talleres programados que todavía no han pasado, del más cercano al más lejano.»

| Ruta | Quién puede | Respuestas |
|---|---|---|
| `GET /api/workshops/upcoming` | ADMIN y USER | 200, 401 |

## La idea en una frase

Una sola consulta derivada combina tres cosas: el estado, la fecha mayor que ahora y el orden por fecha.

## Cómo funciona, paso a paso

1. Swagger llama a GET /api/workshops/upcoming con el token.
2. SecurityConfig deja pasar a ADMIN y USER por la regla GET /api/workshops/* que ya existe.
3. El service toma la hora actual de Colombia.
4. El repositorio busca los talleres en PROGRAMADO con fecha mayor que ahora, ordenados por fecha.
5. Cada taller se convierte con toResponse y se responde 200.

## Archivos que tocas, en este orden

| Orden | Archivo | |
|---|---|---|
| 1 | `repository/WorkshopRepository.java` | Se modifica |
| 2 | `service/WorkshopService.java` | Se modifica |
| 3 | `controller/WorkshopController.java` | Se modifica |

## El código, archivo por archivo

### 1. WorkshopRepository.java

Ruta: `repository/WorkshopRepository.java`

El nombre se lee por partes: findBy + Status + And + ScheduledAtAfter + OrderByScheduledAtAsc. Hace falta importar LocalDateTime.

```java
import java.time.LocalDateTime;
    // EJERCICIO 3: próximos talleres. After = fecha mayor que; OrderBy...Asc = del más cercano al más lejano.
    List<Workshop> findByStatusAndScheduledAtAfterOrderByScheduledAtAsc(WorkshopStatus status, LocalDateTime date);
```

### 2. WorkshopService.java

Ruta: `service/WorkshopService.java`

LocalDateTime.now(COLOMBIA) usa la hora de Colombia aunque el servidor esté en otra zona, igual que EnrollmentService. Hacen falta los imports de LocalDateTime y ZoneId.

```java
import java.time.LocalDateTime;
import java.time.ZoneId;

    // EJERCICIO 3: la misma zona horaria que usa EnrollmentService.
    private static final ZoneId COLOMBIA = ZoneId.of("America/Bogota");

    // EJERCICIO 3: próximos talleres: programados y con fecha futura, el más cercano primero.
    public List<WorkshopResponse> findUpcoming() {
        LocalDateTime now = LocalDateTime.now(COLOMBIA);
        return workshopRepository
                .findByStatusAndScheduledAtAfterOrderByScheduledAtAsc(WorkshopStatus.PROGRAMADO, now)
                .stream()
                .map(this::toResponse)
                .toList();
    }
```

### 3. WorkshopController.java

Ruta: `controller/WorkshopController.java`

La ruta fija /upcoming. Va antes de /{id} y no necesita parámetros.

```java
    // EJERCICIO 3: próximos talleres. GET /api/workshops/upcoming, ADMIN y USER.
    @GetMapping("/upcoming")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @Operation(summary = "Upcoming workshops",
            description = "Scheduled workshops that have not started yet, soonest first.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Upcoming workshops"),
            @ApiResponse(responseCode = "401", description = "Unauthenticated")
    })
    public ResponseEntity<List<WorkshopResponse>> upcoming() {
        return ResponseEntity.ok(workshopService.findUpcoming());
    }
```

## Cómo probarlo en Swagger

Abre `http://localhost:8080/swagger-ui.html`, haz login en `POST /api/auth/login`, copia el token y pégalo en **Authorize**. Luego prueba cada caso:

| Haz esto | Debe salir |
|---|---|
| Crea dos talleres con fechas distintas | Salen ordenados del más cercano al más lejano |
| Cambia uno a CANCELADO con PATCH /status | Ya no aparece |
| Sin token | 401 |

## Preguntas que te pueden hacer

| Pregunta | Respuesta |
|---|---|
| ¿Por qué la hora de Colombia? | Para no depender de la zona del servidor. EnrollmentService hace lo mismo. |
| ¿Se puede hacer con un filtro en Java? | Sí, pero traería todos los talleres. Con la consulta derivada filtra y ordena la base, que es más eficiente. |
| ¿Qué significa After? | Mayor que: solo fechas posteriores a la que se pasa. |

## Cuidado con

- El orden de las palabras en el nombre importa: Spring falla al arrancar si no reconoce el nombre.
- No olvides los imports de java.time.

## Verlo y practicarlo en el repo

Ver solo lo que cambia en este ejercicio:

```bash
git show ejercicio-3
```

Practicarlo desde cero, sin la solución:

```bash
git switch -c practica-3 base
```

Comparar lo que escribiste con la solución:

```bash
git diff ejercicio-3
```

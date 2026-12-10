# Ejercicio 12: Talleres entre dos fechas

**Tipo:** Ruta nueva que consulta, con parámetros de fecha · **Nivel:** Medio · **Etiqueta en el repo:** `ejercicio-12`

> Esta solución parte **solo del código del equipo** (etiqueta `base`). No usa nada de los otros ejercicios: aquí es la única función nueva.

## Qué te piden

> «Quiero buscar los talleres que están entre dos fechas.»

| Ruta | Quién puede | Respuestas |
|---|---|---|
| `GET /api/workshops/between?from=2027-01-01T00:00:00&to=2027-03-31T23:59:59` | ADMIN y USER | 200, 400, 401 |

## La idea en una frase

Las fechas llegan como texto en la URL y @DateTimeFormat le dice a Spring cómo convertirlas. Between hace el rango en la base, y si el rango está al revés se responde 400.

## Cómo funciona, paso a paso

1. Swagger llama a la ruta con from y to en formato ISO, por ejemplo 2027-01-01T00:00:00.
2. La regla GET /api/workshops/* que ya existe deja pasar a ADMIN y USER.
3. Spring convierte el texto en LocalDateTime. Si falta una fecha o está mal escrita, responde 400 solo.
4. El service revisa que from no sea posterior a to. Si lo es, 400.
5. El repositorio busca entre las dos fechas, ordenado, y se responde 200.

## Archivos que tocas, en este orden

| Orden | Archivo | |
|---|---|---|
| 1 | `repository/WorkshopRepository.java` | Se modifica |
| 2 | `service/WorkshopService.java` | Se modifica |
| 3 | `controller/WorkshopController.java` | Se modifica |

## El código, archivo por archivo

### 1. WorkshopRepository.java

Ruta: `repository/WorkshopRepository.java`

Between incluye las dos puntas del rango. Hay que importar LocalDateTime.

```java
import java.time.LocalDateTime;
    // EJERCICIO 12: Between incluye las dos fechas.
    List<Workshop> findByScheduledAtBetweenOrderByScheduledAtAsc(LocalDateTime from, LocalDateTime to);
```

### 2. WorkshopService.java

Ruta: `service/WorkshopService.java`

Un rango al revés es un dato inválido, no una regla de negocio: por eso 400 y no 409. ResponseStatusException y HttpStatus ya están importados en este archivo. Hay que importar LocalDateTime.

```java
import java.time.LocalDateTime;

    // EJERCICIO 12: talleres entre dos fechas. Si el rango está al revés, 400.
    // El manejador de errores responde 400 con su mensaje general de datos inválidos.
    public List<WorkshopResponse> findBetween(LocalDateTime from, LocalDateTime to) {
        if (from.isAfter(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La fecha inicial debe ser anterior a la final.");
        }
        return workshopRepository.findByScheduledAtBetweenOrderByScheduledAtAsc(from, to)
                .stream()
                .map(this::toResponse)
                .toList();
    }
```

### 3. WorkshopController.java

Ruta: `controller/WorkshopController.java`

@DateTimeFormat con ISO.DATE_TIME acepta 2027-01-01T00:00:00. Hay que importar DateTimeFormat y LocalDateTime.

```java
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

    // EJERCICIO 12: talleres entre dos fechas, ADMIN y USER.
    // GET /api/workshops/between?from=2027-01-01T00:00:00&to=2027-03-31T23:59:59
    // @DateTimeFormat le dice a Spring cómo leer la fecha del texto. Si viene mal escrita, 400.
    @GetMapping("/between")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @Operation(summary = "Workshops between two dates",
            description = "Dates in ISO format, for example 2027-01-01T00:00:00. Soonest first.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Workshops in the range"),
            @ApiResponse(responseCode = "400", description = "Missing, badly written or reversed dates"),
            @ApiResponse(responseCode = "401", description = "Unauthenticated")
    })
    public ResponseEntity<List<WorkshopResponse>> between(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return ResponseEntity.ok(workshopService.findBetween(from, to));
    }
```

## Cómo probarlo en Swagger

Abre `http://localhost:8080/swagger-ui.html`, haz login en `POST /api/auth/login`, copia el token y pégalo en **Authorize**. Luego prueba cada caso:

| Haz esto | Debe salir |
|---|---|
| from=2027-01-01T00:00:00 y to=2027-12-31T23:59:59 | 200 con los talleres de 2027 |
| from posterior a to | 400 |
| from=ayer (mal escrito) | 400 |
| Sin token | 401 |

## Preguntas que te pueden hacer

| Pregunta | Respuesta |
|---|---|
| ¿Para qué @DateTimeFormat? | Para que Spring sepa en qué formato viene la fecha en el texto de la URL. |
| ¿Por qué 400 y no 409 con el rango al revés? | Porque el dato no tiene sentido: es un dato inválido, no una regla de negocio. |
| ¿Between incluye las puntas? | Sí: mayor o igual que from y menor o igual que to. |

## Cuidado con

- El GlobalExceptionHandler responde los ResponseStatusException de 400 con su mensaje general «La solicitud contiene datos inválidos.».

## Verlo y practicarlo en el repo

Ver solo lo que cambia en este ejercicio:

```bash
git show ejercicio-12
```

Practicarlo desde cero, sin la solución:

```bash
git switch -c practica-12 base
```

Comparar lo que escribiste con la solución:

```bash
git diff ejercicio-12
```

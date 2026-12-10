# Ejercicio 8: Talleres que todavía tienen cupo

**Tipo:** Ruta nueva que consulta · **Nivel:** Fácil · **Etiqueta en el repo:** `ejercicio-8`

> Esta solución parte **solo del código del equipo** (etiqueta `base`). No usa nada de los otros ejercicios: aquí es la única función nueva.

## Qué te piden

> «Muestra solo los talleres a los que todavía me puedo inscribir.»

| Ruta | Quién puede | Respuestas |
|---|---|---|
| `GET /api/workshops/available` | ADMIN y USER | 200, 401 |

## La idea en una frase

Los cupos disponibles no son una columna: se calculan. Por eso se traen los talleres programados, se convierten (eso calcula los cupos) y se filtran los que tienen más de cero.

## Cómo funciona, paso a paso

1. Swagger llama a GET /api/workshops/available con el token.
2. La regla GET /api/workshops/* que ya existe deja pasar a ADMIN y USER.
3. El service trae los talleres PROGRAMADO con findByStatus, que ya existe.
4. toResponse calcula los cupos de cada uno: capacidad menos inscritos.
5. filter deja solo los que tienen cupos mayores que cero.
6. Se responde 200 con la lista.

## Archivos que tocas, en este orden

| Orden | Archivo | |
|---|---|---|
| 1 | `service/WorkshopService.java` | Se modifica |
| 2 | `controller/WorkshopController.java` | Se modifica |

## El código, archivo por archivo

### 1. WorkshopService.java

Ruta: `service/WorkshopService.java`

No hace falta tocar el repositorio: findByStatus ya existe. El filtro va después de map porque el cupo solo se conoce después de toResponse.

```java
    // EJERCICIO 8: talleres con cupo. Los cupos no están en la base (se calculan),
    // así que se filtra después de convertir a WorkshopResponse.
    public List<WorkshopResponse> findWithSeats() {
        return workshopRepository.findByStatus(WorkshopStatus.PROGRAMADO)
                .stream()
                .map(this::toResponse)
                .filter(workshop -> workshop.getAvailableSpots() > 0)
                .toList();
    }
```

### 2. WorkshopController.java

Ruta: `controller/WorkshopController.java`

La ruta fija /available, antes de /{id}.

```java
    // EJERCICIO 8: talleres con cupo. GET /api/workshops/available, ADMIN y USER.
    @GetMapping("/available")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @Operation(summary = "Workshops with seats", description = "Scheduled workshops that still have free seats.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Workshops with seats"),
            @ApiResponse(responseCode = "401", description = "Unauthenticated")
    })
    public ResponseEntity<List<WorkshopResponse>> available() {
        return ResponseEntity.ok(workshopService.findWithSeats());
    }
```

## Cómo probarlo en Swagger

Abre `http://localhost:8080/swagger-ui.html`, haz login en `POST /api/auth/login`, copia el token y pégalo en **Authorize**. Luego prueba cada caso:

| Haz esto | Debe salir |
|---|---|
| Taller de 1 cupo, sin inscritos | Aparece |
| Inscribe a alguien en ese taller | Ya no aparece |
| Taller CANCELADO | No aparece |
| Sin token | 401 |

## Preguntas que te pueden hacer

| Pregunta | Respuesta |
|---|---|
| ¿Por qué no filtrar en la base? | Porque los cupos no están en una columna: se calculan contando inscripciones. |
| ¿Qué hace filter? | Deja pasar solo los elementos que cumplen la condición. |
| ¿Por qué solo PROGRAMADO? | Solo en ese estado se aceptan inscripciones. |

## Cuidado con

- No agregues una columna de cupos: se desincronizaría al cancelar.

## Verlo y practicarlo en el repo

Ver solo lo que cambia en este ejercicio:

```bash
git show ejercicio-8
```

Practicarlo desde cero, sin la solución:

```bash
git switch -c practica-8 base
```

Comparar lo que escribiste con la solución:

```bash
git diff ejercicio-8
```

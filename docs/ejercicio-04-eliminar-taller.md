# Ejercicio 4: Eliminar un taller sin inscritos

**Tipo:** Ruta nueva que modifica datos · **Nivel:** Medio · **Etiqueta en el repo:** `ejercicio-4`

> Esta solución parte **solo del código del equipo** (etiqueta `base`). No usa nada de los otros ejercicios: aquí es la única función nueva.

## Qué te piden

> «El ADMIN puede borrar un taller, pero solo si nadie se ha inscrito.»

| Ruta | Quién puede | Respuestas |
|---|---|---|
| `DELETE /api/workshops/{id}` | Solo ADMIN | 204, 401, 403, 404, 409 |

## La idea en una frase

Antes de borrar se bloquea la fila del taller y se cuentan los inscritos. Si hay alguno, 409. Si no, se borra y se responde 204.

## Cómo funciona, paso a paso

1. Swagger llama a DELETE /api/workshops/5 con el token de ADMIN.
2. SecurityConfig revisa la regla nueva: si es USER, 403.
3. El controller llama a workshopService.delete(5).
4. lockWorkshop busca el taller con candado (PESSIMISTIC_WRITE). Si no existe, 404.
5. Se cuentan las inscripciones. Si hay una o más, se lanza BusinessRuleException y el manejador de errores responde 409.
6. Si no hay inscritos, se borra el taller y @Transactional confirma el cambio al terminar.
7. El controller responde 204, sin contenido.

## Archivos que tocas, en este orden

| Orden | Archivo | |
|---|---|---|
| 1 | `service/WorkshopService.java` | Se modifica |
| 2 | `controller/WorkshopController.java` | Se modifica |
| 3 | `config/SecurityConfig.java` | Se modifica |

## El código, archivo por archivo

### 1. WorkshopService.java

Ruta: `service/WorkshopService.java`

Copia la forma de update: lockWorkshop para el 404 y el candado, countByWorkshopId para la regla. Todo va en @Transactional para que contar y borrar sean un solo paso.

```java
    // EJERCICIO 4: eliminar un taller sin inscritos.
    // lockWorkshop da el 404 y bloquea la fila: nadie puede inscribirse entre contar y borrar.
    @Transactional
    public void delete(Long id) {
        Workshop workshop = lockWorkshop(id);
        if (enrollmentRepository.countByWorkshopId(id) > 0) {
            throw new BusinessRuleException("No se puede eliminar un taller que tiene inscritos.");
        }
        workshopRepository.delete(workshop);
    }
```

### 2. WorkshopController.java

Ruta: `controller/WorkshopController.java`

@DeleteMapping con @PathVariable. ResponseEntity<Void> porque no devuelve cuerpo, y noContent() es el 204.

```java
    // EJERCICIO 4: eliminar un taller sin inscritos. DELETE /api/workshops/{id}, solo ADMIN.
    // noContent() responde 204: se hizo, pero no hay nada que devolver.
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete workshop", description = "ADMIN only. Only workshops without enrollments.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Workshop deleted"),
            @ApiResponse(responseCode = "401", description = "Unauthenticated"),
            @ApiResponse(responseCode = "403", description = "ADMIN only"),
            @ApiResponse(responseCode = "404", description = "Workshop not found"),
            @ApiResponse(responseCode = "409", description = "The workshop has enrollments")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        workshopService.delete(id);
        return ResponseEntity.noContent().build();
    }
```

### 3. SecurityConfig.java

Ruta: `config/SecurityConfig.java`

La regla para DELETE, junto a las de talleres. El asterisco es un solo tramo, así que no afecta a DELETE /api/workshops/{id}/enroll.

```java
                        // EJERCICIO 4: eliminar un taller, solo ADMIN. No choca con DELETE /api/workshops/*/enroll,
                        // porque * es un solo tramo de la ruta.
                        .requestMatchers(HttpMethod.DELETE, "/api/workshops/*").hasRole("ADMIN")
```

## Cómo probarlo en Swagger

Abre `http://localhost:8080/swagger-ui.html`, haz login en `POST /api/auth/login`, copia el token y pégalo en **Authorize**. Luego prueba cada caso:

| Haz esto | Debe salir |
|---|---|
| Taller sin inscritos, token de ADMIN | 204, y luego GET de ese taller da 404 |
| Taller con un inscrito | 409 «No se puede eliminar un taller que tiene inscritos.» |
| Id 9999 | 404 |
| Token de USER | 403 |

## Preguntas que te pueden hacer

| Pregunta | Respuesta |
|---|---|
| ¿Por qué bloquear el taller antes de contar? | Para que nadie se inscriba justo entre contar y borrar. El candado obliga a esperar. |
| ¿Por qué 409 y no 400? | El dato está bien escrito; lo que se rompe es una regla de negocio. |
| ¿Por qué 204? | Se hizo, pero no hay nada que devolver. |
| ¿Qué pasaría si borras un taller con inscritos? | La base lo rechazaría, porque las inscripciones apuntan a ese taller. La regla lo evita y da un mensaje claro. |

## Cuidado con

- No lances RuntimeException: saldría 500.
- Sin @Transactional, el candado no dura hasta el borrado.

## Verlo y practicarlo en el repo

Ver solo lo que cambia en este ejercicio:

```bash
git show ejercicio-4
```

Practicarlo desde cero, sin la solución:

```bash
git switch -c practica-4 base
```

Comparar lo que escribiste con la solución:

```bash
git diff ejercicio-4
```

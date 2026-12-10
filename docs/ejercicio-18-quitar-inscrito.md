# Ejercicio 18: El ADMIN quita a un inscrito

**Tipo:** Ruta nueva que modifica datos, con dos ids en la ruta · **Nivel:** Medio · **Etiqueta en el repo:** `ejercicio-18`

> Esta solución parte **solo del código del equipo** (etiqueta `base`). No usa nada de los otros ejercicios: aquí es la única función nueva.

## Qué te piden

> «El ADMIN debe poder sacar a un usuario de un taller, por ejemplo si se inscribió por error.»

| Ruta | Quién puede | Respuestas |
|---|---|---|
| `DELETE /api/workshops/{workshopId}/enrollments/{userId}` | Solo ADMIN | 204, 401, 403, 404, 409 |

## La idea en una frase

Es como cancelar una inscripción, pero el usuario no sale del token: el ADMIN dice cuál en la ruta. Se reutiliza findByUserIdAndWorkshopId, que ya existe.

## Cómo funciona, paso a paso

1. Swagger llama a DELETE /api/workshops/1/enrollments/5 con el token del ADMIN.
2. SecurityConfig revisa la regla nueva: si no es ADMIN, 403.
3. El controller toma los dos ids de la ruta con @PathVariable.
4. El service bloquea el taller. Si no existe, 404.
5. Si el taller no está PROGRAMADO, 409.
6. Busca la inscripción de ese usuario en ese taller. Si no está inscrito, 404.
7. Borra la inscripción y el cupo queda libre, porque los cupos se cuentan con las inscripciones.
8. Se responde 204, sin cuerpo.

## Archivos que tocas, en este orden

| Orden | Archivo | |
|---|---|---|
| 1 | `service/EnrollmentService.java` | Se modifica |
| 2 | `controller/EnrollmentController.java` | Se modifica |
| 3 | `config/SecurityConfig.java` | Se modifica |

## El código, archivo por archivo

### 1. EnrollmentService.java

Ruta: `service/EnrollmentService.java`

Va en EnrollmentService porque trabaja con inscripciones. Todo lo que usa ya está importado: Enrollment, WorkshopStatus, BusinessRuleException y ResourceNotFoundException.

```java
    // EJERCICIO 18: el ADMIN quita a un usuario de un taller.
    // Bloquea el taller como cancel, para que nadie tome el cupo a la mitad.
    @Transactional
    public void removeAttendee(Long workshopId, Long userId) {
        Workshop workshop = lockWorkshop(workshopId);
        if (workshop.getStatus() != WorkshopStatus.PROGRAMADO) {
            throw new BusinessRuleException("Solo puedes quitar inscritos de un taller programado.");
        }
        Enrollment enrollment = enrollmentRepository.findByUserIdAndWorkshopId(userId, workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("Ese usuario no está inscrito en este taller."));
        enrollmentRepository.delete(enrollment);
        enrollmentRepository.flush();
    }
```

### 2. EnrollmentController.java

Ruta: `controller/EnrollmentController.java`

Este controller protegía todo solo con SecurityConfig. Aquí se agrega @PreAuthorize para tener el doble candado, y hay que importarlo.

```java
import org.springframework.security.access.prepost.PreAuthorize;

    // EJERCICIO 18: el ADMIN quita a un inscrito. DELETE /api/workshops/{workshopId}/enrollments/{userId}
    @DeleteMapping("/workshops/{workshopId}/enrollments/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Remove an attendee",
            description = "ADMIN only. Removes a user from a scheduled workshop and frees the seat.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Attendee removed"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Only administrators can remove attendees"),
            @ApiResponse(responseCode = "404", description = "Workshop not found or user not enrolled"),
            @ApiResponse(responseCode = "409", description = "Workshop is no longer PROGRAMADO")
    })
    public ResponseEntity<Void> removeAttendee(@PathVariable Long workshopId, @PathVariable Long userId) {
        enrollmentService.removeAttendee(workshopId, userId);
        return ResponseEntity.noContent().build();
    }
```

### 3. SecurityConfig.java

Ruta: `config/SecurityConfig.java`

Va junto a las reglas de inscripciones. El * reemplaza un solo tramo de la ruta, así que no choca con DELETE /api/workshops/*/enroll.

```java
                        // EJERCICIO 18: el ADMIN quita a un inscrito.
                        .requestMatchers(HttpMethod.DELETE, "/api/workshops/*/enrollments/*").hasRole("ADMIN")
```

## Cómo probarlo en Swagger

Abre `http://localhost:8080/swagger-ui.html`, haz login en `POST /api/auth/login`, copia el token y pégalo en **Authorize**. Luego prueba cada caso:

| Haz esto | Debe salir |
|---|---|
| ADMIN quita a un usuario inscrito | 204, y en GET /api/workshops/1/enrollments ya no sale |
| Repite lo mismo | 404 «Ese usuario no está inscrito en este taller.» |
| Taller que no existe | 404 |
| Taller FINALIZADO | 409 |
| Token de USER | 403 |

## Preguntas que te pueden hacer

| Pregunta | Respuesta |
|---|---|
| ¿En qué se diferencia de cancelar? | Al cancelar, el usuario sale del token. Aquí el ADMIN elige al usuario en la ruta. |
| ¿Por qué bloquear el taller? | Para que otra petición no tome el cupo mientras se borra: es el mismo candado de enroll y cancel. |
| ¿Por qué 204? | Se borró y no hay nada que devolver. |

## Cuidado con

- El orden de los @PathVariable no importa: Spring los une por nombre.
- La regla en SecurityConfig debe ir antes de anyRequest.

## Verlo y practicarlo en el repo

Ver solo lo que cambia en este ejercicio:

```bash
git show ejercicio-18
```

Practicarlo desde cero, sin la solución:

```bash
git switch -c practica-18 base
```

Comparar lo que escribiste con la solución:

```bash
git diff ejercicio-18
```

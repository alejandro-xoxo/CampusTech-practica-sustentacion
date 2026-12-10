# Ejercicio 13: Cancelar solo hasta 24 horas antes

**Tipo:** Regla nueva en una función que ya existe · **Nivel:** Medio · **Etiqueta en el repo:** `ejercicio-13`

> Esta solución parte **solo del código del equipo** (etiqueta `base`). No usa nada de los otros ejercicios: aquí es la única función nueva.

## Qué te piden

> «Solo se puede cancelar una inscripción hasta 24 horas antes del taller.»

| Ruta | Quién puede | Respuestas |
|---|---|---|
| `DELETE /api/workshops/{id}/enroll (ya existe)` | Solo USER, como ya está | 409 nuevo cuando falta menos de 24 horas |

## La idea en una frase

Se calcula el límite (la fecha del taller menos 24 horas) y se compara con la hora actual de Colombia. Si ya pasó el límite, 409.

## Cómo funciona, paso a paso

1. El USER cancela su inscripción, igual que antes.
2. cancel bloquea el taller y revisa que esté PROGRAMADO.
3. La regla nueva calcula el límite: la fecha del taller menos 24 horas.
4. Si la hora actual de Colombia ya pasó el límite, lanza BusinessRuleException: 409.
5. Si no, busca la inscripción, la borra y responde 204, como siempre.

## Archivos que tocas, en este orden

| Orden | Archivo | |
|---|---|---|
| 1 | `service/EnrollmentService.java` | Se modifica |
| 2 | `controller/EnrollmentController.java` | Se modifica |

## El código, archivo por archivo

### 1. EnrollmentService.java

Ruta: `service/EnrollmentService.java`

COLOMBIA y LocalDateTime ya existen en este archivo. minusHours resta horas e isAfter compara dos fechas. La regla va después de revisar el estado y antes de borrar.

```java
    // EJERCICIO 13: horas mínimas antes del taller para poder cancelar.
    private static final int CANCEL_LIMIT_HOURS = 24;

// dentro de cancel, después de revisar que esté PROGRAMADO:
        // EJERCICIO 13: después del límite ya no se puede cancelar: 409.
        LocalDateTime limit = workshop.getScheduledAt().minusHours(CANCEL_LIMIT_HOURS);
        if (LocalDateTime.now(COLOMBIA).isAfter(limit)) {
            throw new BusinessRuleException("Solo puedes cancelar hasta " + CANCEL_LIMIT_HOURS
                    + " horas antes del taller.");
        }
```

### 2. EnrollmentController.java

Ruta: `controller/EnrollmentController.java`

Solo la documentación del 409, para que Swagger muestre el caso nuevo.

```java
@ApiResponse(responseCode = "409",
        description = "Workshop is no longer PROGRAMADO or starts in less than 24 hours")
```

## Cómo probarlo en Swagger

Abre `http://localhost:8080/swagger-ui.html`, haz login en `POST /api/auth/login`, copia el token y pégalo en **Authorize**. Luego prueba cada caso:

| Haz esto | Debe salir |
|---|---|
| Taller dentro de 3 días, cancelar | 204 |
| Taller dentro de 10 horas, cancelar | 409 «Solo puedes cancelar hasta 24 horas antes del taller.» |

## Preguntas que te pueden hacer

| Pregunta | Respuesta |
|---|---|
| ¿Por qué la hora de Colombia? | Para no depender de la zona del servidor, igual que al guardar la fecha de inscripción. |
| ¿Cómo probarías el caso de menos de 24 horas? | Creando un taller para dentro de pocas horas: @Future solo exige que sea futuro. |
| ¿Por qué en el service? | Es una regla de negocio y necesita el taller bloqueado. |

## Cuidado con

- Usa una constante para 24.
- isAfter(limit): «ahora es después del límite».

## Verlo y practicarlo en el repo

Ver solo lo que cambia en este ejercicio:

```bash
git show ejercicio-13
```

Practicarlo desde cero, sin la solución:

```bash
git switch -c practica-13 base
```

Comparar lo que escribiste con la solución:

```bash
git diff ejercicio-13
```

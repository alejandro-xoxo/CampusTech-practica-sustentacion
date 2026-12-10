# Ejercicio 19: Un taller finalizado o cancelado ya no cambia de estado

**Tipo:** Regla nueva en una función que ya existe · **Nivel:** Fácil · **Etiqueta en el repo:** `ejercicio-19`

> Esta solución parte **solo del código del equipo** (etiqueta `base`). No usa nada de los otros ejercicios: aquí es la única función nueva.

## Qué te piden

> «Si un taller está FINALIZADO o CANCELADO, ya no se le puede cambiar el estado.»

| Ruta | Quién puede | Respuestas |
|---|---|---|
| `PATCH /api/workshops/{id}/status (ya existe)` | Solo ADMIN, como ya está | 200, 404, 409 |

## La idea en una frase

Antes de cambiar el estado en updateStatus, se revisa el estado actual. Si es final, BusinessRuleException da 409.

## Cómo funciona, paso a paso

1. Swagger llama a PATCH /api/workshops/1/status con {"status": "PROGRAMADO"}.
2. El service bloquea el taller, como ya hacía.
3. Regla nueva: si el estado actual es FINALIZADO o CANCELADO, 409.
4. Si no, cambia el estado como antes y responde 200.

## Archivos que tocas, en este orden

| Orden | Archivo | |
|---|---|---|
| 1 | `service/WorkshopService.java` | Se modifica |
| 2 | `controller/WorkshopController.java` | Se modifica |

## El código, archivo por archivo

### 1. WorkshopService.java

Ruta: `service/WorkshopService.java`

La regla va después de bloquear el taller y antes de cambiar el estado. BusinessRuleException ya está importada.

```java
    @Transactional
    public WorkshopResponse updateStatus(Long id, WorkshopStatus newStatus) {
        Workshop workshop = lockWorkshop(id);
        // EJERCICIO 19: FINALIZADO y CANCELADO son estados finales: de ahí ya no se sale.
        if (workshop.getStatus() == WorkshopStatus.FINALIZADO
                || workshop.getStatus() == WorkshopStatus.CANCELADO) {
            throw new BusinessRuleException("Un taller " + workshop.getStatus() + " ya no puede cambiar de estado.");
        }
        workshop.setStatus(newStatus);
        return toResponse(workshop);
    }
```

### 2. WorkshopController.java

Ruta: `controller/WorkshopController.java`

Solo la documentación: Swagger muestra que ahora puede responder 409.

```java
            @ApiResponse(responseCode = "404", description = "Workshop not found"),
            // EJERCICIO 19: la respuesta nueva.
            @ApiResponse(responseCode = "409", description = "Workshop is FINALIZADO or CANCELADO")
    })
    public ResponseEntity<WorkshopResponse> updateStatus(
```

## Cómo probarlo en Swagger

Abre `http://localhost:8080/swagger-ui.html`, haz login en `POST /api/auth/login`, copia el token y pégalo en **Authorize**. Luego prueba cada caso:

| Haz esto | Debe salir |
|---|---|
| Taller PROGRAMADO a EN_CURSO | 200 |
| Taller EN_CURSO a FINALIZADO | 200 |
| Ese taller FINALIZADO a PROGRAMADO | 409 «Un taller FINALIZADO ya no puede cambiar de estado.» |
| Taller CANCELADO a cualquier estado | 409 |
| Id que no existe | 404 |

## Preguntas que te pueden hacer

| Pregunta | Respuesta |
|---|---|
| ¿Por qué 409 y no 400? | Los datos están bien escritos; lo que choca es el estado actual del taller. |
| ¿Por qué la regla va después de lockWorkshop? | Hay que leer el estado actual, y bloqueado nadie lo cambia mientras tanto. |
| ¿Dónde más se podría poner? | En la entidad, con un método que valide el cambio. En el service se ve más fácil. |

## Cuidado con

- Compara enums con ==, no con equals de textos.
- No cambies la ruta ni los permisos: la función ya existe.

## Verlo y practicarlo en el repo

Ver solo lo que cambia en este ejercicio:

```bash
git show ejercicio-19
```

Practicarlo desde cero, sin la solución:

```bash
git switch -c practica-19 base
```

Comparar lo que escribiste con la solución:

```bash
git diff ejercicio-19
```

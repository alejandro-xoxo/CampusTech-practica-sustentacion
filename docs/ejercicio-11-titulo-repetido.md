# Ejercicio 11: No repetir título a la misma fecha y hora

**Tipo:** Regla nueva en una función que ya existe · **Nivel:** Medio · **Etiqueta en el repo:** `ejercicio-11`

> Esta solución parte **solo del código del equipo** (etiqueta `base`). No usa nada de los otros ejercicios: aquí es la única función nueva.

## Qué te piden

> «No se pueden crear dos talleres con el mismo título a la misma fecha y hora.»

| Ruta | Quién puede | Respuestas |
|---|---|---|
| `POST /api/workshops (ya existe)` | Solo ADMIN, como ya está | 409 nuevo cuando ya existe |

## La idea en una frase

Antes de guardar, se pregunta a la base si ya existe un taller igual con existsBy. Si existe, 409.

## Cómo funciona, paso a paso

1. El ADMIN crea un taller, igual que antes.
2. @Valid revisa los campos: si algo está mal, 400 y no se llega al service.
3. create pregunta a la base si ya hay un taller con ese título (sin importar mayúsculas) a esa hora.
4. Si existe, lanza BusinessRuleException y el manejador responde 409.
5. Si no existe, crea el taller y responde 201, como siempre.

## Archivos que tocas, en este orden

| Orden | Archivo | |
|---|---|---|
| 1 | `repository/WorkshopRepository.java` | Se modifica |
| 2 | `service/WorkshopService.java` | Se modifica |
| 3 | `controller/WorkshopController.java` | Se modifica |

## El código, archivo por archivo

### 1. WorkshopRepository.java

Ruta: `repository/WorkshopRepository.java`

existsBy devuelve true o false, sin traer la fila. IgnoreCase hace que «Spring» y «spring» cuenten como iguales. Hay que importar LocalDateTime.

```java
import java.time.LocalDateTime;
    // EJERCICIO 11: existsBy devuelve true o false sin traer el taller.
    boolean existsByTitleIgnoreCaseAndScheduledAt(String title, LocalDateTime scheduledAt);
```

### 2. WorkshopService.java

Ruta: `service/WorkshopService.java`

La regla va al principio de create, antes de construir el taller. BusinessRuleException ya está importada en este archivo.

```java
public WorkshopResponse create(WorkshopRequest request) {
        // EJERCICIO 11: no crear dos talleres con el mismo título a la misma hora: 409.
        if (workshopRepository.existsByTitleIgnoreCaseAndScheduledAt(request.getTitle().trim(),
                request.getScheduledAt())) {
            throw new BusinessRuleException("Ya existe un taller con ese título en esa fecha y hora.");
        }
    ...
```

### 3. WorkshopController.java

Ruta: `controller/WorkshopController.java`

Solo la documentación: agregar el 409 a la lista de respuestas posibles para que aparezca en Swagger.

```java
@ApiResponse(responseCode = "409", description = "Same title already scheduled at that time")
```

## Cómo probarlo en Swagger

Abre `http://localhost:8080/swagger-ui.html`, haz login en `POST /api/auth/login`, copia el token y pégalo en **Authorize**. Luego prueba cada caso:

| Haz esto | Debe salir |
|---|---|
| Crea «Spring Boot» el 2027-03-01 a las 15:00 | 201 |
| Crea «spring boot» a la misma hora | 409 |
| Mismo título, otra hora | 201 |

## Preguntas que te pueden hacer

| Pregunta | Respuesta |
|---|---|
| ¿Por qué existsBy y no findBy? | Solo importa si existe: no hace falta traer el taller. |
| ¿Por qué 409? | Los datos son válidos; lo que se rompe es una regla de negocio. |
| ¿Y al editar? | Habría que repetir la regla en update, excluyendo el mismo taller. El pedido solo hablaba de crear. |

## Cuidado con

- Usa trim() para que un espacio al final no burle la regla.

## Verlo y practicarlo en el repo

Ver solo lo que cambia en este ejercicio:

```bash
git show ejercicio-11
```

Practicarlo desde cero, sin la solución:

```bash
git switch -c practica-11 base
```

Comparar lo que escribiste con la solución:

```bash
git diff ejercicio-11
```

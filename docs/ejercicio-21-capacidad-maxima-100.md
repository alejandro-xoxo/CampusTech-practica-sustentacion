# Ejercicio 21: Capacidad máxima de 100 cupos

**Tipo:** Validación nueva en un DTO (400) · **Nivel:** Fácil · **Etiqueta en el repo:** `ejercicio-21`

> Esta solución parte **solo del código del equipo** (etiqueta `base`). No usa nada de los otros ejercicios: aquí es la única función nueva.

## Qué te piden

> «Ningún taller puede tener más de 100 cupos, ni al crearlo ni al editarlo.»

| Ruta | Quién puede | Respuestas |
|---|---|---|
| `POST /api/workshops y PUT /api/workshops/{id} (ya existen)` | Solo ADMIN, como ya está | 201 o 200, y 400 |

## La idea en una frase

Una sola anotación, @Max(100), en el DTO que usan crear y editar. @Valid ya está en el controller, así que el 400 sale solo.

## Cómo funciona, paso a paso

1. Swagger llama a POST /api/workshops con "maxCapacity": 150.
2. @Valid revisa WorkshopRequest antes de entrar al controller.
3. @Max(100) falla y Spring lanza MethodArgumentNotValidException.
4. GlobalExceptionHandler responde 400 con «Revisa los siguientes campos: maxCapacity.».
5. Con 100 o menos, el taller se crea o se edita como antes.

## Archivos que tocas, en este orden

| Orden | Archivo | |
|---|---|---|
| 1 | `dto/WorkshopRequest.java` | Se modifica |
| 2 | `controller/WorkshopController.java` | Se modifica |

## El código, archivo por archivo

### 1. WorkshopRequest.java

Ruta: `dto/WorkshopRequest.java`

Crear y editar reciben el mismo DTO, así que una anotación cubre los dos. @Positive ya impide 0 y negativos. Hay que importar Max.

```java
import jakarta.validation.constraints.Max;

    // EJERCICIO 21: entre 1 y 100 cupos. @Positive ya existía; @Max pone el tope.
    @Positive
    @Max(100)
    private int maxCapacity;
```

### 2. WorkshopController.java

Ruta: `controller/WorkshopController.java`

Solo la documentación de Swagger, para que diga el límite. No cambia cómo funciona.

```java
    @Operation(summary = "Create workshop",
            // EJERCICIO 21: la documentación dice el límite.
            description = "ADMIN only. Creates a scheduled workshop with a future date and a capacity from 1 to 100.")
```

## Cómo probarlo en Swagger

Abre `http://localhost:8080/swagger-ui.html`, haz login en `POST /api/auth/login`, copia el token y pégalo en **Authorize**. Luego prueba cada caso:

| Haz esto | Debe salir |
|---|---|
| Crear con "maxCapacity": 100 | 201 |
| Crear con "maxCapacity": 101 | 400 «Revisa los siguientes campos: maxCapacity.» |
| Editar un taller con "maxCapacity": 500 | 400 |
| Crear con "maxCapacity": 0 | 400, como antes, por @Positive |

## Preguntas que te pueden hacer

| Pregunta | Respuesta |
|---|---|
| ¿Por qué no lo revisaste en el service con un if? | Es una regla del dato, no del negocio: la anotación lo hace antes de entrar y devuelve 400 sola. |
| ¿Qué activa la validación? | @Valid en el parámetro del controller. |
| ¿Por qué 400 y no 409? | El dato que mandaron está mal; no choca con nada guardado. |

## Cuidado con

- Sin @Valid en el controller la anotación no hace nada; aquí ya está.
- Los talleres que ya tengan más de 100 cupos no se tocan, pero al editarlos habrá que bajarlos.

## Verlo y practicarlo en el repo

Ver solo lo que cambia en este ejercicio:

```bash
git show ejercicio-21
```

Practicarlo desde cero, sin la solución:

```bash
git switch -c practica-21 base
```

Comparar lo que escribiste con la solución:

```bash
git diff ejercicio-21
```

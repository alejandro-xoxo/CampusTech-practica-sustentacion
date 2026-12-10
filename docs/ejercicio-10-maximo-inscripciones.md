# Ejercicio 10: Máximo 3 inscripciones activas por usuario

**Tipo:** Regla nueva en una función que ya existe · **Nivel:** Medio · **Etiqueta en el repo:** `ejercicio-10`

> Esta solución parte **solo del código del equipo** (etiqueta `base`). No usa nada de los otros ejercicios: aquí es la única función nueva.

## Qué te piden

> «Un usuario no puede tener más de 3 inscripciones activas.»

| Ruta | Quién puede | Respuestas |
|---|---|---|
| `POST /api/workshops/{id}/enroll (ya existe)` | Solo USER, como ya está | 409 nuevo cuando ya tiene 3 |

## La idea en una frase

No hay ruta nueva: se agrega una regla más a las cuatro que ya revisa enroll, con una consulta que cuenta las inscripciones del usuario en talleres programados.

## Cómo funciona, paso a paso

1. El USER pide inscribirse a un taller, igual que antes.
2. enroll bloquea el taller, revisa que esté PROGRAMADO y que el usuario no esté inscrito ya.
3. La regla nueva cuenta sus inscripciones en talleres PROGRAMADO.
4. Si ya tiene 3, lanza BusinessRuleException y el manejador responde 409.
5. Si tiene menos, sigue con la revisión de cupos y guarda, como siempre.

## Archivos que tocas, en este orden

| Orden | Archivo | |
|---|---|---|
| 1 | `repository/EnrollmentRepository.java` | Se modifica |
| 2 | `service/EnrollmentService.java` | Se modifica |

## El código, archivo por archivo

### 1. EnrollmentRepository.java

Ruta: `repository/EnrollmentRepository.java`

El nombre navega por la relación: WorkshopStatus significa enrollment.workshop.status. Spring hace el join solo. Hay que importar WorkshopStatus.

```java
import cp.campus.campustech.model.WorkshopStatus;
    // EJERCICIO 10: WorkshopStatus navega por la relación: enrollment.workshop.status.
    long countByUserIdAndWorkshopStatus(Long userId, WorkshopStatus status);
```

### 2. EnrollmentService.java

Ruta: `service/EnrollmentService.java`

La constante evita un número mágico. La regla va después de la del duplicado y antes de la de cupos, dentro de la misma transacción.

```java
    // EJERCICIO 10: máximo de inscripciones en talleres programados por usuario.
    private static final int MAX_ACTIVE_ENROLLMENTS = 3;

// dentro de enroll, después de la regla del duplicado:
        // EJERCICIO 10: regla nueva, va con las demás y también responde 409.
        if (enrollmentRepository.countByUserIdAndWorkshopStatus(user.getId(), WorkshopStatus.PROGRAMADO)
                >= MAX_ACTIVE_ENROLLMENTS) {
            throw new BusinessRuleException("Ya tienes " + MAX_ACTIVE_ENROLLMENTS
                    + " inscripciones activas. Cancela una para inscribirte en otro taller.");
        }
```

## Cómo probarlo en Swagger

Abre `http://localhost:8080/swagger-ui.html`, haz login en `POST /api/auth/login`, copia el token y pégalo en **Authorize**. Luego prueba cada caso:

| Haz esto | Debe salir |
|---|---|
| Un USER se inscribe en 3 talleres | 201 las tres veces |
| Intenta un cuarto | 409 «Ya tienes 3 inscripciones activas...» |
| Cancela una y vuelve a intentar | 201 |

## Preguntas que te pueden hacer

| Pregunta | Respuesta |
|---|---|
| ¿Por qué solo cuentan los talleres PROGRAMADO? | Los finalizados o cancelados ya no ocupan al usuario. |
| ¿Cómo sabe Spring que WorkshopStatus es el estado del taller? | Lee el nombre por partes: Workshop es la relación y Status el atributo de ese taller. |
| ¿Por qué en el service y no en el controller? | Las reglas de negocio van en el service. |

## Cuidado con

- No crees una ruta nueva: el pedido es cambiar lo que ya existe.
- Usa una constante en vez de escribir 3 suelto.

## Verlo y practicarlo en el repo

Ver solo lo que cambia en este ejercicio:

```bash
git show ejercicio-10
```

Practicarlo desde cero, sin la solución:

```bash
git switch -c practica-10 base
```

Comparar lo que escribiste con la solución:

```bash
git diff ejercicio-10
```

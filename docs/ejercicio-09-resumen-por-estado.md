# Ejercicio 9: Resumen de talleres por estado

**Tipo:** Ruta nueva que consulta, con DTO nuevo · **Nivel:** Medio · **Etiqueta en el repo:** `ejercicio-9`

> Esta solución parte **solo del código del equipo** (etiqueta `base`). No usa nada de los otros ejercicios: aquí es la única función nueva.

## Qué te piden

> «El ADMIN quiere un resumen: cuántos talleres hay en total y cuántos en cada estado.»

| Ruta | Quién puede | Respuestas |
|---|---|---|
| `GET /api/workshops/summary` | Solo ADMIN | 200, 401, 403 |

## La idea en una frase

Un DTO nuevo (un record) con los cinco números, una consulta countByStatus que cuenta en la base y una regla de permisos que va antes de la general.

## Cómo funciona, paso a paso

1. Swagger llama a GET /api/workshops/summary con el token.
2. SecurityConfig revisa primero la regla nueva, que es más específica: si es USER, 403.
3. El service hace cinco conteos en la base: el total con count() y uno por estado con countByStatus.
4. Arma un WorkshopSummaryResponse con esos números.
5. Se responde 200 con un JSON como {"total": 7, "programados": 4, "enCurso": 1, "finalizados": 1, "cancelados": 1}.

## Archivos que tocas, en este orden

| Orden | Archivo | |
|---|---|---|
| 1 | `dto/WorkshopSummaryResponse.java` | Archivo nuevo |
| 2 | `repository/WorkshopRepository.java` | Se modifica |
| 3 | `service/WorkshopService.java` | Se modifica |
| 4 | `controller/WorkshopController.java` | Se modifica |
| 5 | `config/SecurityConfig.java` | Se modifica |

## El código, archivo por archivo

### 1. WorkshopSummaryResponse.java

Ruta: `dto/WorkshopSummaryResponse.java`

Archivo nuevo. Un record es una clase corta que solo guarda datos: Java crea el constructor y los métodos para leerlos. Jackson convierte cada campo en una propiedad del JSON.

```java
package cp.campus.campustech.dto;

// EJERCICIO 9: un record solo guarda datos. Java crea el constructor y los métodos para leerlos.
public record WorkshopSummaryResponse(
        long total,
        long programados,
        long enCurso,
        long finalizados,
        long cancelados
) {
}
```

### 2. WorkshopRepository.java

Ruta: `repository/WorkshopRepository.java`

countBy devuelve un número y la base cuenta sin traer las filas.

```java
    // EJERCICIO 9: countBy cuenta en la base sin traer las filas.
    long countByStatus(WorkshopStatus status);
```

### 3. WorkshopService.java

Ruta: `service/WorkshopService.java`

count() viene gratis con JpaRepository. Hay que importar el DTO nuevo.

```java
import cp.campus.campustech.dto.WorkshopSummaryResponse;

    // EJERCICIO 9: resumen del catálogo. count() ya viene con JpaRepository.
    public WorkshopSummaryResponse summary() {
        return new WorkshopSummaryResponse(
                workshopRepository.count(),
                workshopRepository.countByStatus(WorkshopStatus.PROGRAMADO),
                workshopRepository.countByStatus(WorkshopStatus.EN_CURSO),
                workshopRepository.countByStatus(WorkshopStatus.FINALIZADO),
                workshopRepository.countByStatus(WorkshopStatus.CANCELADO)
        );
    }
```

### 4. WorkshopController.java

Ruta: `controller/WorkshopController.java`

La ruta fija /summary, solo para ADMIN. Hay que importar el DTO nuevo.

```java
import cp.campus.campustech.dto.WorkshopSummaryResponse;

    // EJERCICIO 9: resumen por estado. GET /api/workshops/summary, solo ADMIN.
    @GetMapping("/summary")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Workshop summary", description = "ADMIN only. Number of workshops in each status.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Summary"),
            @ApiResponse(responseCode = "401", description = "Unauthenticated"),
            @ApiResponse(responseCode = "403", description = "ADMIN only")
    })
    public ResponseEntity<WorkshopSummaryResponse> summary() {
        return ResponseEntity.ok(workshopService.summary());
    }
```

### 5. SecurityConfig.java

Ruta: `config/SecurityConfig.java`

Esta es la trampa del ejercicio. Spring usa la primera regla que coincide, y la regla general GET /api/workshops/* deja pasar a USER. Si la tuya va después, nunca se aplica, y solo quedaría protegiendo el @PreAuthorize del controller. Por eso va antes: es el doble candado.

```java
                        // EJERCICIO 9: va ANTES de la regla general de GET /api/workshops/*,
                        // porque Spring usa la primera regla que coincide.
                        .requestMatchers(HttpMethod.GET, "/api/workshops/summary").hasRole("ADMIN")
```

## Cómo probarlo en Swagger

Abre `http://localhost:8080/swagger-ui.html`, haz login en `POST /api/auth/login`, copia el token y pégalo en **Authorize**. Luego prueba cada caso:

| Haz esto | Debe salir |
|---|---|
| Token de ADMIN | 200 con total y cada estado |
| Cambia un taller a CANCELADO y repite | Sube cancelados y baja programados |
| Token de USER | 403 |
| Sin token | 401 |

## Preguntas que te pueden hacer

| Pregunta | Respuesta |
|---|---|
| ¿Qué es un record? | Una clase corta que solo guarda datos, sin escribir getters ni constructor. |
| ¿Por qué countByStatus y no traer todos y contar en Java? | La base cuenta sin mandar las filas: es más rápido. |
| ¿Por qué la regla va antes de la general? | Spring usa la primera regla que coincide. Si la general va primero, la tuya nunca se aplica y solo protege el @PreAuthorize. |

## Cuidado con

- Si pones la regla después de la general, no sirve: el USER pasaría la primera revisión y solo lo frenaría el @PreAuthorize con 403. El jurado puede preguntarlo.

## Verlo y practicarlo en el repo

Ver solo lo que cambia en este ejercicio:

```bash
git show ejercicio-9
```

Practicarlo desde cero, sin la solución:

```bash
git switch -c practica-9 base
```

Comparar lo que escribiste con la solución:

```bash
git diff ejercicio-9
```

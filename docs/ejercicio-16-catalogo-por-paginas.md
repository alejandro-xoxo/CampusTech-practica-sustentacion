# Ejercicio 16: Catálogo por páginas

**Tipo:** Ruta nueva que consulta, con paginación · **Nivel:** Medio · **Etiqueta en el repo:** `ejercicio-16`

> Esta solución parte **solo del código del equipo** (etiqueta `base`). No usa nada de los otros ejercicios: aquí es la única función nueva.

## Qué te piden

> «El catálogo va a crecer. Queremos pedir los talleres de 5 en 5, ordenados por fecha.»

| Ruta | Quién puede | Respuestas |
|---|---|---|
| `GET /api/workshops/page?page=0&size=5` | ADMIN y USER | 200, 400, 401 |

## La idea en una frase

JpaRepository ya trae findAll(Pageable). Se arma un PageRequest con la página, el tamaño y el orden, y el resultado se pasa a un record propio.

## Cómo funciona, paso a paso

1. Swagger llama a GET /api/workshops/page?page=0&size=5 con el token.
2. SecurityConfig ya deja pasar GET /api/workshops/* a ADMIN y USER.
3. Si no mandan page o size, se usan 0 y 5 por defecto (defaultValue).
4. El service revisa los números: page negativo o size fuera de 1 a 50 da 400.
5. PageRequest.of(page, size, Sort.by("scheduledAt")) le dice a la base qué filas traer y en qué orden.
6. La base devuelve solo esas filas y, aparte, cuántas hay en total.
7. Se responde 200 con content, page, size, totalElements y totalPages.

## Archivos que tocas, en este orden

| Orden | Archivo | |
|---|---|---|
| 1 | `dto/WorkshopPageResponse.java` | Archivo nuevo |
| 2 | `service/WorkshopService.java` | Se modifica |
| 3 | `controller/WorkshopController.java` | Se modifica |

## El código, archivo por archivo

### 1. WorkshopPageResponse.java

Ruta: `dto/WorkshopPageResponse.java`

Archivo nuevo. Devolver Page directo funciona, pero saca muchos campos internos y Spring avisa que su forma puede cambiar. Un record propio deja el JSON claro.

```java
package cp.campus.campustech.dto;

import java.util.List;

// EJERCICIO 16: una página del catálogo. Es un record propio en vez de devolver Page,
// así el JSON solo trae lo que hace falta.
public record WorkshopPageResponse(
        List<WorkshopResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
```

### 2. WorkshopService.java

Ruta: `service/WorkshopService.java`

No hace falta tocar el repositorio: findAll(Pageable) ya existe. La página empieza en 0. Hay que importar el DTO, Page, PageRequest y Sort.

```java
import cp.campus.campustech.dto.WorkshopPageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

    // EJERCICIO 16: una página del catálogo, ordenada por fecha.
    // findAll(Pageable) ya viene con JpaRepository: la base solo trae las filas de esa página.
    public WorkshopPageResponse findPage(int page, int size) {
        if (page < 0 || size < 1 || size > 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "page debe ser 0 o más y size debe estar entre 1 y 50.");
        }
        Page<Workshop> result = workshopRepository.findAll(
                PageRequest.of(page, size, Sort.by("scheduledAt").ascending()));
        return new WorkshopPageResponse(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }
```

### 3. WorkshopController.java

Ruta: `controller/WorkshopController.java`

defaultValue hace que los parámetros sean opcionales. Hay que importar el DTO nuevo.

```java
import cp.campus.campustech.dto.WorkshopPageResponse;

    // EJERCICIO 16: catálogo por páginas. GET /api/workshops/page?page=0&size=5
    // Spring prefiere la ruta fija /page antes que /{id}.
    // El permiso ya existe en SecurityConfig: GET /api/workshops/* es para ADMIN y USER.
    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @Operation(summary = "List workshops by page",
            description = "Returns one page of the catalog, ordered by date. The first page is 0.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "One page of workshops"),
            @ApiResponse(responseCode = "400", description = "Invalid page or size"),
            @ApiResponse(responseCode = "401", description = "Unauthenticated")
    })
    public ResponseEntity<WorkshopPageResponse> findPage(@RequestParam(defaultValue = "0") int page,
                                                         @RequestParam(defaultValue = "5") int size) {
        return ResponseEntity.ok(workshopService.findPage(page, size));
    }
```

## Cómo probarlo en Swagger

Abre `http://localhost:8080/swagger-ui.html`, haz login en `POST /api/auth/login`, copia el token y pégalo en **Authorize**. Luego prueba cada caso:

| Haz esto | Debe salir |
|---|---|
| Sin parámetros | 200 con hasta 5 talleres, page 0 |
| page=1&size=2 | 200 con el tercer y el cuarto taller por fecha |
| page=99 | 200 con content vacío: esa página no tiene talleres |
| size=0 o page=-1 | 400 |
| page=hola | 400: no es un número |
| Sin token | 401 |

## Preguntas que te pueden hacer

| Pregunta | Respuesta |
|---|---|
| ¿Por qué la página empieza en 0? | Así lo cuenta Spring Data: page=0 es la primera. |
| ¿Por qué paginar en la base y no en Java? | La base manda solo las filas de la página, no todo el catálogo. |
| ¿Para qué sirve totalPages? | El frontend sabe cuántos botones de página mostrar. |
| ¿Por qué limitar size a 50? | Para que nadie pida un millón de filas de una vez. |

## Cuidado con

- Sort.by usa el nombre del atributo en Java (scheduledAt), no el de la columna en la tabla.
- El 400 de ResponseStatusException sale con el mensaje genérico «La solicitud contiene datos inválidos.», porque así lo maneja GlobalExceptionHandler.

## Verlo y practicarlo en el repo

Ver solo lo que cambia en este ejercicio:

```bash
git show ejercicio-16
```

Practicarlo desde cero, sin la solución:

```bash
git switch -c practica-16 base
```

Comparar lo que escribiste con la solución:

```bash
git diff ejercicio-16
```

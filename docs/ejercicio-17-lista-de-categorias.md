# Ejercicio 17: Lista de categorías

**Tipo:** Ruta nueva que consulta, con @Query · **Nivel:** Fácil · **Etiqueta en el repo:** `ejercicio-17`

> Esta solución parte **solo del código del equipo** (etiqueta `base`). No usa nada de los otros ejercicios: aquí es la única función nueva.

## Qué te piden

> «El frontend quiere un desplegable con las categorías que existen, sin repetir.»

| Ruta | Quién puede | Respuestas |
|---|---|---|
| `GET /api/workshops/categories` | ADMIN y USER | 200, 401 |

## La idea en una frase

No hay consulta derivada que devuelva solo una columna sin repetir, así que se escribe una @Query en JPQL con distinct.

## Cómo funciona, paso a paso

1. Swagger llama a GET /api/workshops/categories con el token.
2. SecurityConfig ya deja pasar GET /api/workshops/* a ADMIN y USER.
3. El service llama a la consulta nueva.
4. La base devuelve solo la columna category, sin repetidas y ordenada.
5. Se responde 200 con una lista de textos, por ejemplo ["Git", "Java", "Spring Boot"].

## Archivos que tocas, en este orden

| Orden | Archivo | |
|---|---|---|
| 1 | `repository/WorkshopRepository.java` | Se modifica |
| 2 | `service/WorkshopService.java` | Se modifica |
| 3 | `controller/WorkshopController.java` | Se modifica |

## El código, archivo por archivo

### 1. WorkshopRepository.java

Ruta: `repository/WorkshopRepository.java`

@Query ya está importada, porque el repositorio la usa en findByIdForUpdate. La consulta devuelve List<String>, no talleres.

```java
    // EJERCICIO 17: @Query con JPQL. distinct quita las repetidas.
    // JPQL se escribe sobre la entidad (Workshop) y sus atributos, no sobre la tabla.
    @Query("select distinct w.category from Workshop w order by w.category")
    List<String> findDistinctCategories();
```

### 2. WorkshopService.java

Ruta: `service/WorkshopService.java`

Solo pasa el resultado. No usa toResponse porque no son talleres.

```java
    // EJERCICIO 17: las categorías que existen, sin repetir y en orden alfabético.
    public List<String> findCategories() {
        return workshopRepository.findDistinctCategories();
    }
```

### 3. WorkshopController.java

Ruta: `controller/WorkshopController.java`

Devuelve List<String>. List ya está importada en el controller.

```java
    // EJERCICIO 17: lista de categorías. GET /api/workshops/categories
    // Spring prefiere la ruta fija /categories antes que /{id}.
    // El permiso ya existe en SecurityConfig: GET /api/workshops/* es para ADMIN y USER.
    @GetMapping("/categories")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @Operation(summary = "List categories", description = "Returns the categories in use, without repeats, in alphabetical order.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categories"),
            @ApiResponse(responseCode = "401", description = "Unauthenticated")
    })
    public ResponseEntity<List<String>> findCategories() {
        return ResponseEntity.ok(workshopService.findCategories());
    }
```

## Cómo probarlo en Swagger

Abre `http://localhost:8080/swagger-ui.html`, haz login en `POST /api/auth/login`, copia el token y pégalo en **Authorize**. Luego prueba cada caso:

| Haz esto | Debe salir |
|---|---|
| Token de USER o ADMIN | 200 con las categorías en orden |
| Crea otro taller con una categoría que ya existe y repite | La categoría sale una sola vez |
| Sin token | 401 |

## Preguntas que te pueden hacer

| Pregunta | Respuesta |
|---|---|
| ¿Qué diferencia hay entre JPQL y SQL? | JPQL usa la entidad y sus atributos (Workshop, category); SQL usa la tabla y sus columnas (workshops, category). |
| ¿Por qué no una consulta derivada? | Las derivadas devuelven entidades completas; aquí solo se quiere una columna sin repetir. |
| ¿Qué hace distinct? | Quita los valores repetidos. |

## Cuidado con

- Si escribes "from workshops" (la tabla) en la @Query, falla al arrancar: JPQL usa el nombre de la entidad, Workshop.
- "Java" y "java" salen como dos categorías distintas, porque distinct compara el texto exacto.

## Verlo y practicarlo en el repo

Ver solo lo que cambia en este ejercicio:

```bash
git show ejercicio-17
```

Practicarlo desde cero, sin la solución:

```bash
git switch -c practica-17 base
```

Comparar lo que escribiste con la solución:

```bash
git diff ejercicio-17
```

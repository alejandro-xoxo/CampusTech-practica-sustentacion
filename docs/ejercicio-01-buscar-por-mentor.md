# Ejercicio 1: Buscar talleres por mentor

**Tipo:** Ruta nueva que consulta · **Nivel:** Fácil · **Etiqueta en el repo:** `ejercicio-1`

> Esta solución parte **solo del código del equipo** (etiqueta `base`). No usa nada de los otros ejercicios: aquí es la única función nueva.

## Qué te piden

> «Quiero buscar los talleres de un mentor escribiendo parte de su nombre, sin importar mayúsculas.»

| Ruta | Quién puede | Respuestas |
|---|---|---|
| `GET /api/workshops/search?mentor=ana` | ADMIN y USER | 200, 400 (falta mentor), 401 |

## La idea en una frase

Una consulta derivada hace la búsqueda en la base, el service convierte cada taller en su respuesta y el controller expone la ruta.

## Cómo funciona, paso a paso

1. El navegador o Swagger llama a GET /api/workshops/search?mentor=ana con el token.
2. El filtro JWT lee el token y le dice a Spring quién es el usuario y su rol.
3. SecurityConfig deja pasar la petición, porque GET /api/workshops/* ya es para ADMIN y USER.
4. El controller recibe el texto en @RequestParam. Si falta, Spring responde 400 antes de entrar.
5. El service llama al repositorio y convierte cada taller con toResponse, que calcula los cupos.
6. El repositorio ejecuta un SELECT con LIKE y sin importar mayúsculas, que Spring arma con el nombre del método.
7. El controller responde 200 con la lista. Si nadie coincide, la lista viene vacía, no es un error.

## Archivos que tocas, en este orden

| Orden | Archivo | |
|---|---|---|
| 1 | `repository/WorkshopRepository.java` | Se modifica |
| 2 | `service/WorkshopService.java` | Se modifica |
| 3 | `controller/WorkshopController.java` | Se modifica |

## El código, archivo por archivo

### 1. WorkshopRepository.java

Ruta: `repository/WorkshopRepository.java`

Spring lee el nombre del método y arma la consulta: Containing es LIKE '%texto%' e IgnoreCase compara sin mayúsculas. No escribes SQL.

```java
    // EJERCICIO 1: buscar talleres por mentor.
    // Containing = LIKE '%texto%'; IgnoreCase = sin importar mayúsculas.
    List<Workshop> findByMentorNameContainingIgnoreCase(String mentorName);
```

### 2. WorkshopService.java

Ruta: `service/WorkshopService.java`

El service usa el repositorio y reutiliza toResponse, el método privado que ya convierte un Workshop en WorkshopResponse con los cupos calculados.

```java
    // EJERCICIO 1: buscar talleres por mentor. Reutiliza toResponse, que ya calcula los cupos.
    public List<WorkshopResponse> searchByMentor(String mentor) {
        return workshopRepository.findByMentorNameContainingIgnoreCase(mentor.trim())
                .stream()
                .map(this::toResponse)
                .toList();
    }
```

### 3. WorkshopController.java

Ruta: `controller/WorkshopController.java`

La ruta nueva. @RequestParam toma el ?mentor= de la URL y es obligatorio por defecto. Va antes de getById para que se lea mejor, aunque Spring ya prefiere la ruta fija.

```java
    // EJERCICIO 1: buscar talleres por mentor. GET /api/workshops/search?mentor=ana
    // Spring prefiere la ruta fija /search antes que /{id}.
    // El permiso ya existe en SecurityConfig: GET /api/workshops/* es para ADMIN y USER.
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @Operation(summary = "Search workshops by mentor",
            description = "Returns the workshops whose mentor name contains the given text, ignoring case.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matching workshops"),
            @ApiResponse(responseCode = "400", description = "Missing mentor parameter"),
            @ApiResponse(responseCode = "401", description = "Unauthenticated")
    })
    public ResponseEntity<List<WorkshopResponse>> searchByMentor(@RequestParam String mentor) {
        return ResponseEntity.ok(workshopService.searchByMentor(mentor));
    }
```

## Cómo probarlo en Swagger

Abre `http://localhost:8080/swagger-ui.html`, haz login en `POST /api/auth/login`, copia el token y pégalo en **Authorize**. Luego prueba cada caso:

| Haz esto | Debe salir |
|---|---|
| Token de USER y mentor=an | 200 con los talleres cuyo mentor contiene «an» |
| Sin el parámetro mentor | 400 con el formato común de errores |
| Un mentor que no existe | 200 con lista vacía [] |
| Sin token | 401 |

## Preguntas que te pueden hacer

| Pregunta | Respuesta |
|---|---|
| ¿Dónde está el SQL? | No hay: Spring arma la consulta con el nombre findByMentorNameContainingIgnoreCase. Es una consulta derivada. |
| ¿Por qué no tocaste SecurityConfig? | Porque la regla GET /api/workshops/* ya cubre /api/workshops/search para ADMIN y USER. |
| ¿Por qué /search no choca con /{id}? | Spring prefiere la ruta fija. Sin eso, intentaría convertir «search» en un número y fallaría con 400. |
| ¿Qué pasa si no encuentra nada? | Responde 200 con una lista vacía. Buscar sin resultados no es un error. |

## Cuidado con

- No escribas @Query para esto: la consulta derivada basta.
- Usa trim() para que « ana » encuentre lo mismo que «ana».

## Verlo y practicarlo en el repo

Ver solo lo que cambia en este ejercicio:

```bash
git show ejercicio-1
```

Practicarlo desde cero, sin la solución:

```bash
git switch -c practica-1 base
```

Comparar lo que escribiste con la solución:

```bash
git diff ejercicio-1
```

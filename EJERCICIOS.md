# Práctica para la sustentación

Este repo parte del código del equipo, [CampusTech Mentorship](https://github.com/fcaguileraj7-camp/CampusTech_mentorship) en el commit `7a984fb`, y trae 21 funciones nuevas resueltas, una por ejercicio. Sirve para practicar la sustentación, en la que se pide añadir una función escrita a mano.

**Cada ejercicio es independiente.** Todos parten del código del equipo (etiqueta `base`) y ninguno usa nada de otro: cada uno es, por sí solo, la única función nueva. Por eso la rama `main` no tiene soluciones. Cada solución está en su etiqueta, de `ejercicio-1` a `ejercicio-21`, y cada línea nueva lleva el comentario `// EJERCICIO N`.

Cada ejercicio tiene su documento en la carpeta [`docs`](docs). El documento explica qué piden, cómo funciona paso a paso, el código archivo por archivo con el porqué, cómo probarlo en Swagger y las preguntas que te pueden hacer.

> **Probadas:** cada solución se compiló con Java 21 y pasa las 25 pruebas del equipo (`./gradlew test`). Además, cada ruta nueva se probó con la aplicación arrancada y una base de datos en memoria: con token de ADMIN, de USER y sin token, revisando las respuestas 200, 201, 204, 400, 401, 403, 404 y 409 de su documento.

## Los ejercicios

| N.º | Documento | Ruta | Quién | Tipo | Nivel |
|---|---|---|---|---|---|
| 1 | [Buscar talleres por mentor](docs/ejercicio-01-buscar-por-mentor.md) | `GET /api/workshops/search?mentor=ana` | ADMIN y USER | Ruta nueva que consulta | Fácil |
| 2 | [Listar los usuarios](docs/ejercicio-02-listar-usuarios.md) | `GET /api/users` | Solo ADMIN | Ruta nueva que consulta | Fácil |
| 3 | [Próximos talleres](docs/ejercicio-03-proximos-talleres.md) | `GET /api/workshops/upcoming` | ADMIN y USER | Ruta nueva que consulta | Medio |
| 4 | [Eliminar un taller sin inscritos](docs/ejercicio-04-eliminar-taller.md) | `DELETE /api/workshops/{id}` | Solo ADMIN | Ruta nueva que modifica datos | Medio |
| 5 | [Agregar el lugar del taller](docs/ejercicio-05-campo-lugar.md) | `Las de crear (POST) y editar (PUT) que ya existen` | Solo ADMIN, como ya está | Campo nuevo en todas las capas | Difícil |
| 6 | [Mi perfil](docs/ejercicio-06-mi-perfil.md) | `GET /api/users/me` | ADMIN y USER | Ruta nueva que consulta | Fácil |
| 7 | [Ver un usuario por id](docs/ejercicio-07-usuario-por-id.md) | `GET /api/users/{id}` | Solo ADMIN | Ruta nueva que consulta | Fácil |
| 8 | [Talleres que todavía tienen cupo](docs/ejercicio-08-talleres-con-cupo.md) | `GET /api/workshops/available` | ADMIN y USER | Ruta nueva que consulta | Fácil |
| 9 | [Resumen de talleres por estado](docs/ejercicio-09-resumen-por-estado.md) | `GET /api/workshops/summary` | Solo ADMIN | Ruta nueva que consulta, con DTO nuevo | Medio |
| 10 | [Máximo 3 inscripciones activas por usuario](docs/ejercicio-10-maximo-inscripciones.md) | `POST /api/workshops/{id}/enroll (ya existe)` | Solo USER, como ya está | Regla nueva en una función que ya existe | Medio |
| 11 | [No repetir título a la misma fecha y hora](docs/ejercicio-11-titulo-repetido.md) | `POST /api/workshops (ya existe)` | Solo ADMIN, como ya está | Regla nueva en una función que ya existe | Medio |
| 12 | [Talleres entre dos fechas](docs/ejercicio-12-rango-de-fechas.md) | `GET /api/workshops/between?from=2027-01-01T00:00:00&to=2027-03-31T23:59:59` | ADMIN y USER | Ruta nueva que consulta, con parámetros de fecha | Medio |
| 13 | [Cancelar solo hasta 24 horas antes](docs/ejercicio-13-cancelar-24-horas.md) | `DELETE /api/workshops/{id}/enroll (ya existe)` | Solo USER, como ya está | Regla nueva en una función que ya existe | Medio |
| 14 | [Cambiar mi contraseña](docs/ejercicio-14-cambiar-contrasena.md) | `PATCH /api/users/me/password` | ADMIN y USER | Ruta nueva que modifica datos, con DTO nuevo | Difícil |
| 15 | [Cambiar el rol de un usuario](docs/ejercicio-15-cambiar-rol.md) | `PATCH /api/users/{id}/role` | Solo ADMIN | Ruta nueva que modifica datos, con DTO nuevo | Medio |
| 16 | [Catálogo por páginas](docs/ejercicio-16-catalogo-por-paginas.md) | `GET /api/workshops/page?page=0&size=5` | ADMIN y USER | Ruta nueva que consulta, con paginación | Medio |
| 17 | [Lista de categorías](docs/ejercicio-17-lista-de-categorias.md) | `GET /api/workshops/categories` | ADMIN y USER | Ruta nueva que consulta, con @Query | Fácil |
| 18 | [El ADMIN quita a un inscrito](docs/ejercicio-18-quitar-inscrito.md) | `DELETE /api/workshops/{workshopId}/enrollments/{userId}` | Solo ADMIN | Ruta nueva que modifica datos, con dos ids en la ruta | Medio |
| 19 | [Un taller finalizado o cancelado ya no cambia de estado](docs/ejercicio-19-estados-finales.md) | `PATCH /api/workshops/{id}/status (ya existe)` | Solo ADMIN, como ya está | Regla nueva en una función que ya existe | Fácil |
| 20 | [Filtrar por categoría sin importar mayúsculas](docs/ejercicio-20-categoria-sin-mayusculas.md) | `GET /api/workshops?category=java (ya existe)` | ADMIN y USER, como ya está | Cambio en una función que ya existe | Fácil |
| 21 | [Capacidad máxima de 100 cupos](docs/ejercicio-21-capacidad-maxima-100.md) | `POST /api/workshops y PUT /api/workshops/{id} (ya existen)` | Solo ADMIN, como ya está | Validación nueva en un DTO (400) | Fácil |

Hay tres tipos de pedido. Practica al menos uno de cada uno:

- **Ruta nueva que consulta:** 1, 2, 3, 6, 7, 8, 9, 12, 16 (por páginas) y 17 (con `@Query`).
- **Regla nueva en una función que ya existe (409):** 10, 11, 13 y 19. No hay que crear rutas: solo encontrar el lugar correcto en el service.
- **Ruta nueva que modifica datos:** 4 (borrar), 5 (campo nuevo, todas las capas), 14 (contraseña con BCrypt), 15 (cambiar el rol) y 18 (el ADMIN quita a un inscrito).
- **Cambiar o validar lo que ya existe:** 20 (renombrar una consulta y arreglar quien la llama) y 21 (una validación que da 400).

## Cómo ver cada solución

Ver solo lo que cambia en un ejercicio:

```bash
git show ejercicio-4
```

Ponerte en la solución para correrla:

```bash
git switch --detach ejercicio-4
```

Volver a `main`:

```bash
git switch main
```

## Cómo practicar a mano

1. Crea una rama desde el código sin soluciones:

   ```bash
   git switch -c practica-4 base
   ```

2. Lee solo «Qué te piden» en el documento del ejercicio. Apunta en un papel la ruta, el rol, la respuesta y los errores.
3. Escribe la solución tú, sin copiar y pegar y con el autocompletado de IA apagado. Date 25 minutos.
4. Arranca el backend y pruébala en Swagger con la tabla «Cómo probarlo».
5. Compara lo que escribiste con la solución:

   ```bash
   git diff ejercicio-4
   ```

6. Borra lo que escribiste y repite:

   ```bash
   git checkout .
   ```

## La receta, en el orden en que se construye

1. **Entiende el pedido:** la ruta, el método, el rol, la respuesta y los errores. Busca una función parecida en el repo.
2. **Modelo:** solo si hay un dato nuevo, con `@Column`. Si la tabla ya tiene filas, no uses `nullable = false`.
3. **Repositorio:** una consulta derivada (`findBy...`, `countBy...`, `existsBy...`) o una `@Query`.
4. **DTO:** lo que entra lleva validaciones; lo que sale nunca lleva la contraseña.
5. **Service:** las reglas. Usa `ResourceNotFoundException` para el 404, `BusinessRuleException` para el 409, y `@Transactional` si escribe.
6. **Controller:** la ruta, `@PreAuthorize`, `@Valid` si recibe un cuerpo, y el código correcto: `ok` (200), `status(HttpStatus.CREATED)` (201) o `noContent()` (204).
7. **Permisos:** la regla en `SecurityConfig`, antes de `anyRequest`. Las rutas específicas van antes que las generales.
8. **Reinicia el backend y prueba en Swagger.**

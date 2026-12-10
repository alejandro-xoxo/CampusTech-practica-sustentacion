# Práctica para la sustentación

Este repo parte del código del equipo, [CampusTech Mentorship](https://github.com/fcaguileraj7-camp/CampusTech_mentorship) en el commit `7a984fb`, y le añade 5 funciones nuevas: una por ejercicio. Sirve para practicar la sustentación, en la que se pide añadir una función escrita a mano.

Cada ejercicio es un commit con su **etiqueta** (`ejercicio-1` a `ejercicio-5`), y cada línea nueva del código lleva el comentario `// EJERCICIO N`.

> **Ojo:** estas soluciones se escribieron siguiendo el estilo del código del equipo, pero no se compilaron, porque el equipo donde se hicieron no tenía Java. Antes de confiar en ellas, corre `./gradlew test` dentro de `backend`.

## Los ejercicios

| Etiqueta | Qué pide | Ruta | Quién | Respuestas | Archivos |
|---|---|---|---|---|---|
| `ejercicio-1` | Buscar talleres por mentor | `GET /api/workshops/search?mentor=ana` | ADMIN y USER | 200, 400, 401 | `WorkshopRepository`, `WorkshopService`, `WorkshopController` |
| `ejercicio-2` | Listar los usuarios | `GET /api/users` | Solo ADMIN | 200, 401, 403 | `UserService`, `UserController`, `SecurityConfig` |
| `ejercicio-3` | Próximos talleres, del más cercano al más lejano | `GET /api/workshops/upcoming` | ADMIN y USER | 200, 401 | `WorkshopRepository`, `WorkshopService`, `WorkshopController` |
| `ejercicio-4` | Eliminar un taller sin inscritos | `DELETE /api/workshops/{id}` | Solo ADMIN | 204, 401, 403, 404, 409 | `WorkshopService`, `WorkshopController`, `SecurityConfig` |
| `ejercicio-5` | Agregar el lugar del taller (campo nuevo) | Las de crear y editar | Solo ADMIN | 201, 200, 400 | `Workshop`, `WorkshopRequest`, `WorkshopResponse`, `WorkshopService`, `frontend/workshops.js` |

Van de fácil a difícil. El 4 es el más completo, porque reúne regla de negocio, candado, 204 y permisos. El 5 toca todas las capas, incluido el frontend.

## Cómo buscar cada solución

Ver solo lo que cambió en un ejercicio:

```bash
git show ejercicio-4
```

Encontrar todas las líneas de un ejercicio en el código:

```bash
git grep -n "EJERCICIO 4"
```

Ver lo que cambió entre dos ejercicios:

```bash
git diff ejercicio-3 ejercicio-4
```

Listar las etiquetas:

```bash
git tag -n
```

## Cómo practicar a mano

1. Crea una rama desde el código sin soluciones:

   ```bash
   git switch -c practica base
   ```

2. Lee solo la fila del ejercicio en la tabla de arriba. Apunta en un papel la ruta, el rol, la respuesta y los errores.
3. Escribe la solución tú, sin copiar y pegar y con el autocompletado de IA apagado. Date 25 minutos.
4. Arranca el backend y pruébala en Swagger (`http://localhost:8080/swagger-ui.html`). Prueba el caso bueno, sin token (401), con el otro rol (403) y cada error.
5. Compara con la solución:

   ```bash
   git diff ejercicio-3 ejercicio-4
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
7. **Permisos:** la regla en `SecurityConfig`, antes de `anyRequest`.
8. **Reinicia el backend y prueba en Swagger.**

> **Instalación en Linux, paso a paso y sin Docker:** [INSTALACION.md](INSTALACION.md).

> **Repo de práctica para la sustentación.** Las soluciones de los 14 ejercicios están en [EJERCICIOS.md](EJERCICIOS.md), cada una con su etiqueta (`ejercicio-1` a `ejercicio-14`).

# CampusTech_mentorship

Plataforma de talleres y mentorías técnicas. El backend es una API REST con Java 21, Spring Boot, Gradle, Spring Data JPA y PostgreSQL. El frontend se sirve por separado y usa HTML, CSS y JavaScript con `fetch`.

El backend recibe DTOs en los controladores, aplica las reglas de negocio en los servicios y guarda usuarios, talleres e inscripciones mediante repositorios JPA. Spring Security controla el acceso por rol con JWT. El cliente estático gestiona la sesión y consume la API desde un origen permitido por CORS.

## Arranque local

1. Instala un JDK 21 y arranca PostgreSQL. En `psql` o en pgAdmin, con tu cuenta de desarrollo, ejecuta `CREATE DATABASE campustech_mentorship;`.
2. Desde la raíz, configura la conexión. Copia la plantilla y reemplaza `${DB_USER}` y `${DB_PASSWORD}` por los valores locales. Ajusta el puerto si tu instalación usa uno distinto de `5432`.

   ```powershell
   cd backend
   Copy-Item .\src\main\resources\application-example.properties .\application-local.properties
   ```

   En Linux o macOS usa `cp src/main/resources/application-example.properties application-local.properties` desde `backend/`. También puedes configurar `DB_URL`, `DB_USER` y `DB_PASSWORD` en el entorno. Usa `jdbc:postgresql://localhost:5432/campustech_mentorship` como `DB_URL` para una instalación local en el puerto predeterminado.

3. En `backend/`, ejecuta `.\gradlew.bat bootRun` en Windows o `bash ./gradlew bootRun` en Linux o macOS. Spring Boot inicia en el puerto `8080`. JPA crea las tablas y `DataInitializer` crea el primer administrador en una base vacía. El [esquema de PostgreSQL](database/schema.sql) documenta la estructura generada por JPA. El arranque normal crea esa estructura automáticamente.
4. Abre `frontend/` como carpeta en Live Server, sírvela en el puerto `5500` y entra en [la aplicación](http://127.0.0.1:5500/index.html). Los orígenes admitidos incluyen `http://127.0.0.1:5500` y `http://localhost:5500`. Usa las credenciales locales del administrador para crear los usuarios de prueba desde **Gestión de usuarios**.

## Contrato de la API

Las peticiones con cuerpo usan JSON. Las rutas protegidas reciben `Authorization: Bearer <token>`. Los roles en las respuestas son `ADMIN` y `USER`. Spring Security aplica las autoridades `ROLE_ADMIN` y `ROLE_USER`.

| Método y ruta | Acceso | Respuesta exitosa |
|---|---|---|
| `POST /api/auth/login` | Público | `200`, sesión con JWT y datos de usuario |
| `POST /api/users` | `ADMIN` | `201`, usuario creado |
| `GET /api/workshops` | `ADMIN`, `USER` | `200`, lista de talleres. Admite los filtros opcionales `status` y `category` |
| `GET /api/workshops/{id}` | `ADMIN`, `USER` | `200`, detalle del taller |
| `POST /api/workshops` | `ADMIN` | `201`, taller creado |
| `PUT /api/workshops/{id}` | `ADMIN` | `200`, taller actualizado |
| `PATCH /api/workshops/{id}/status` | `ADMIN` | `200`, taller con el estado actualizado |
| `POST /api/workshops/{workshopId}/enroll` | `USER` | `201`, inscripción creada |
| `DELETE /api/workshops/{workshopId}/enroll` | `USER` | `204`, cancelación confirmada |
| `GET /api/enrollments/my` | `USER` | `200`, lista de inscripciones del usuario autenticado |
| `GET /api/workshops/{workshopId}/enrollments` | `ADMIN` | `200`, lista de asistentes del taller |

### Usuarios y sesión

El login recibe `email` y `password`. En caso de éxito, responde con un cuerpo como el siguiente.

```json
{
  "token": "jwt-de-ejemplo",
  "tokenType": "Bearer",
  "email": "participante@example.com",
  "name": "Participante de ejemplo",
  "role": "USER"
}
```

La creación de usuarios recibe `name`, `email`, `password` y `role`. Devuelve `id`, `name`, `email` y `role`.

**Administrador inicial de evaluación local.** Si la base no tiene ningún `ADMIN`, el backend crea uno con el correo `admin@campustech.local` y la contraseña `Admin12345*`. Para un entorno compartido, define `ADMIN_EMAIL`, `ADMIN_PASSWORD` y `ADMIN_NAME` antes del primer arranque. El JWT dura 120 minutos. Define `JWT_SECRET` con al menos 32 caracteres para conservar la validez de los tokens al reiniciar. Por defecto, el backend genera una clave temporal en cada arranque.

El frontend guarda el token y los datos del usuario en `localStorage` mediante `frontend/session.js`. Para llamar una ruta protegida, importa `readSession()` y pasa `readSession()?.token` a `apiRequest` en la opción `token`. Un `401` para el token de la sesión activa devuelve al usuario al login. Un `403` conserva la sesión y devuelve el mensaje de permisos al módulo que hizo la petición.

### Navegación del frontend

`frontend/navigation.js` muestra las secciones disponibles para el rol de la sesión. El catálogo es la vista inicial. Cada módulo renderiza su contenido dentro de la sección correspondiente en `frontend/index.html`.

| Sección | Roles | Contenedor |
|---|---|---|
| Catálogo de talleres | `ADMIN`, `USER` | `#workshops-content` |
| Mis inscripciones | `USER` | `#enrollments-content` |
| Gestión de usuarios | `ADMIN` | `#users-content` |

La navegación controla qué opciones se muestran en pantalla. El backend valida el JWT y el permiso de cada petición.

### Talleres e inscripciones

Para crear o editar un taller se envían `title`, `description`, `mentorName`, `category`, `scheduledAt` y `maxCapacity`. La fecha del taller se representa en hora local de Colombia, por ejemplo `2027-02-18T15:30:00`. El catálogo devuelve la capacidad y los cupos disponibles de cada taller.

```json
{
  "id": 1,
  "title": "Introducción a Spring Boot",
  "description": "Práctica de una API REST con JPA",
  "mentorName": "Mentor de ejemplo",
  "category": "Spring Boot",
  "scheduledAt": "2027-02-18T15:30:00",
  "maxCapacity": 12,
  "availableSpots": 3,
  "status": "PROGRAMADO"
}
```

El taller nace en `PROGRAMADO`. El cambio de estado recibe `status`, con uno de los valores `PROGRAMADO`, `EN_CURSO`, `FINALIZADO` o `CANCELADO`. Inscripción y cancelación requieren `PROGRAMADO`. La inscripción obtiene el usuario del JWT y el taller de la ruta. Las inscripciones y las ediciones bloquean la fila del taller durante la transacción. Dos solicitudes por el último cupo producen una sola inscripción, y reducir la capacidad por debajo de las inscripciones existentes devuelve `409`.

La creación de una inscripción y cada elemento de «Mis inscripciones» devuelven el siguiente formato.

```json
{
  "id": 7,
  "enrolledAt": "2027-02-17T08:30:00",
  "workshop": {
    "id": 1,
    "title": "Introducción a Spring Boot",
    "scheduledAt": "2027-02-18T15:30:00",
    "status": "PROGRAMADO"
  }
}
```

El listado de asistentes devuelve `enrollmentId`, `userId`, `name`, `email` y `enrolledAt` por fila.

### Errores y documentación interactiva

El frontend muestra el `message` del backend. La API responde con `400` para datos inválidos, `401` para fallo de acceso por credenciales o token, `403` para permisos insuficientes, `404` para recursos inexistentes, `409` para conflictos de negocio y `500` para errores inesperados. Una inscripción sin cupo disponible se devuelve así.

```json
{
  "timestamp": "2027-02-17T13:30:00Z",
  "status": 409,
  "error": "Conflict",
  "message": "El taller ya no tiene cupos disponibles.",
  "path": "/api/workshops/1/enroll"
}
```

Abre [Swagger UI](http://localhost:8080/swagger-ui.html), ejecuta `POST /api/auth/login` y pega el JWT devuelto en **Authorize**. Las operaciones protegidas usan el esquema `bearerAuth`. Consulta también la [especificación OpenAPI](http://localhost:8080/v3/api-docs).

`SecurityConfig` conecta los errores de autenticación y permisos con el `HandlerExceptionResolver` de Spring MVC. `GlobalExceptionHandler` usa el mismo formato JSON para esos errores y para los errores de negocio y validación.

## Convención de idioma

- **Código y API en inglés.** Usa nombres en inglés para paquetes, clases, métodos, variables, comentarios del código, rutas y claves JSON. Por ejemplo, `WorkshopController`, `findAvailableSpots`, `maxCapacity` y `/api/workshops`.
- **Swagger en inglés.** Redacta en inglés los nombres de las etiquetas y los resúmenes y descripciones de operaciones y respuestas. Por ejemplo, `Workshops`, `List workshops` y `Workshop not found`.
- **Textos para el usuario en español.** Escribe en español los títulos, etiquetas, botones, formularios, validaciones, confirmaciones y mensajes de error que se muestran en la aplicación. También va en español el valor del campo `message` que el frontend muestra al usuario.
- **Estados del taller según el enunciado.** Usa `PROGRAMADO`, `EN_CURSO`, `FINALIZADO` y `CANCELADO` como valores del contrato de la API.

## Equipo y ramas

| Integrante | Módulo | Rama |
|---|---|---|
| [Alberth Santiago](#alberth-santiago) | Talleres y catálogo | `feat/alberth-talleres` |
| [Miguel Alejandro](#miguel-alejandro) | Usuarios y seguridad | `feat/miguel-usuarios` |
| [Juan Pablo](#juan-pablo) | Inscripciones, asistentes y cupos | `feat/juan-inscripciones` |
| [Fabian Camilo](#fabian-camilo) | Base común, login, sesión e integración | `feat/fabian-frontend` |

### Flujo de trabajo con Git

1. Integramos la base inicial en `develop` mediante el primer Pull Request.
2. Una vez integrada la base, cada integrante parte de `develop` actualizado y trabaja en la rama indicada en la tabla. Cada integrante publica avances con commits pequeños y descriptivos.
3. Los Pull Requests de los módulos apuntan a `develop`. Allí revisamos los cambios y probamos cómo funcionan juntos.
4. Cuando el sistema completo esté validado, abrimos el Pull Request de `develop` a `main` para entregar la versión funcional. Las cuatro ramas individuales deben seguir visibles en GitHub al momento de la entrega.

El registro de asistencia con IA está en [AI_USAGE.md](AI_USAGE.md).

## Recorrido para la sustentación

Ejecuta las pruebas con `.\gradlew.bat test` en Windows o `bash ./gradlew test` en Linux o macOS, desde `backend/`. Las pruebas automáticas usan H2 para los escenarios de persistencia. Para demostrar los cupos con PostgreSQL, usa la aplicación conectada a tu base local.

### Alberth Santiago

Explica `WorkshopRequest`, `WorkshopService` y `WorkshopRepository`. Como `ADMIN`, crea un taller con un cupo, edítalo y muéstralo en los filtros por estado y categoría. Déjalo en `PROGRAMADO` para la prueba de inscripciones. [PR de talleres](https://github.com/fcaguileraj7-camp/CampusTech_mentorship/pull/4)

### Miguel Alejandro

Explica la creación automática del administrador, los beans de autenticación y BCrypt, la validación del JWT y el acceso por rol. Desde **Gestión de usuarios**, crea dos cuentas `USER` para la demostración. Muestra un `401` sin token y un `403` cuando un `USER` intenta registrar una cuenta. [PR de usuarios y seguridad](https://github.com/fcaguileraj7-camp/CampusTech_mentorship/pull/6)

### Juan Pablo

Explica la relación entre `Enrollment`, `User` y `Workshop` y el bloqueo transaccional. Lanza dos solicitudes por el último cupo con las cuentas de prueba y muestra el `201` y el `409`. Consulta los asistentes como `ADMIN`, cancela como el usuario inscrito y comprueba que el otro puede tomar el cupo. [PR de inscripciones](https://github.com/fcaguileraj7-camp/CampusTech_mentorship/pull/7)

### Fabian Camilo

Muestra **Authorize** en Swagger y el cuerpo común de errores. En el navegador, recarga con sesión activa, cambia de cuenta en la misma pestaña y comprueba que «Mis inscripciones» muestra solo los datos de la cuenta activa. Explica cómo `api.js` y `session.js` manejan el JWT y cómo se conectan las vistas por rol. [PR de login](https://github.com/fcaguileraj7-camp/CampusTech_mentorship/pull/3) · [PR de navegación](https://github.com/fcaguileraj7-camp/CampusTech_mentorship/pull/5)

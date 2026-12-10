# Registro de asistencia con IA

Este registro documenta, por integrante, cómo usó el equipo las herramientas de IA durante el desarrollo de CampusTech Mentorship, como pide el enunciado: los agentes o modelos empleados, los prompts utilizados, los módulos o archivos intervenidos y las validaciones técnicas aplicadas.

Cada sección sigue la misma estructura:

1. **Relato del proceso**: cómo abordó el integrante su módulo con la IA.
2. **Implementado con IA**: qué produjo la herramienta y en qué archivos.
3. **Decisiones del integrante**: qué planteó, aprobó o pidió corregir.
4. **Validación**: qué se comprobó y con qué resultado.
5. **Pendiente**: lo que el registro aún no cubre.
6. **Prompts utilizados**: cada solicitud a la IA en formato profesional (contexto, tarea, restricciones, entregables y criterios de aceptación), en un bloque plegable.

## Resumen

| Integrante | Módulo | Herramientas | Rama y PR |
|---|---|---|---|
| [Fabian Camilo](#fabian-camilo) | Base común, login, sesión, navegación e integración | Codex (GPT-6) | `feat/fabian-frontend` · PR #1, #2, #3, #5, #10 y #11 |
| [Miguel Alejandro](#miguel-alejandro) | Usuarios y seguridad | Claude Code (Claude Opus 5.5) y la skill propia `auditar` | `feat/miguel-usuarios` · PR #6 |
| [Juan Pablo](#juan-pablo) | Inscripciones, asistentes y cupos | Claude Code (Claude Sonnet 5.5) | `feat/juan-inscripciones` · PR #7 |
| [Alberth Santiago](#alberth-santiago) | Talleres y catálogo | Amazon Q Developer | `feat/alberth-talleres` · PR #4 |

---

## Fabian Camilo

**Módulo:** base común, login, sesión, navegación por rol e integración final.
**Herramienta:** Codex (GPT-6), del 2026-12-01 al 2026-12-04.

### Relato del proceso

Fabian abrió el proyecto pidiendo a Codex que se contextualizara con el enunciado y con TodoList, el ejemplo visto en clase, con una condición explícita: no incluir temas que no se hubieran visto en clase salvo que fuera necesario. Con ese contexto, Codex propuso un reparto equitativo de los cuatro módulos, que Fabian ajustó para que cada integrante pudiera avanzar de forma independiente.

Después definió la base mínima del proyecto, apegada a los requerimientos y a la rúbrica, y fijó las reglas de trabajo del equipo: integración en `develop` y entrega a `main` solo cuando el sistema fuera funcional, inglés para todo lo técnico y español para lo que ve el usuario. Desarrolló su parte por tramos y pidió explicaciones detalladas de cada uno para prepararse para la sustentación. También preparó con antelación lo que el módulo de seguridad de Miguel necesitaba de la base.

Al final coordinó la integración del equipo y, antes de abrir el PR de entrega a `main`, pidió cotejar el sistema completo con el enunciado.

### Implementado con IA

- **Base del proyecto:** configuración de Gradle y PostgreSQL, entidades `User` y `Workshop` con sus repositorios y cliente estático con `fetch`. Se reutilizó el wrapper de Gradle de TodoList.
- **Documentación de equipo en `README.md`:** tareas, ramas y comprobaciones por integrante, flujo de PR hacia `develop` y `main`, y convención de idioma.
- **Tramo 1, manejo global de errores:** `ApiErrorResponse` y el paquete `exception`.
- **Tramo 1, errores de seguridad:** ampliación de `GlobalExceptionHandler` y Spring Security Core en `build.gradle`.
- **Tramo 2, Swagger:** Springdoc en `build.gradle` y `OpenApiConfig`.
- **Tramo 3, login y sesión:** formulario, sesión y manejo de expiración en `frontend/`.
- **Tramo 4, navegación por rol:** navegación en `frontend/` y contenedores documentados en `README.md`.
- **Corrección de «Mis inscripciones»** al cambiar de cuenta, en `frontend/app.js` y `frontend/enrollments.js`.
- **Preparación de la entrega:** se completaron `WorkshopController` y `README.md` y se exportó `database/schema.sql`.

### Decisiones del integrante

- Limitar el proyecto a los temas vistos en clase y tomar TodoList como referencia.
- Repartir el trabajo para que cada módulo pudiera avanzar de forma independiente.
- Empezar por una base mínima que siguiera al pie de la letra los requerimientos y la rúbrica.
- Usar `develop` como rama de integración y `main` solo para la versión funcional.
- Fijar la convención de idioma: técnico en inglés, interfaz en español.
- Avanzar por tramos, con una explicación detallada de cada uno para la sustentación.
- Cotejar el sistema con el enunciado antes de fusionar a `main`.

### Validación

- **Base:** `bootJar`, arranque y creación de tablas en PostgreSQL, plantilla local, ejemplos JSON y manejo de Bearer, `204` y errores con `fetch`.
- **Errores:** peticiones locales con `200`, `400`, `404`, `405`, `409` y `500`, y respuestas `401` y `403` de seguridad.
- **Swagger:** `bootJar`, `/swagger-ui.html`, Bearer JWT en `/v3/api-docs` y el login como ruta pública.
- **Login, sesión y navegación:** ambos roles, recarga, cierre de sesión y errores `401` y `403` en Chrome, con respuestas simuladas.
- **«Mis inscripciones»:** en Chrome y con PostgreSQL, el cambio entre dos usuarios, una respuesta atrasada de la primera cuenta, la cancelación y la recarga.
- **Entrega:** 24 pruebas de Gradle, las 11 operaciones de OpenAPI, CORS, el arranque con el administrador local y los cupos concurrentes en PostgreSQL. El esquema se restauró en una base vacía.

### Pendiente

- Registrar la validación del equipo sobre la base y el contrato de la API.

<details>
<summary>Ver prompts utilizados</summary>

**1. Contexto y reparto del trabajo**

```text
Contexto: Proyecto CampusTech Mentorship de Campuslands (Spring Boot). El enunciado completo
está en Requerimientos_proyecto.txt. Tomamos como referencia TodoList, el proyecto visto en clase.
Equipo de 4: Alberth Santiago, Miguel Alejandro, Juan Pablo y Fabian Camilo.

Tarea: Analiza el enunciado y propón un reparto equitativo del trabajo en cuatro módulos.

Restricciones:
- No incluyas temas que no se hayan visto en clase, salvo que el enunciado lo exija.
- Cada módulo debe poder avanzar de forma independiente, con dependencias mínimas.

Entregable: Tabla con integrante, módulo, rama, archivos principales y dependencias con otros módulos.

Criterio de aceptación: Cada requisito del enunciado queda asignado a un único responsable.
```

**2. Base mínima del proyecto**

```text
Tarea: Crea la base mínima del proyecto: configuración de Gradle y PostgreSQL, entidades User y
Workshop con sus repositorios y un cliente estático en HTML, CSS y JavaScript con fetch.

Restricciones:
- Solo lo esencial; cada integrante completará su módulo.
- Sigue al pie de la letra el enunciado y la rúbrica de evaluación.
- Reutiliza el wrapper de Gradle de TodoList.

Entregables: Proyecto que arranca, README con el arranque local y el contrato inicial de la API.

Criterios de aceptación: bootJar compila, la aplicación arranca contra PostgreSQL y crea las tablas.
```

**3. Guía por integrante en el README**

```text
Tarea: Documenta en README.md, para cada integrante, sus tareas, su rama, por dónde empezar y cómo
comprobar su entrega.

Criterio de aceptación: Cada sección coincide con el contrato de la API y con el enunciado.
```

**4. Flujo de ramas**

```text
Tarea: Define y documenta el flujo de Git del equipo según buenas prácticas de control de versiones.

Restricciones: Los módulos se integran en develop mediante PR; a main solo llega la versión
funcional validada, con un PR de develop a main.

Entregable: Sección "Flujo de trabajo con Git" en README.md.
```

**5. Convención de idioma**

```text
Tarea: Establece y documenta la convención de idioma del proyecto.

Reglas: Código, rutas, claves JSON y Swagger en inglés. Todo lo que ve el usuario (títulos,
botones, validaciones y el campo message de los errores) en español.

Criterio de aceptación: README.md incluye la regla con ejemplos, y los estados del taller usan los
valores del enunciado (PROGRAMADO, EN_CURSO, FINALIZADO, CANCELADO).
```

**6. Desarrollo por tramos con explicación**

```text
Tarea: Implementemos mi parte por tramos: (1) manejo global de errores, (2) Swagger,
(3) login y sesión, (4) navegación por rol.

Para cada tramo:
- Explica en detalle qué hace cada clase o módulo y por qué, para preparar la sustentación.
- Verifica el tramo antes de pasar al siguiente.

Criterios de aceptación:
- Errores: respuestas JSON uniformes para 400, 401, 403, 404, 409 y 500.
- Swagger: /swagger-ui.html con esquema Bearer JWT y el login como ruta pública.
- Frontend: sesión en localStorage; 401 devuelve al login y 403 conserva la sesión.
```

**7. Preparar lo que necesita el módulo de seguridad**

```text
Contexto: Miguel implementa JWT y Spring Security.

Tarea: Deja preparado en la base lo que su módulo necesita: errores de seguridad con el formato
común y la configuración de OpenAPI con Bearer.

Criterio de aceptación: Los 401 y 403 del filtro de seguridad usan el mismo JSON que el resto de
la API.
```

**8. Revisión final antes de la entrega**

```text
Tarea: Antes de abrir el PR de develop a main, coteja el sistema completo con el enunciado y la
rúbrica.

Incluye: completar lo que falte en controladores y README, exportar el esquema SQL y verificar
pruebas, OpenAPI, CORS, el administrador inicial y los cupos concurrentes en PostgreSQL.

Entregable: Lista de cumplimiento requisito por requisito y el PR de entrega con la verificación
realizada.
```

</details>

---

## Miguel Alejandro

**Módulo:** usuarios y seguridad.
**Herramientas:** Claude Code (Claude Opus 5.5) y la skill propia `auditar`, del 2026-12-04.

### Relato del proceso

Miguel abordó el módulo de usuarios y seguridad con Claude Code. Primero hizo que analizara el repositorio, el enunciado y las ramas del equipo para ubicar su parte y su relación con el `SecurityConfig` provisional que había dejado Alberth en `feat/alberth-talleres`. Con el plan aprobado, la IA implementó la autenticación JWT, el registro de usuarios por parte del administrador y el formulario de gestión de usuarios.

Antes de fusionar, Miguel auditó la rama con su skill propia `auditar`. La auditoría encontró tres problemas: el formulario no usaba el contenedor de la navegación por rol, las contraseñas de más de 72 bytes provocaban un error `500` en BCrypt y faltaban pruebas automáticas. Miguel decidió corregirlos antes de integrar. Después pidió cotejar el módulo con el enunciado, lo que llevó a cuatro ajustes de cumplimiento literal.

Cuando el equipo acordó el orden de integración, Miguel limitó la verificación a su módulo y comprobó que el PR #6 funcionaba sobre el `develop` actual. Con todos los módulos integrados, volvió a usar `auditar` sobre `develop` antes de la entrega a `main` y detectó un fallo de negocio en el módulo de talleres.

### Implementado con IA

- **Dependencias:** `spring-boot-starter-security` y JJWT 0.12.6 en `backend/build.gradle`.
- **JWT:** `security/JwtService`, `security/JwtAuthenticationFilter` y `security/AppUserDetailsService`, para emitir y validar el token y cargar el usuario por correo.
- **`config/SecurityConfig`:** BCrypt, `DaoAuthenticationProvider` y `AuthenticationManager` como `@Bean`, CORS, sesión sin estado, rutas públicas y reglas por método, ruta y rol para todo el contrato de la API. `AuthenticationEntryPoint` y `AccessDeniedHandler` usan el `HandlerExceptionResolver`, así que los `401` y `403` siguen el formato común de errores. Amplía el `SecurityConfig` provisional de `feat/alberth-talleres`.
- **`config/DataInitializer`:** `@Bean CommandLineRunner` que crea el primer `ADMIN` al arrancar.
- **API de usuarios:** `AuthController`, `AuthService`, `UserController`, `UserService`, los DTOs `LoginRequest`, `LoginResponse`, `CreateUserRequest` y `UserResponse`, y las consultas de `UserRepository`. Los controladores devuelven `ResponseEntity` (`200` y `201`).
- **Validación de datos:** `validation/MaxBytes` limita la contraseña a 72 bytes en `CreateUserRequest` y en el frontend. `LoginRequest` y `CreateUserRequest` quitan los espacios del correo antes de validar.
- **Frontend:** formulario «Crear usuario» dentro de `#users-content`, visible solo para `ADMIN`, en `frontend/users.js`, `frontend/index.html`, `frontend/app.js` y `frontend/styles.css`.
- **Configuración y documentación:** `application.properties`, `application-example.properties` y el acceso del administrador inicial en `README.md`.
- **Pruebas:** `spring-boot-starter-test` y las clases `JwtServiceTest`, `UserServiceTest` y `CreateUserRequestValidationTest`.

### Decisiones del integrante

- Aprobar el plan de implementación después del análisis del repositorio.
- Auditar la rama con la skill propia `auditar` antes de fusionar, y corregir los tres hallazgos en lugar de integrarlos.
- Cotejar el módulo con `Requerimientos_proyecto.txt`. De ahí salieron cuatro ajustes: `AuthenticationProvider` como `@Bean`, `CommandLineRunner` como `@Bean`, `ResponseEntity` en los controladores y permisos por ruta que distinguen `ADMIN` y `USER`.
- Dejar indicado en el PR #6 qué `SecurityConfig` conservar al integrar el PR #4 de Alberth.
- Limitar la verificación de la integración a su propio módulo, según el orden acordado por el equipo.
- Auditar `develop` antes de la entrega a `main`.

### Validación

**Durante el desarrollo**, con JDK 21 (Temurin) y PostgreSQL 17 en Docker:

- `gradlew test`: 12 pruebas, todas correctas.
- Al arrancar se crea el `ADMIN` inicial con la contraseña cifrada en BCrypt.
- El login devuelve `200` con el JWT, y `401` con contraseña incorrecta o correo inexistente.
- `POST /api/users` devuelve `401` sin token o con token inválido, `201` como `ADMIN`, `403` como `USER`, `409` con un correo repetido y `400` con datos inválidos.
- De dos solicitudes simultáneas con el mismo correo, solo una crea la cuenta (`201` y `409`).
- Una contraseña de 40 «ñ» (80 bytes) devuelve `400`. Una de 36 «ñ» (72 bytes) crea la cuenta y permite iniciar sesión.
- Matriz de permisos: sin token, todas las rutas protegidas devuelven `401`; con el rol equivocado, `403`.
- CORS acepta los puertos `5500` y `3000` y rechaza otros orígenes. Swagger publica el login sin seguridad.
- En el navegador: el `ADMIN` crea cuentas desde «Gestión de usuarios» y ve el aviso de correo repetido; el `USER` no ve la sección aunque abra `#users`.

**Integración del PR #6 en `develop`:** la rama no tenía conflictos con `develop`, pasaron las 12 pruebas y las 15 comprobaciones HTTP contra PostgreSQL 17 dieron el resultado esperado.

**Auditoría de `develop` antes de la entrega (PR #11):** pasaron las 24 pruebas. Veredicto CAMBIOS, por un hallazgo reproducido en PostgreSQL: `WorkshopService.update()` permite bajar `maxCapacity` por debajo de los inscritos (quedaron 2 inscritos con capacidad 1). Como sugerencias quedaron reabrir talleres finalizados, el `COUNT` por taller en el catálogo y el índice que falta en `enrollments.workshop_id`.

### Pendiente

- Registrar la revisión personal de Miguel sobre el código del módulo.
- El hallazgo de capacidad se resolvió en el [seguimiento de la auditoría](#seguimiento-de-la-auditoría).

<details>
<summary>Ver prompts utilizados</summary>

**1. Análisis del repositorio**

```text
Contexto: Repositorio de CampusTech Mentorship (Spring Boot) que comparto con Fabian, Alberth y
Juan Pablo. Mi módulo es "Usuarios y seguridad".

Tarea: Revisa README.md, Requerimientos_proyecto.txt, la rama develop y las ramas de mis
compañeros. Ubica mi módulo y sus dependencias, en particular el SecurityConfig provisional de
feat/alberth-talleres.

Entregable: Plan de implementación con archivos, dependencias y orden de trabajo, para aprobarlo
antes de empezar.
```

**2. Implementación del módulo**

```text
Tarea: Implementa el plan aprobado en la rama feat/miguel-usuarios:
- POST /api/auth/login con JWT (JJWT) y BCrypt.
- POST /api/users solo para ADMIN, con Bean Validation y 409 si el correo ya existe.
- SecurityConfig: sesión STATELESS, CSRF desactivado, CORS para el frontend y permisos por
  ruta y rol para todo el contrato.
- Creación automática del primer ADMIN al arrancar.
- Formulario "Crear usuario" en el panel de ADMIN.

Restricciones: DTOs, inyección por constructor, código en inglés y mensajes al usuario en español.
No modifiques los módulos de otros integrantes.

Criterios de aceptación: 200/401 en el login; 201/400/401/403/409 al crear usuarios; el USER no ve
el formulario.
```

**3. Auditoría antes de fusionar**

```text
Tarea: Audita la rama contra develop con mi skill "auditar": flujo de ramas, archivos sensibles,
errores, seguridad y cumplimiento del contrato.

Entregable: Informe con veredicto (APTO, CAMBIOS o BLOQUEA) y hallazgos verificados.
```

**4. Corrección de hallazgos**

```text
Tarea: Corrige los hallazgos de la auditoría:
1. Mover el formulario al contenedor #users-content de la navegación por rol.
2. Validar el límite de 72 bytes de BCrypt (backend y frontend) para evitar el error 500.
3. Añadir pruebas automáticas de JwtService, UserService y la validación de CreateUserRequest.

Criterio de aceptación: gradlew test pasa y se repiten las comprobaciones HTTP.
```

**5. Cotejo con el enunciado**

```text
Tarea: Compara el módulo con Requerimientos_proyecto.txt, punto por punto, y ajusta todo lo que el
enunciado pide de forma literal.

Entregable: Lista de requisitos con estado (cumple / ajustado) y la verificación después de cada
ajuste.
```

**6. Verificación de la integración**

```text
Contexto: El equipo acordó integrar primero el PR #6.

Tarea: Verifica solo mi módulo sobre el develop actual: conflictos, pruebas de Gradle y
comprobaciones HTTP contra PostgreSQL 17.

Restricción: No modifiques ramas de otros integrantes ni subas cambios.
```

**7. Auditoría de develop antes de la entrega**

```text
Tarea: Audita develop frente a main (PR #11) con mi skill "auditar", a nivel alto porque va a
producción académica (main).

Entregable: Informe con veredicto y cada hallazgo reproducido (por ejemplo, con PostgreSQL),
indicando a qué módulo y responsable corresponde.
```

</details>

---

## Juan Pablo

**Módulo:** inscripciones, asistentes y cupos.
**Herramienta:** Claude Code (Claude Sonnet 5.5), el 2026-12-04.

### Relato del proceso

Juan Pablo pidió a Claude Code que revisara el repositorio y desarrollara su módulo. La IA leyó el enunciado, `develop` y las ramas de talleres y seguridad para ubicar el módulo de inscripciones y su relación con el trabajo de Alberth y Miguel, y lo implementó en `feat/juan-inscripciones`, con el control de cupos concurrentes como requisito central.

Juan Pablo pidió instalar JDK 21 para ejecutar las pruebas en su entorno. Al final pidió confirmar que la entrega cubría todo lo asignado a su módulo, lo que llevó a compararla con su sección del `README.md` y a documentar lo que quedaba sin verificar.

### Implementado con IA

- **`model/Enrollment`:** `@ManyToOne` a `User` y `Workshop`, con restricción única por usuario y taller.
- **`repository/EnrollmentRepository`:** `existsByUserIdAndWorkshopId`, `countByWorkshopId`, `findByUserIdAndWorkshopId` y dos consultas `@Query` con `join fetch`. `UserRepository` recibe `findByEmail`.
- **`service/EnrollmentService`:** `@Transactional`, con bloqueo `PESSIMISTIC_WRITE` de la fila del taller para que dos solicitudes por el último cupo se ejecuten una detrás de otra. Los cupos se cuentan desde las inscripciones, así que cancelar los libera.
- **`controller/EnrollmentController`:** las cuatro rutas del contrato, con `ResponseEntity` (`201` y `204`) y documentación de Swagger en inglés. Los DTOs `EnrollmentResponse` y `AttendeeResponse` son `record`.
- **Frontend:** vista «Mis inscripciones», botones «Inscribirme» y «Cancelar inscripción», y «Ver asistentes» para `ADMIN`, en `frontend/enrollments.js`, `frontend/index.html` y `frontend/styles.css`.

### Decisiones del integrante

- Ejecutar las pruebas en su propio entorno con JDK 21.
- Comprobar la entrega contra su sección del `README.md` y dejar documentado lo no verificado.

### Validación

- `gradlew test`: 11 pruebas correctas.
- `EnrollmentServiceTest` (9 pruebas): inscripción correcta, duplicado, cupo lleno, taller en `EN_CURSO`, `FINALIZADO` o `CANCELADO`, taller inexistente, cancelación, cancelar sin estar inscrito y cancelar fuera de `PROGRAMADO`.
- `EnrollmentConcurrencyTest` (2 pruebas, con H2 en memoria): 8 usuarios piden a la vez el único cupo y solo se crea una inscripción; cancelar libera el cupo, el listado de asistentes lo refleja y otro usuario puede tomarlo. Al quitar el bloqueo a propósito, la primera prueba falla.
- Los controladores con JWT, PostgreSQL y el navegador no se pudieron probar en su rama, porque la seguridad y el catálogo aún no estaban en `develop`. Después se verificaron en la integración: dos peticiones por el último cupo dieron `201` y `409` en PostgreSQL, y cancelar liberó el cupo (ver la entrega en la sección de Fabian).

### Pendiente

- Registrar la revisión personal de Juan Pablo sobre el código del módulo.

<details>
<summary>Ver prompts utilizados</summary>

**1. Análisis e implementación del módulo**

```text
Contexto: Repositorio de CampusTech Mentorship. Mi módulo es "Inscripciones, asistentes y cupos"
(sección Juan Pablo del README).

Tarea: Revisa develop y las ramas de talleres (Alberth) y seguridad (Miguel). Después implementa
en feat/juan-inscripciones:
- Entidad Enrollment (User y Workshop) con restricción única por usuario y taller.
- POST y DELETE /api/workshops/{id}/enroll, GET /api/enrollments/my y
  GET /api/workshops/{id}/enrollments.
- Frontend: "Inscribirme", "Cancelar inscripción", "Mis inscripciones" y "Ver asistentes" (ADMIN).

Restricciones: Servicio @Transactional; inscripción y cancelación atómicas aunque haya solicitudes
simultáneas; usuario tomado del JWT.

Criterios de aceptación: 409 en duplicado, cupo lleno o taller fuera de PROGRAMADO; cancelar libera
el cupo; dos solicitudes por el último cupo producen una sola inscripción.
```

**2. Pruebas en el entorno local**

```text
Tarea: Prepara JDK 21 en mi entorno y ejecuta gradlew test.

Incluye: pruebas unitarias de las reglas de negocio y una prueba de concurrencia por el último cupo.

Entregable: Resultado de las pruebas y lista de lo que no se pudo verificar todavía.
```

**3. Verificación contra el README**

```text
Tarea: Compara la entrega con mi sección del README ("Comprueba tu entrega") y dime qué está
cubierto, qué no está verificado y qué falta en AI_USAGE.md.
```

</details>

---

## Alberth Santiago

**Módulo:** talleres y catálogo.
**Herramienta:** Amazon Q Developer. Fecha registrada en la entrada original: 2025-07-14.

### Relato del proceso

Alberth planteó su módulo con un prompt estructurado en nueve fases. La primera era obligatoria: analizar la arquitectura existente antes de modificar ningún archivo y sin tocar los módulos de otros integrantes. A partir de ese análisis, la IA implementó los talleres en el backend y el catálogo en el frontend, y Alberth dejó prevista desde el principio la coordinación con el módulo de inscripciones de Juan Pablo para calcular los cupos disponibles.

En la integración resolvió los conflictos con `develop` en dos rondas. Primero conservó el login, la sesión y la navegación de Fabian y montó el catálogo en su contenedor. Después, tras los PR de Miguel y Juan Pablo, conservó el `SecurityConfig` completo de Miguel y dejó `WorkshopService` con un solo constructor que recibe el repositorio de inscripciones.

### Implementado con IA

- **DTOs:** `WorkshopRequest` con Bean Validation, `WorkshopStatusRequest` para el cambio de estado y `WorkshopResponse` con `availableSpots`.
- **`service/WorkshopService`:** lógica de negocio, con un solo constructor que recibe `EnrollmentRepository` para calcular `availableSpots`.
- **`controller/WorkshopController`:** endpoints REST con `@PreAuthorize`, `@Tag`, `@Operation` y `@ApiResponses` en inglés.
- **`config/OpenApiConfig`:** bean de OpenAPI unificado con la versión de `develop` y el esquema Bearer JWT global.
- **Cambios en el backend existente:** setters de los campos editables en `Workshop.java`; `findByStatus`, `findByCategory` y `findByStatusAndCategory` en `WorkshopRepository`; Spring Security Core y Springdoc 3.2.1 en `build.gradle`; y las propiedades de SpringDoc en `application.properties`, unidas a las de JWT, admin y CORS de Miguel.
- **Frontend:** `frontend/workshops.js` con catálogo, filtros, detalle, formularios para `ADMIN` y cambio de estado, adaptado a `readSession()`; y `frontend/workshops-init.js`, que con un `MutationObserver` monta el catálogo cuando el panel se hace visible y lo refresca al cambiar de sesión.
- **Integración:** resolución de los conflictos de merge con `develop` (PR #4, PR #6 y PR #7) en `index.html`, `styles.css`, `SecurityConfig`, `application.properties` y este registro.

### Decisiones del integrante

- Exigir un análisis de la arquitectura existente antes de cualquier cambio, sin modificar los módulos de otros integrantes.
- Coordinar `availableSpots` con el módulo de inscripciones de Juan Pablo.
- En la integración: conservar el login, la sesión y la navegación de Fabian; adoptar el `SecurityConfig` de Miguel; y dejar `WorkshopService` con un solo constructor.
- Traducir al inglés las descripciones de Swagger, según la convención del equipo.

### Validación

- Revisión manual de que los campos de `Workshop.java` coinciden con los DTOs generados.
- Verificación de las firmas de `apiRequest` y `readSession` antes de usarlas en `workshops.js`.
- Verificación de la estructura de `app.js` y `navigation.js` de Fabian para integrar el catálogo.
- La compilación no se pudo ejecutar en el entorno del agente porque no había `JAVA_HOME`. Después se verificó en la entrega: 24 pruebas de Gradle y las 11 operaciones de OpenAPI (ver la entrega en la sección de Fabian).

### Pendiente

- Confirmar en la entrada original la fecha de esta sesión.
- Marcar como hechas las comprobaciones de la «Revisión humana pendiente» original: el catálogo montado en `#workshops-content` tras el login y los botones de inscripción en las tarjetas.

<details>
<summary>Ver prompts utilizados</summary>

**1. Prompt estructurado del módulo (nueve fases)**

```text
Contexto: Repositorio de CampusTech Mentorship. Mi módulo es "Talleres y catálogo".

Fase 1 (obligatoria): Analiza la arquitectura existente (entidades, repositorios, api.js,
session.js, navigation.js, app.js) antes de modificar ningún archivo.
Fase 2: Implementa los DTOs WorkshopRequest (Bean Validation, fecha futura, capacidad positiva),
WorkshopStatusRequest y WorkshopResponse con availableSpots.
Fase 3: Implementa WorkshopService (crear, consultar, filtrar por estado o categoría, editar y
cambiar el estado).
Fase 4: Implementa WorkshopController con permisos por rol.
Fase 5: Integra Spring Security sin reemplazar el trabajo de otros integrantes.
Fase 6: Documenta los endpoints con SpringDoc (Swagger en inglés).
Fase 7: Crea workshops.js con catálogo, filtros, detalle, formularios de ADMIN y cambio de estado.
Fase 8: Coordina con el módulo de inscripciones (Juan Pablo) el cálculo de availableSpots.
Fase 9: Actualiza AI_USAGE.md.

Restricción: No modifiques los módulos de otros integrantes.

Criterios de aceptación: Un ADMIN crea, edita y cambia el estado de un taller; ambos roles lo
consultan; el catálogo filtra y muestra la capacidad total y los cupos disponibles.
```

**2. Integración con develop**

```text
Tarea: Actualiza mi rama desde develop después de los PR #6 y #7 y resuelve los conflictos:
- Conserva el login, la sesión y la navegación de Fabian.
- Conserva el SecurityConfig completo de Miguel.
- Deja WorkshopService con un solo constructor que use el repositorio de inscripciones de Juan Pablo.

Criterio de aceptación: Compila, pasan las pruebas y el catálogo carga al recargar la página y se
actualiza al cambiar de cuenta.
```

</details>

## Seguimiento de la auditoría

**2026-12-04 · Fabián Camilo · Codex (GPT-6).** Solicitud «ajustalo y deja ya todo en main». Codex corrigió la reducción de capacidad en `WorkshopService`, compartió el bloqueo de `WorkshopRepository` con `EnrollmentService` y documentó la respuesta `409` en `WorkshopController` y `README.md`. Actualizó las pruebas existentes y agregó la regresión HTTP en `EnrollmentApiTest`.

**Validación.** Pasaron 25 pruebas de Gradle. En PostgreSQL, una reducción por debajo de las inscripciones devolvió `409` y conservó los datos. Se verificó que igualar la capacidad al número de inscritos es válido y que 12 pares de peticiones simultáneas de edición e inscripción conservaron la capacidad requerida. Swagger documentó el `409`.

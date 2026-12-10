# Ejercicio 5: Agregar el lugar del taller

**Tipo:** Campo nuevo en todas las capas · **Nivel:** Difícil · **Etiqueta en el repo:** `ejercicio-5`

> Esta solución parte **solo del código del equipo** (etiqueta `base`). No usa nada de los otros ejercicios: aquí es la única función nueva.

## Qué te piden

> «Cada taller debe tener un lugar: un salón o un enlace de reunión. Es opcional y de máximo 200 caracteres.»

| Ruta | Quién puede | Respuestas |
|---|---|---|
| `Las de crear (POST) y editar (PUT) que ya existen` | Solo ADMIN, como ya está | 201 y 200 con el campo location; 400 si pasa de 200 caracteres |

## La idea en una frase

El dato viaja por todas las capas: la entidad (la columna), el DTO de entrada (con su validación), el DTO de salida y el service, que lo copia de uno a otro. Y si lo piden, el frontend.

## Cómo funciona, paso a paso

1. Al arrancar, JPA ve el atributo nuevo en Workshop y agrega la columna location a la tabla workshops.
2. El ADMIN crea o edita un taller y manda location en el JSON.
3. @Valid revisa @Size(max = 200). Si se pasa, 400 diciendo que revises location.
4. El service copia location de la petición a la entidad con setLocation.
5. Al responder, toResponse pasa location a WorkshopResponse y el JSON lo incluye.
6. En el frontend, el formulario tiene el campo Lugar y las tarjetas lo muestran.

## Archivos que tocas, en este orden

| Orden | Archivo | |
|---|---|---|
| 1 | `model/Workshop.java` | Se modifica |
| 2 | `dto/WorkshopRequest.java` | Se modifica |
| 3 | `dto/WorkshopResponse.java` | Se modifica |
| 4 | `service/WorkshopService.java` | Se modifica |
| 5 | `frontend/workshops.js` | Se modifica |

## El código, archivo por archivo

### 1. Workshop.java

Ruta: `model/Workshop.java`

La columna nueva. Sin nullable = false, porque la tabla ya tiene filas: una columna obligatoria nueva haría fallar el arranque. No se cambia el constructor, porque las pruebas lo usan con 6 datos.

```java
    // EJERCICIO 5: campo nuevo, opcional. Sin nullable = false: la tabla ya tiene filas y una
    // columna obligatoria nueva haría fallar el arranque. JPA la crea sola por ddl-auto=update.
    @Column(length = 200)
    private String location;

    // EJERCICIO 5: no se cambia el constructor porque las pruebas lo usan con 6 datos.
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
```

### 2. WorkshopRequest.java

Ruta: `dto/WorkshopRequest.java`

Lo que entra, con su validación. @Size ya está importado en este archivo.

```java
    // EJERCICIO 5: opcional, máximo 200 caracteres. Si se pasa, responde 400 nombrando location.
    @Size(max = 200)
    private String location;
    // EJERCICIO 5
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
```

### 3. WorkshopResponse.java

Ruta: `dto/WorkshopResponse.java`

Lo que sale. Un atributo, un parámetro más al final del constructor y su getter: Jackson usa el getter para ponerlo en el JSON.

```java
private String location; // EJERCICIO 5

// en el constructor, un parámetro más al final:
... int availableSpots, WorkshopStatus status, String location) {
    ...
    this.location = location; // EJERCICIO 5
}

public String getLocation() { return location; } // EJERCICIO 5
```

### 4. WorkshopService.java

Ruta: `service/WorkshopService.java`

El service copia el dato en create y en update, y lo pasa al crear la respuesta. Como cambió el constructor de WorkshopResponse, toResponse tiene que pasar el dato nuevo.

```java
// create: después de new Workshop(...)
workshop.setLocation(request.getLocation()); // EJERCICIO 5

// update: junto a los otros setters
workshop.setLocation(request.getLocation()); // EJERCICIO 5

// toResponse: el nuevo dato al final
return new WorkshopResponse(
        w.getId(), w.getTitle(), w.getDescription(), w.getMentorName(),
        w.getCategory(), w.getScheduledAt(), w.getMaxCapacity(), available, w.getStatus(),
        w.getLocation() // EJERCICIO 5
);
```

### 5. workshops.js

Ruta: `frontend/workshops.js`

Si piden verlo en pantalla: el campo en el formulario, enviarlo al guardar, cargarlo al editar y mostrarlo en las tarjetas.

```javascript
// formulario
<label>Lugar (opcional)<input name="location" type="text" maxlength="200" /></label>

// al guardar
location: form.querySelector("[name=location]").value.trim() || null,

// al editar
form.querySelector("[name=location]").value = workshop?.location ?? "";

// en las tarjetas
<dt>Lugar</dt><dd>${esc(w.location || "Por definir")}</dd>
```

## Cómo probarlo en Swagger

Abre `http://localhost:8080/swagger-ui.html`, haz login en `POST /api/auth/login`, copia el token y pégalo en **Authorize**. Luego prueba cada caso:

| Haz esto | Debe salir |
|---|---|
| Crear un taller con "location": "Salón 3" | 201 y location en la respuesta |
| location de 201 caracteres | 400 «Revisa los siguientes campos: location.» |
| Editar el taller y cambiar el lugar | 200 con el lugar nuevo |
| DBeaver, tabla workshops | Aparece la columna location |

## Preguntas que te pueden hacer

| Pregunta | Respuesta |
|---|---|
| ¿Quién crea la columna? | JPA al arrancar, por ddl-auto=update. No se escribe SQL. |
| ¿Por qué no es obligatoria? | La tabla ya tiene filas sin ese dato. Una columna NOT NULL nueva haría fallar el arranque. |
| ¿Por qué no cambiaste el constructor de Workshop? | Las pruebas lo usan con 6 datos. Con un setter no se rompe nada. |
| ¿Por qué tocar tres clases para un solo dato? | Cada capa tiene su trabajo: la entidad guarda, el DTO de entrada valida y el de salida decide qué se muestra. |

## Cuidado con

- Si agregas el parámetro al constructor de WorkshopResponse y no lo pasas en toResponse, no compila.
- Reinicia el backend para que JPA cree la columna.

## Verlo y practicarlo en el repo

Ver solo lo que cambia en este ejercicio:

```bash
git show ejercicio-5
```

Practicarlo desde cero, sin la solución:

```bash
git switch -c practica-5 base
```

Comparar lo que escribiste con la solución:

```bash
git diff ejercicio-5
```

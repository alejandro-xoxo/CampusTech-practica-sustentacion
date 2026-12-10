# Ejercicio 20: Filtrar por categoría sin importar mayúsculas

**Tipo:** Cambio en una función que ya existe · **Nivel:** Fácil · **Etiqueta en el repo:** `ejercicio-20`

> Esta solución parte **solo del código del equipo** (etiqueta `base`). No usa nada de los otros ejercicios: aquí es la única función nueva.

## Qué te piden

> «Hoy, si filtras por "java", no sale el taller de "Java". El filtro debe encontrarlo igual, aunque haya espacios de más.»

| Ruta | Quién puede | Respuestas |
|---|---|---|
| `GET /api/workshops?category=java (ya existe)` | ADMIN y USER, como ya está | 200, 401 |

## La idea en una frase

Se cambian dos consultas derivadas para que terminen en IgnoreCase, y el service quita los espacios del texto antes de buscar.

## Cómo funciona, paso a paso

1. Swagger llama a GET /api/workshops?category=%20java%20 (con espacios).
2. El service quita los espacios. Si queda vacío, se toma como si no hubiera filtro.
3. La consulta con IgnoreCase compara sin importar mayúsculas.
4. Se responde 200 con los talleres de "Java".

## Archivos que tocas, en este orden

| Orden | Archivo | |
|---|---|---|
| 1 | `repository/WorkshopRepository.java` | Se modifica |
| 2 | `service/WorkshopService.java` | Se modifica |

## El código, archivo por archivo

### 1. WorkshopRepository.java

Ruta: `repository/WorkshopRepository.java`

Solo cambia el final del nombre: IgnoreCase. Spring arma la consulta comparando en minúsculas.

```java
    // EJERCICIO 20: IgnoreCase compara sin importar mayúsculas.
    List<Workshop> findByCategoryIgnoreCase(String category);

    // EJERCICIO 20: IgnoreCase se aplica a la categoría; el estado es un enum y se compara igual que antes.
    List<Workshop> findByStatusAndCategoryIgnoreCase(WorkshopStatus status, String category);
```

### 2. WorkshopService.java

Ruta: `service/WorkshopService.java`

Se limpia el texto al entrar y se llaman los métodos con su nombre nuevo. Si no los cambias aquí, el proyecto no compila.

```java
    public List<WorkshopResponse> findAll(WorkshopStatus status, String category) {
        List<Workshop> workshops;
        // EJERCICIO 20: quita espacios. Si queda vacío, es como si no hubiera filtro.
        if (category != null) {
            category = category.trim();
            if (category.isEmpty()) {
                category = null;
            }
        }

        if (status != null && category != null) {
            workshops = workshopRepository.findByStatusAndCategoryIgnoreCase(status, category); // EJERCICIO 20
        } else if (status != null) {
            workshops = workshopRepository.findByStatus(status);
        } else if (category != null) {
            workshops = workshopRepository.findByCategoryIgnoreCase(category); // EJERCICIO 20
        } else {
            workshops = workshopRepository.findAll();
        }
```

## Cómo probarlo en Swagger

Abre `http://localhost:8080/swagger-ui.html`, haz login en `POST /api/auth/login`, copia el token y pégalo en **Authorize**. Luego prueba cada caso:

| Haz esto | Debe salir |
|---|---|
| category=Java | 200 con los talleres de Java, como antes |
| category=java | 200 con los mismos talleres |
| category=%20JAVA%20 (con espacios) | 200 con los mismos talleres |
| category=java&status=PROGRAMADO | 200 con los de Java que están programados |
| category= (vacío) | 200 con todo el catálogo |

## Preguntas que te pueden hacer

| Pregunta | Respuesta |
|---|---|
| ¿Qué hace IgnoreCase? | Spring compara los dos textos pasados a minúsculas (con lower en SQL). |
| ¿Por qué hubo que cambiar el service? | El método cambió de nombre. Si no se actualiza la llamada, no compila. |
| ¿Por qué no usaste Containing? | Eso buscaría partes del texto ("av" encontraría "Java"). Aquí se pide la categoría exacta. |

## Cuidado con

- Busca todos los lugares que llaman al método viejo antes de renombrarlo.
- Escribe IgnoreCase justo después del campo al que se aplica.

## Verlo y practicarlo en el repo

Ver solo lo que cambia en este ejercicio:

```bash
git show ejercicio-20
```

Practicarlo desde cero, sin la solución:

```bash
git switch -c practica-20 base
```

Comparar lo que escribiste con la solución:

```bash
git diff ejercicio-20
```

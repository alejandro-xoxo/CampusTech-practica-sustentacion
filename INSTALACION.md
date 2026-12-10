# Instalar y ejecutar CampusTech Mentorship en Linux

Todo corre en tu computador, sin Docker: PostgreSQL instalado en el sistema, el backend con Gradle y el frontend con un servidor local.

Al terminar vas a tener:

- PostgreSQL en el puerto `5432`, con la base `campustech_mentorship`.
- El backend en `http://localhost:8080`, con Swagger en `http://localhost:8080/swagger-ui.html`.
- El frontend en `http://127.0.0.1:5500/index.html`.

Los comandos están para **Ubuntu o Debian** (`apt`) y para **Arch Linux** (`pacman`). Usa solo los de tu sistema. Si no sabes cuál tienes:

```bash
cat /etc/os-release
```

La línea `ID=` dice `ubuntu`, `debian` o `arch`.

## 1. Instalar los programas

Necesitas cuatro cosas:

| Programa | Para qué |
|---|---|
| Git | Descargar el repositorio |
| JDK 21 | Compilar y ejecutar el backend (Java 21) |
| PostgreSQL | La base de datos |
| Python 3 | Servir el frontend en el puerto 5500 (casi siempre ya viene instalado) |

Gradle **no** se instala: el proyecto trae `gradlew`, que descarga la versión correcta la primera vez.

### Ubuntu o Debian

Actualiza la lista de paquetes del sistema:

```bash
sudo apt update
```

Instala Git, Java 21, PostgreSQL y Python:

```bash
sudo apt install -y git openjdk-21-jdk postgresql python3
```

- `openjdk-21-jdk` es Java 21 completo (con el compilador, no solo para ejecutar).
- `postgresql` instala el servidor y lo deja corriendo solo.
- `-y` responde «sí» a la confirmación.

**Si tu sistema dice que `openjdk-21-jdk` no existe** (pasa en Debian 12 y en Ubuntu viejos), instala Temurin 21 desde el repositorio oficial de Adoptium:

```bash
sudo apt install -y wget gpg
```

```bash
wget -qO - https://packages.adoptium.net/artifactory/api/gpg/key/public | gpg --dearmor | sudo tee /etc/apt/trusted.gpg.d/adoptium.gpg > /dev/null
```

```bash
echo "deb https://packages.adoptium.net/artifactory/deb $(awk -F= '/^VERSION_CODENAME/{print $2}' /etc/os-release) main" | sudo tee /etc/apt/sources.list.d/adoptium.list
```

```bash
sudo apt update && sudo apt install -y temurin-21-jdk
```

El primer comando instala las herramientas para descargar la llave, el segundo guarda la llave que firma los paquetes, el tercero agrega el repositorio para tu versión del sistema y el último instala Java 21.

### Arch Linux

Instala Git, Java 21, PostgreSQL y Python:

```bash
sudo pacman -S --needed git jdk21-openjdk postgresql python
```

`--needed` salta lo que ya tengas instalado.

Si tienes varias versiones de Java, elige la 21 como la predeterminada:

```bash
sudo archlinux-java set java-21-openjdk
```

En Arch, PostgreSQL se instala **sin base inicial**. Créala una sola vez:

```bash
sudo -u postgres initdb --locale=C.UTF-8 --encoding=UTF8 -D /var/lib/postgres/data
```

`initdb` prepara la carpeta donde PostgreSQL guarda los datos. Se ejecuta como el usuario `postgres`, que es el dueño de esa carpeta.

Arranca PostgreSQL y déjalo encendido cada vez que prendas el computador:

```bash
sudo systemctl enable --now postgresql
```

`enable` lo deja activado al arrancar el sistema, y `--now` lo enciende ya.

### Comprobar la instalación

```bash
java -version
```

Debe decir `21`. Si dice otra versión, en Ubuntu elige la 21 con `sudo update-alternatives --config java`, y en Arch con el comando `archlinux-java` de arriba.

```bash
systemctl status postgresql --no-pager
```

Debe decir `active`. Si no, enciéndelo con `sudo systemctl enable --now postgresql`.

## 2. Preparar la base de datos

PostgreSQL crea un usuario administrador llamado `postgres`. Ponle una contraseña, porque el backend se conecta con usuario y contraseña:

```bash
sudo -u postgres psql -c "ALTER USER postgres PASSWORD 'postgres';"
```

- `sudo -u postgres` ejecuta el comando como el usuario `postgres` del sistema, que puede entrar sin contraseña.
- `psql -c "..."` ejecuta una sola orden SQL y sale.
- Aquí la contraseña queda como `postgres`. Es solo para tu computador; si pones otra, úsala también en el paso 4.

Crea la base vacía del proyecto:

```bash
sudo -u postgres createdb campustech_mentorship
```

Solo se crea la base. **Las tablas las crea Spring Boot** la primera vez que arranca, por `spring.jpa.hibernate.ddl-auto=update`.

Comprueba que puedes entrar con la contraseña, igual que lo hará el backend:

```bash
psql -h localhost -U postgres -d campustech_mentorship -c "SELECT 1;"
```

Responde con un `1`. `-h localhost` entra por la red local, que es como entra Java. En Ubuntu te pide la contraseña (`postgres`). En Arch puede entrar sin pedirla, porque `initdb` deja las conexiones locales sin contraseña; para tu computador está bien.

## 3. Descargar el proyecto

Ve a tu carpeta de documentos (o a la que prefieras):

```bash
cd ~/Documents
```

Descarga el repositorio:

```bash
git clone https://github.com/alejandro-xoxo/CampusTech-practica-sustentacion.git
```

Entra a la carpeta:

```bash
cd CampusTech-practica-sustentacion
```

Si prefieres el repositorio original del equipo, usa `https://github.com/fcaguileraj7-camp/CampusTech_mentorship.git` y entra a `CampusTech_mentorship`. Los pasos siguientes son iguales.

## 4. Configurar la conexión a la base

El backend lee un archivo `application-local.properties` dentro de `backend/`. Ese archivo está en `.gitignore`, así que tu contraseña nunca se sube a GitHub.

Entra a `backend`:

```bash
cd backend
```

Crea el archivo con los datos de tu base:

```bash
cat > application-local.properties <<'EOF'
spring.datasource.url=jdbc:postgresql://localhost:5432/campustech_mentorship
spring.datasource.username=postgres
spring.datasource.password=postgres

# Clave fija para que el token siga sirviendo al reiniciar (mínimo 32 caracteres)
app.jwt.secret=clave-local-de-desarrollo-campustech-2026
EOF
```

- `cat > archivo <<'EOF' ... EOF` escribe todo lo que está entre las dos marcas `EOF` dentro del archivo.
- `spring.datasource.url` dice dónde está la base: en este computador (`localhost`), puerto `5432`, base `campustech_mentorship`.
- `username` y `password` son los del paso 2. Si pusiste otra contraseña, cámbiala aquí.
- `app.jwt.secret` es la clave con la que se firman los tokens. Sin ella, el backend inventa una en cada arranque y los tokens dejan de servir al reiniciar.

Revisa que quedó bien:

```bash
cat application-local.properties
```

> El archivo tiene que estar en `backend/`, al lado de `build.gradle`, y el backend se arranca **desde `backend/`**. Si no, no lo encuentra y falla con un error de conexión.

## 5. Arrancar el backend

Desde `backend/`:

```bash
./gradlew bootRun
```

- `./gradlew` es el Gradle que trae el proyecto. La primera vez descarga Gradle y todas las dependencias, y tarda varios minutos.
- `bootRun` compila y arranca Spring Boot.

Está listo cuando ves líneas como estas:

```text
Initial ADMIN created: admin@campustech.local
Tomcat started on port 8080
```

Deja esa terminal abierta: si la cierras o presionas `Ctrl + C`, el backend se apaga.

Comprueba que responde, desde **otra** terminal:

```bash
curl -s -o /dev/null -w "%{http_code}\n" http://localhost:8080/swagger-ui.html
```

Debe imprimir `200` o `302`. También puedes abrir `http://localhost:8080/swagger-ui.html` en el navegador.

El administrador inicial es `admin@campustech.local` con la contraseña `Admin12345*`. Se crea solo si la base no tiene ningún ADMIN.

## 6. Abrir el frontend

En **otra** terminal, ve a la carpeta del frontend:

```bash
cd ~/Documents/CampusTech-practica-sustentacion/frontend
```

Sírvelo en el puerto 5500:

```bash
python3 -m http.server 5500 --bind 127.0.0.1
```

- `python3 -m http.server` es un servidor web sencillo que viene con Python.
- `5500` es el puerto que el backend acepta por CORS. Con otro puerto, el navegador bloquea las llamadas.
- `--bind 127.0.0.1` lo deja visible solo en tu computador.

Abre en el navegador `http://127.0.0.1:5500/index.html` y entra con `admin@campustech.local` y `Admin12345*`.

> No abras `index.html` con doble clic: la dirección empieza por `file://` y el navegador bloquea las llamadas al backend por CORS.

Si usas VS Code, la extensión **Live Server** también sirve: abre la carpeta `frontend`, clic derecho en `index.html` y **Open with Live Server**. Usa el puerto 5500 por defecto.

## 7. Ejecutar las pruebas

Desde `backend/`:

```bash
./gradlew test
```

Deben pasar las **25 pruebas** del proyecto original. No necesitan PostgreSQL: usan una base H2 en memoria.

Si falla alguna, el informe con el detalle queda en `backend/build/reports/tests/test/index.html`:

```bash
xdg-open build/reports/tests/test/index.html
```

## 8. Probar un ejercicio de práctica

Los ejercicios resueltos están en etiquetas. Para ponerte en uno, por ejemplo el 4, desde la carpeta del repo:

```bash
git switch --detach ejercicio-4
```

Detén el backend con `Ctrl + C` y vuelve a arrancarlo con `./gradlew bootRun` desde `backend/`: los cambios en Java solo se ven al reiniciar.

Para volver al código del equipo, sin ninguna solución:

```bash
git switch --detach base
```

## 9. Ver la base de datos (opcional)

Sin instalar nada más, con `psql`. Lista las tablas:

```bash
psql -h localhost -U postgres -d campustech_mentorship -c "\dt"
```

Deben aparecer `users`, `workshops` y `enrollments` después del primer arranque del backend.

Ver los usuarios y comprobar que la contraseña se guarda cifrada:

```bash
psql -h localhost -U postgres -d campustech_mentorship -c "SELECT id, email, role, password_hash FROM users;"
```

`password_hash` debe empezar por `$2a$`: es BCrypt.

Si prefieres una ventana con tablas, instala **DBeaver Community**:

- Ubuntu: `sudo snap install dbeaver-ce`
- Arch: `sudo pacman -S dbeaver`

Crea una conexión **PostgreSQL** con host `localhost`, puerto `5432`, base `campustech_mentorship`, usuario `postgres` y contraseña `postgres`. La primera vez, DBeaver ofrece descargar el driver: acepta.

## 10. Si algo falla

| Mensaje | Qué significa | Qué hacer |
|---|---|---|
| `password authentication failed for user "postgres"` | La contraseña de `application-local.properties` no es la de PostgreSQL | Repite el comando `ALTER USER` del paso 2 y revisa el archivo |
| `Connection to localhost:5432 refused` | PostgreSQL está apagado | `sudo systemctl enable --now postgresql` |
| `database "campustech_mentorship" does not exist` | No se creó la base | `sudo -u postgres createdb campustech_mentorship` |
| `Could not resolve placeholder 'DB_URL'` | El backend no encontró `application-local.properties` | Arranca desde `backend/` y revisa que el archivo esté ahí |
| `Port 8080 was already in use` | Ya hay un backend corriendo | Ciérralo con `Ctrl + C`, o busca quién usa el puerto con `ss -ltnp \| grep 8080` |
| `Cannot find a Java installation ... languageVersion=21` | Java no es la versión 21 | Revisa `java -version` y elige la 21 (paso 1) |
| `./gradlew: Permission denied` | El archivo perdió el permiso de ejecución | `chmod +x gradlew` |
| En el navegador, un error de CORS | El frontend no está en el puerto 5500 o se abrió con `file://` | Sírvelo con el comando del paso 6 |

## 11. Para la sustentación sin internet

El proyecto funciona sin internet: el frontend no carga nada de afuera, Swagger viene dentro del backend y PostgreSQL corre en tu computador. Lo único que necesita internet es la **primera vez** que arrancas, porque Gradle descarga su propia versión y todas las librerías del proyecto. Por eso todo esto se hace **antes**, con internet, en el mismo computador donde vas a presentar.

### Con internet, el día anterior

1. Haz completos los pasos 1 a 6 de esta guía en ese computador.

2. Trae también las etiquetas de los ejercicios y la rama con los documentos. Desde la carpeta del repo:

   ```bash
   git fetch --all --tags
   ```

   ```bash
   git switch ejercicios-independientes
   ```

   Así tienes en tu computador las 21 soluciones (`git show ejercicio-4` funciona sin internet) y la carpeta `docs` con un documento por ejercicio.

3. Descarga todo lo que usa Gradle, también lo de las pruebas. Desde `backend/`:

   ```bash
   ./gradlew build
   ```

   `build` compila, corre las 25 pruebas y arma el programa. Al terminar, Gradle y todas las librerías quedan guardados en `~/.gradle`, y no los vuelve a descargar.

4. Si usas DBeaver, conéctate una vez a la base: la primera conexión descarga el driver de PostgreSQL.

5. Si usas VS Code, instala antes la extensión **Live Server**. Si no, usa el servidor de Python del paso 6, que no necesita nada.

### Comprueba sin internet que todo arranca

Apaga el wifi o desconecta el cable, y desde `backend/`:

```bash
./gradlew bootRun --offline
```

`--offline` le dice a Gradle que no intente descargar nada y use solo lo que ya tiene guardado. Si arranca y ves `Tomcat started on port 8080`, estás listo.

Prueba también las pruebas sin internet:

```bash
./gradlew test --offline
```

Si alguna librería no estaba guardada, Gradle falla con un mensaje que dice `offline mode`. Vuelve a conectarte, repite `./gradlew build` y prueba de nuevo.

### Plan B: el backend sin Gradle

Puedes dejar el backend armado en un solo archivo `.jar`, que corre solo con Java. Con internet, desde `backend/`:

```bash
./gradlew bootJar
```

El archivo queda en `build/libs/`. Para verlo:

```bash
ls build/libs/
```

El día de la sustentación, desde `backend/` (para que encuentre `application-local.properties`):

```bash
java -jar build/libs/CampusTech_mentorship-0.0.1-SNAPSHOT.jar
```

En `build/libs/` también aparece un archivo que termina en `-plain.jar`: ese no sirve para arrancar, usa el otro. Ojo: el `.jar` trae el código del momento en que lo armaste. Si después cambias el código, como al hacer el ejercicio que te pidan, tienes que volver a arrancar con `./gradlew bootRun --offline`.

### Git sin internet

Git guarda todo el historial en tu computador, dentro de la carpeta oculta `.git`. Por eso casi todo funciona sin internet. Solo fallan los comandos que hablan con GitHub.

| Funciona sin internet | Para qué |
|---|---|
| `git status` | Ver qué archivos cambiaste |
| `git diff` | Ver las líneas que cambiaste |
| `git add .` y `git commit -m "mensaje"` | Guardar tu trabajo en el historial |
| `git log --oneline` | Ver el historial |
| `git switch -c feat/mi-funcion` | Crear una rama para tu trabajo |
| `git switch main` o `git switch --detach base` | Cambiar de rama o de versión |
| `git show ejercicio-4` | Ver una solución |
| `git diff ejercicio-4` | Comparar tu trabajo con una solución |
| `git checkout .` | Borrar lo que no has guardado y empezar de nuevo |
| `git tag` | Ver las etiquetas de los ejercicios |

| Necesita internet | Qué hacer sin internet |
|---|---|
| `git clone` | Clona el repo antes, el día anterior |
| `git fetch`, `git pull` | Hazlos antes; sin internet usas lo que ya descargaste |
| `git push` | Haz `git commit` igual: queda guardado en tu computador y lo subes con `git push` cuando vuelvas a tener internet |

Si en la sustentación te piden trabajar en una rama y hacer commit, puedes hacerlo completo sin internet:

```bash
git switch -c feat/eliminar-taller
```

```bash
git add .
```

```bash
git commit -m "feat: eliminar un taller sin inscritos"
```

```bash
git log --oneline -3
```

El último comando muestra tu commit arriba de todo: así compruebas que quedó guardado.

Si el computador de la sustentación es otro, configura una sola vez tu nombre y correo para los commits. Esto tampoco necesita internet:

```bash
git config --global user.name "Tu Nombre"
```

```bash
git config --global user.email "tu-correo@ejemplo.com"
```

### Lo que no va a funcionar sin internet

- Los enlaces a GitHub, y `git clone`, `git fetch`, `git pull` y `git push`. Usa `git show ejercicio-N` y los documentos de la carpeta `docs`, que ya están en tu computador.
- Descargar o instalar programas o extensiones.
- Cualquier dependencia nueva que agregues a `build.gradle` durante la sustentación. Los ejercicios no necesitan ninguna.

### Lista para el día

| Revisa | Comando |
|---|---|
| PostgreSQL encendido | `systemctl status postgresql --no-pager` |
| Java 21 | `java -version` |
| El backend arranca sin internet | `./gradlew bootRun --offline` |
| El frontend abre | `python3 -m http.server 5500 --bind 127.0.0.1` en `frontend/` |
| Las soluciones están | `git tag` muestra `ejercicio-1` a `ejercicio-21` |
| Los documentos están | `ls docs` en la rama `ejercicios-independientes` |

## Resumen: arrancar todo otra vez

Cuando ya está instalado, cada vez que quieras trabajar:

1. Comprueba que PostgreSQL está encendido: `systemctl status postgresql --no-pager`.
2. Terminal 1, el backend: `cd ~/Documents/CampusTech-practica-sustentacion/backend` y luego `./gradlew bootRun --offline` (o sin `--offline` si tienes internet).
3. Terminal 2, el frontend: `cd ~/Documents/CampusTech-practica-sustentacion/frontend` y luego `python3 -m http.server 5500 --bind 127.0.0.1`.
4. Abre `http://127.0.0.1:5500/index.html`.

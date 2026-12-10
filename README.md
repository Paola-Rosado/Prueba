# Proyecto Final de Pruebas de Calidad de Software (`Prueba-Calidad`)

Proyecto académico desarrollado en **Java 17** con **Maven** para automatizar pruebas **unitarias (Mockito)**, **de integración (DBUnit + MySQL 8.0 en Docker)** y **funcionales (Selenium WebDriver 4.54.0 + Google Chrome)**.

---

## 1. Objetivo de las pruebas

* **Pruebas unitarias (`UsuarioServicioTest`):** validar la lógica de negocio de `UsuarioServicio` aislando `UsuarioDAO` mediante mocks de Mockito (sin conexión real a base de datos).
* **Pruebas de integración (`UsuarioServicioIntegracionTest`):** validar la interacción real entre `UsuarioServicio`, `UsuarioDAO` y MySQL 8.0 en Docker comparando conjuntos de datos reales contra archivos XML mediante DBUnit.
* **Pruebas funcionales (`UsuarioFuncionalTest`):** validar los flujos de extremo a extremo sobre la aplicación web [https://mern-crud-mpfr.onrender.com/](https://mern-crud-mpfr.onrender.com/) usando Google Chrome real.

---

## 2. Tecnologías utilizadas

* **Java:** 17 (`maven.compiler.release=17`)
* **Gestor de dependencias y compilación:** Maven
* **Framework de pruebas:** JUnit 5 (`5.13.4`)
* **Mocks:** Mockito (`5.24.0`)
* **Pruebas de base de datos:** DBUnit (`2.7.3`)
* **Base de datos y driver:** MySQL `8.0` en Docker (`mysql-connector-java:8.0.25`)
* **Pruebas web E2E:** Selenium WebDriver (`4.54.0`) con Google Chrome y Selenium Manager
* **Control de versiones:** Git y GitHub

---

## 3. Requisitos de instalación

1. **JDK 17** (o superior con soporte de `--release 17`)
2. **Apache Maven** 3.8+
3. **Docker Desktop** (en ejecución)
4. **Google Chrome** instalado localmente (Selenium Manager descarga/gestiona `chromedriver` automáticamente)
5. **Git**

---

## 4. Configuración de Docker, MySQL y credenciales locales

El proyecto utiliza la cadena de conexión:

```text
jdbc:mysql://localhost:3307/calidad2024
```

Las credenciales **no se guardan en el repositorio**. Copia el archivo de ejemplo y define tus credenciales locales en `.env` (ignorado por Git):

```powershell
Copy-Item .env.example .env
```

Edita `.env` con tus datos locales:

```env
DB_URL=jdbc:mysql://localhost:3307/calidad2024?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_NAME=calidad2024
DB_USER=root
DB_PASSWORD=tu_password_local
```

También puedes pasar credenciales mediante variables de entorno (`DB_URL`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`) o propiedades de Maven (`-Ddb.user=... -Ddb.password=...`).

### Crear o iniciar el contenedor Docker (`mysql-calidad`)

Si aún no tienes el contenedor, puedes crearlo usando `docker-compose.yml`:

```powershell
docker compose up -d
```

Si ya cuentas con el contenedor `mysql-calidad` (`mysql:8.0` en el puerto `3307:3306`), inícialo y carga el esquema si hace falta:

```powershell
docker start mysql-calidad
docker exec -i mysql-calidad mysql -u root -p calidad2024 < src/test/resources/schema.sql
```

Para regenerar `src/test/resources/schema.sql` sin datos personales ni contraseñas:

```powershell
docker exec mysql-calidad mysqldump -u root -p --no-data --skip-comments calidad2024 Usuario > src/test/resources/schema.sql
```

---

## 5. Estructura del proyecto

```text
Prueba-Calidad/
├── src/
│   ├── main/java/com/fca/desarrollo/
│   │   ├── modelo/Usuario.java
│   │   ├── conexion/ConexionBD.java
│   │   ├── dao/UsuarioDAO.java
│   │   └── servicio/UsuarioServicio.java
│   └── test/
│       ├── java/com/fca/desarrollo/
│       │   ├── unitarias/UsuarioServicioTest.java
│       │   ├── integracion/UsuarioServicioIntegracionTest.java
│       │   └── funcionales/UsuarioFuncionalTest.java
│       └── resources/
│           ├── schema.sql
│           └── datasets/
│               ├── crearUsuarioInicial.xml
│               ├── crearUsuarioEsperado.xml
│               ├── borrarUsuarioInicial.xml
│               ├── borrarUsuarioEsperado.xml
│               ├── actualizarPasswordInicial.xml
│               ├── actualizarPasswordEsperado.xml
│               ├── buscarPorEmailInicial.xml
│               ├── buscarPorEmailEsperado.xml
│               ├── buscarTodosInicial.xml
│               └── buscarTodosEsperado.xml
├── pom.xml
├── docker-compose.yml
├── .env.example
├── .gitignore
├── README.md
└── PROMPTS.md
```

---

## 6. Descripción de las 20 pruebas automatizadas

### Pruebas unitarias (`UsuarioServicioTest` — 9 pruebas)
1. `crearUsuarioCaminoFeliz`: valida el alta correcta cuando el correo no existe y verifica `save()`.
2. `crearUsuarioCorreoExistente`: verifica el rechazo cuando el correo ya existe y que nunca se invoca `save()`.
3. `borrarUsuarioCaminoFeliz`: valida la eliminación de un usuario existente y la llamada a `deleteById()`.
4. `borrarUsuarioNoExiste`: verifica que retorna `false` sin invocar `deleteById()` cuando no existe el ID.
5. `actualizarPasswordCaminoFeliz`: valida la actualización de contraseña y la llamada a `update()`.
6. `actualizarPasswordUsuarioNoExiste`: verifica que lanza `IllegalArgumentException` sin llamar a `update()`.
7. `buscarPorEmail`: verifica la búsqueda por correo electrónico.
8. `buscarPorId`: verifica la búsqueda por identificador.
9. `buscarTodos`: verifica el listado completo de usuarios devueltos por el DAO.

### Pruebas de integración (`UsuarioServicioIntegracionTest` — 5 pruebas)
1. `crearUsuario`: compara la tabla final de MySQL contra `crearUsuarioEsperado.xml`.
2. `borrarUsuario`: compara la tabla resultante contra `borrarUsuarioEsperado.xml`.
3. `actualizarPassword`: compara la tabla actualizada contra `actualizarPasswordEsperado.xml`.
4. `buscarPorEmail`: convierte el `Usuario` retornado en tabla DBUnit y lo compara con `buscarPorEmailEsperado.xml`.
5. `buscarTodos`: convierte la lista retornada en tabla DBUnit ordenada por `id` y la compara con `buscarTodosEsperado.xml`.

### Pruebas funcionales (`UsuarioFuncionalTest` — 6 pruebas)
1. `crearUsuarioCaminoFeliz`: crea un usuario desde *Add New* y verifica su aparición en la tabla.
2. `crearUsuarioCorreoRepetido`: verifica el rechazo al intentar duplicar un correo (`That email is already taken.`).
3. `actualizarUsuarioCaminoFeliz`: edita un usuario de prueba desde *Edit* y verifica los datos actualizados en la tabla.
4. `actualizarUsuarioCorreoInvalido`: valida que al introducir `correoIncorrecto` el formulario impide guardar y conserva los datos originales.
5. `borrarUsuario`: elimina el usuario de prueba confirmando en el modal *Delete User* (`Yes`).
6. `buscarUsuarioEnTabla`: recorre las filas de la tabla para localizar el registro por correo/nombre (la aplicación web no cuenta con campo de búsqueda).

---

## 7. Comandos de ejecución

Compilar el proyecto:

```powershell
mvn clean compile
```

Ejecutar únicamente las pruebas unitarias:

```powershell
mvn -Dtest=UsuarioServicioTest test
```

Ejecutar únicamente las pruebas de integración (requiere Docker MySQL activo):

```powershell
mvn -Dtest=UsuarioServicioIntegracionTest test
```

Ejecutar únicamente las pruebas funcionales en Chrome:

```powershell
mvn -Dtest=UsuarioFuncionalTest test
```

Ejecutar toda la suite completa (20 pruebas):

```powershell
mvn clean test
```

---

## 8. Resultados reales obtenidos y evidencias de Docker

### Ejecución completa de pruebas (`mvn clean test`)

Ejecución completa con `mvn clean test` (JDK 17, Docker `mysql-calidad` activo y Google Chrome visible):

* **`UsuarioFuncionalTest`:** 6 ejecutadas, 0 fallidas, 0 errores, 0 omitidas (`175.0 s`)
* **`UsuarioServicioIntegracionTest`:** 5 ejecutadas, 0 fallidas, 0 errores, 0 omitidas (`2.680 s`)
* **`UsuarioServicioTest`:** 9 ejecutadas, 0 fallidas, 0 errores, 0 omitidas (`1.130 s`)
* **Total:** **20 ejecutadas, 0 fallidas, 0 errores, 0 omitidas** (`BUILD SUCCESS`, `03:09 min`).

### Evidencias reales de Docker y MySQL (`mysql-calidad`)

Verificación del contenedor en ejecución (`docker ps --filter "name=mysql-calidad"`):

```text
CONTAINER ID   IMAGE       COMMAND                  CREATED      STATUS          PORTS                                         NAMES
1d6b220b0998   mysql:8.0   "docker-entrypoint.s…"   3 days ago   Up 19 minutes   0.0.0.0:3307->3306/tcp, [::]:3307->3306/tcp   mysql-calidad
```

Verificación de la versión de MySQL y estructura real de la tabla `Usuario` en la base `calidad2024` (`docker exec mysql-calidad mysql ...`):

```text
mysql_version
8.0.46

Field      Type          Null  Key  Default  Extra
id         int           NO    PRI  NULL     auto_increment
nombre     varchar(100)  NO         NULL
email      varchar(150)  NO    UNI  NULL
password   varchar(100)  NO         NULL
```

*(El esquema sin datos ni credenciales se encuentra respaldado mediante `mysqldump --no-data` en [src/test/resources/schema.sql](src/test/resources/schema.sql).)*

---

## 9. Posibles errores y soluciones

* **`Faltan credenciales de BD`:** asegúrate de crear `.env` a partir de `.env.example` o definir `DB_USER` y `DB_PASSWORD` en tu entorno.
* **`Communications link failure` al correr integración:** verifica que Docker Desktop y el contenedor `mysql-calidad` estén iniciados y exponiendo el puerto `3307`.
* **Error de versión de Java en Maven:** verifica que `JAVA_HOME` apunte a JDK 17 (o JDK compatible con `--release 17`).
* **Demora o timeout al iniciar Chrome en pruebas funcionales:** la aplicación en Render puede tardar varios segundos en despertar en el primer acceso; `UsuarioFuncionalTest` usa `WebDriverWait` de 60 segundos para manejar el arranque en frío.

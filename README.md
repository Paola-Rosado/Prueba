# Pruebas de Calidad de Software (`paolaPechPruebas`)

Proyecto Java Maven compilado para **Java 17** con pruebas **unitarias (Mockito)**, **de integración (DBUnit + MySQL 8.0 en Docker)** y **funcionales (Selenium WebDriver 4.54.0 + Google Chrome)**.

---

## 1. Tecnologías utilizadas

* **Java:** 17 (`maven.compiler.release=17`)
* **Maven:** Compiler Plugin `3.13.0`, Surefire Plugin `3.3.0`
* **JUnit 5 (`6.0.3`):** Jupiter API/Engine + Vintage Engine (`4.13.2`)
* **Mockito (`5.24.0`):** `mockito-core` y `mockito-junit-jupiter`
* **DBUnit (`2.7.3`) + MySQL Connector/J (`8.0.25`)**
* **Selenium WebDriver (`4.54.0`):** Chrome + Selenium Manager

---

## 2. Configuración de Docker, MySQL y credenciales locales

Las credenciales **no se publican en el repositorio**. Copia `src/test/resources/.env.example` a `.env` en la raíz del proyecto (ignorado por `.gitignore`):

```powershell
Copy-Item src/test/resources/.env.example .env
```

Contenido de ejemplo (`.env`):

```env
DB_SERVER_URL=jdbc:mysql://localhost:3307/?allowMultiQueries=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_URL=jdbc:mysql://localhost:3307/calidad2026_test?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_APP_URL=jdbc:mysql://localhost:3307/calidad2026?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_USER=root
DB_PASSWORD=tu_password_local
```

### Contenedor MySQL en Docker (`mysql-calidad`)

Si ya existe el contenedor `mysql-calidad` (`mysql:8.0`, puerto `3307:3306`):

```powershell
docker start mysql-calidad
```

Si deseas crearlo desde cero:

```powershell
docker compose -f src/test/resources/docker-compose.yml --env-file .env up -d
```

El esquema de pruebas (`src/test/resources/schema.sql`) fue generado desde Docker con `mysqldump --no-data` sin credenciales ni datos reales.

---

## 3. Pruebas incluidas

* **Pruebas unitarias con Mockito:**
  * [UsuarioServicioTest.java](src/test/java/com/fca/desarrollo/unitarias/unitcrud/servicio/UsuarioServicioTest.java) (`@Order(1)` a `@Order(9)` para los 9 escenarios solicitados + 20 validaciones adicionales).
  * [LoginServiceTest.java](src/test/java/com/fca/desarrollo/unitarias/unitcrud/servicio/LoginServiceTest.java) (25 pruebas unitarias en memoria con `HashMap` + Mockito).
  * [AppTest.java](src/test/java/com/fca/desarrollo/AppTest.java) (1 prueba base).
* **Pruebas de integración con DBUnit (`calidad2026_test` en Docker):**
  * [UsuarioServicioIntegrationTest.java](src/test/java/com/fca/desarrollo/integracion/UsuarioServicioIntegrationTest.java) (5 pruebas ordenadas comparando tablas y resultados contra los XML en `src/test/resources/datasets/`).
* **Pruebas funcionales con Selenium `4.54.0` y Google Chrome (`https://mern-crud-mpfr.onrender.com/`):**
  * [MernCrudUsuarioTest.java](src/test/java/com/fca/desarrollo/funcionales/MernCrudUsuarioTest.java) (2 pruebas: alta de usuario y correo duplicado).
  * [MernCrudRestantesTest.java](src/test/java/com/fca/desarrollo/funcionales/MernCrudRestantesTest.java) (9 pruebas ordenadas: edición, edición con correo duplicado, campos vacíos, correo inválido, cancelar edición, eliminación, cancelar eliminación, lectura/enlaces restantes y búsqueda directa en la tabla).
  * [UntitledTestCase.java](src/test/java/com/fca/desarrollo/funcionales/UntitledTestCase.java) (prueba heredada marcada con `@Ignore` porque requiere configurar la URL real del sistema de login en `baseUrl`).
* **Prompts documentados:** [PROMPTS.txt](PROMPTS.txt).

---

## 4. Comandos de ejecución

```powershell
# Compilar proyecto con Java 17
mvn clean compile

# Ejecutar solo pruebas unitarias de UsuarioServicio
mvn -Dtest=UsuarioServicioTest test

# Ejecutar solo pruebas de integración con DBUnit (Docker MySQL activo)
mvn -Dtest=UsuarioServicioIntegrationTest test

# Ejecutar pruebas funcionales con Google Chrome
mvn -Dtest=MernCrudUsuarioTest,MernCrudRestantesTest test

# Ejecutar toda la suite
mvn test
```

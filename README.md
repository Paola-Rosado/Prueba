[![CircleCI](https://dl.circleci.com/status-badge/img/gh/Paola-Rosado/Prueba/tree/main.svg?style=svg)](https://dl.circleci.com/status-badge/redirect/gh/Paola-Rosado/Prueba/tree/main)

# Pruebas de Calidad de Software (`Prueba`)

Proyecto Java Maven compilado para **Java 17** con pruebas **unitarias (Mockito)**, **de integración (DBUnit + MySQL 8.0 en Docker)**, **funcionales (Selenium WebDriver 4.54.0 + Google Chrome)** e integración continua en **CircleCI**.

---

## 1. Tecnologías utilizadas

* **Java:** 17 (`maven.compiler.release=17`)
* **Maven:** Compiler Plugin `3.13.0`, Surefire Plugin `3.3.0`
* **JUnit 5 (`6.0.3`):** Jupiter API/Engine + Vintage Engine (`4.13.2`)
* **Mockito (`5.24.0`):** `mockito-core` y `mockito-junit-jupiter`
* **DBUnit (`2.7.3`) + MySQL Connector/J (`8.0.25`)**
* **Selenium WebDriver (`4.54.0`):** Chrome + Selenium Manager
* **CI/CD:** CircleCI (`cimg/openjdk:17.0-browsers`, servicio `mysql:8.0`, `store_test_results` para la pestaña **Tests**)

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

## 3. Pruebas ejecutadas en CircleCI (20 pruebas en total)

En [config.yml](.circleci/config.yml) se ejecuta un paso independiente por cada tipo de prueba (únicamente las 20 pruebas solicitadas) y se publican sus reportes XML en `target/test-results` mediante `store_test_results`:

1. **`Ejecutando pruebas unitarias` — 9 pruebas CRUD con Mockito** ([UsuarioServicioTest.java](src/test/java/com/fca/desarrollo/unitarias/unitcrud/servicio/UsuarioServicioTest.java), etiqueta `@Tag("unitaria-rubrica")`)
2. **`Ejecutando pruebas de integracion` — 5 pruebas con DBUnit y MySQL** ([UsuarioServicioIntegrationTest.java](src/test/java/com/fca/desarrollo/integracion/UsuarioServicioIntegrationTest.java), datasets XML en `src/test/resources/datasets/`)
3. **`Ejecutando pruebas funcionales` — 6 pruebas con Selenium `4.54.0` y Chrome** ([MernCrudUsuarioTest.java](src/test/java/com/fca/desarrollo/funcionales/MernCrudUsuarioTest.java) y [MernCrudRestantesTest.java](src/test/java/com/fca/desarrollo/funcionales/MernCrudRestantesTest.java), etiqueta `@Tag("funcional-rubrica")`, sobre `https://mern-crud-mpfr.onrender.com/`)

* **Prompts documentados:** [PROMPTS.txt](PROMPTS.txt).

---

## 4. Comandos de ejecución

```powershell
# Compilar proyecto con Java 17
mvn -B -DskipTests clean test-compile

# 1) Ejecutar únicamente las 9 pruebas unitarias CRUD (Mockito)
mvn test -Dtest=UsuarioServicioTest -Dgroups=unitaria-rubrica

# 2) Ejecutar únicamente las 5 pruebas de integración (DBUnit + MySQL en Docker)
mvn test -Dtest=UsuarioServicioIntegrationTest

# 3) Ejecutar únicamente las 6 pruebas funcionales (Selenium + Chrome)
mvn test -Dtest=MernCrudUsuarioTest,MernCrudRestantesTest -Dgroups=funcional-rubrica
```

---

## 5. Flujo de trabajo (Branch Protection + Pull Request)

La rama `main` está protegida para no recibir commits directos. Todo cambio sigue el flujo:

1. Crear rama desde `main` (`git checkout -b <rama>`).
2. Realizar y probar los cambios localmente.
3. Subir la rama (`git push -u origin <rama>`).
4. Crear Pull Request hacia `main`.
5. Solicitar *review* y obtener aprobación (*Approve*).
6. Esperar que `ci/circleci: build-and-test` pase en verde (20 pruebas).
7. Hacer *Merge* a `main` y confirmar el resultado en CircleCI y en el badge superior.

---

## 6. Integrantes del equipo

* Lirio Yesai Alvarado Flores
* Ruby Sosa Estrella
* Paola Pech

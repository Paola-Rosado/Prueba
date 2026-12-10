# Documentación de Prompts (`PROMPTS.md`)

Este archivo registra las instrucciones reales utilizadas durante el desarrollo, ajuste y ejecución del proyecto **Prueba-Calidad**.

---

## 1. Prompt principal completo utilizado para desarrollar el proyecto

````markdown
# Proyecto final de pruebas de calidad de software

Actúa como un desarrollador Java especializado en calidad de software, pruebas automatizadas, Mockito, DBUnit, Selenium WebDriver, Maven, MySQL, Docker y GitHub.

Necesito desarrollar un proyecto académico completamente funcional, siguiendo estrictamente las instrucciones proporcionadas por mi profesora. No debes omitir requisitos, cambiar el orden de las pruebas ni agregar pruebas adicionales.

El código debe ser entendible, organizado, fácil de explicar, ejecutable y estar preparado para subirlo a GitHub.

## 1. Tecnologías que se utilizarán

- Java 17.
- Maven.
- JUnit 5.
- Mockito para las pruebas unitarias.
- DBUnit para las pruebas de integración.
- MySQL 8.0 como base de datos.
- Docker Desktop para ejecutar MySQL.
- MySQL Connector/J para la conexión a la base de datos.
- Selenium WebDriver versión 4.54.0.
- Google Chrome como navegador para las pruebas funcionales.
- Selenium Manager para administrar automáticamente ChromeDriver.
- Git y GitHub para el control de versiones.

Utiliza versiones de las dependencias que sean compatibles entre sí y con Java 17.

Configura correctamente el archivo pom.xml para que Maven pueda compilar y ejecutar todas las pruebas.

## 2. Repositorio de GitHub

El repositorio donde se entregará el proyecto es:

https://github.com/Paola-Rosado/Prueba-Calidad.git

Antes de generar archivos, revisa el contenido existente del proyecto para reutilizar las clases, paquetes y configuraciones que ya estén correctamente implementados.

No elimines archivos importantes ni sobrescribas código funcional innecesariamente.

La entrega final consistirá únicamente en la liga del repositorio, uno por equipo.

En la raíz del repositorio deben encontrarse obligatoriamente:

- Carpeta src.
- Archivo pom.xml.

Los archivos README.md y .gitignore son opcionales según la profesora, pero inclúyelos para facilitar la instalación y ejecución.

También incluye el archivo PROMPTS.md para documentar las instrucciones utilizadas durante el desarrollo.

No coloques el proyecto Maven dentro de una carpeta adicional que impida importarlo directamente desde la raíz del repositorio.

La profesora debe tener acceso al repositorio mediante su usuario de GitHub:

patylu001

Indica cómo agregarla como colaboradora y verificar que tenga acceso. No afirmes que fue agregada si no se ha realizado o confirmado la invitación.

## 3. Reglamento obligatorio del código

Respeta estrictamente las siguientes reglas:

1. No utilizar la letra ñ ni caracteres con acentos en los nombres de clases, métodos o variables.
2. Todos los nombres de clases deben comenzar con una letra mayúscula.
3. Todos los nombres de variables y métodos deben comenzar con una letra minúscula.
4. No agregar pruebas distintas de las solicitadas.
5. No utilizar pruebas de demostración, pruebas vacías ni pruebas adicionales generadas automáticamente.
6. Utilizar nombres descriptivos y fáciles de entender.
7. Mantener el código organizado y agregar comentarios únicamente cuando sean necesarios para comprenderlo.

Ejemplos de nombres correctos:

- Usuario
- UsuarioDAO
- UsuarioServicio
- UsuarioServicioTest
- UsuarioServicioIntegracionTest
- UsuarioFuncionalTest
- crearUsuario
- borrarUsuario
- actualizarPassword
- buscarPorEmail
- buscarPorId
- buscarTodos

El incumplimiento de las reglas de nomenclatura puede ocasionar una reducción del 50% de la calificación o un cero automático si existen nombres con acentos o ñ.

El proyecto debe contener exactamente 20 pruebas automatizadas:

- 9 pruebas unitarias.
- 5 pruebas de integración.
- 6 pruebas funcionales.

## 4. Configuración de la base de datos con Docker

Utiliza MySQL 8.0 mediante Docker Desktop para las pruebas de integración.

Antes de crear un nuevo contenedor, verifica si ya existe uno que pueda reutilizarse.

En caso de necesitar una configuración nueva, utiliza como propuesta:

- Nombre del contenedor: mysql-calidad.
- Imagen: mysql:8.0.
- Base de datos: calidad2024.
- Puerto local: 3307.
- Puerto interno: 3306.
- Servidor: localhost.

Cadena de conexión:

`jdbc:mysql://localhost:3307/calidad2024`

Utiliza variables de entorno o un archivo de configuración local para las credenciales. No publiques contraseñas reales en GitHub.

Genera un archivo docker-compose.yml para facilitar la creación del contenedor cuando sea necesario.

La base de datos debe contar con una tabla de usuarios que permita realizar las operaciones solicitadas.

Si ya existe un esquema de base de datos en el proyecto, respeta su estructura y adapta las pruebas a ella.

En caso de no existir, utiliza una estructura compatible con los siguientes campos:

- id: identificador único y autoincrementable.
- nombre: nombre del usuario.
- email: correo electrónico único.
- password: contraseña del usuario.

El correo electrónico debe tener una restricción UNIQUE.

Implementa correctamente las clases necesarias para establecer la conexión y realizar las operaciones de acceso a datos.

## 5. Implementación de las clases

Revisa si ya existen las siguientes clases y reutilízalas cuando sea posible:

### Usuario

Representará la entidad usuario y contendrá sus atributos, constructores y métodos necesarios.

### UsuarioDAO

Se encargará de realizar las operaciones con la base de datos MySQL.

### UsuarioServicio

Contendrá la lógica de negocio para:

- Crear usuarios.
- Validar correos duplicados.
- Borrar usuarios.
- Actualizar contraseñas.
- Buscar usuarios por correo electrónico.
- Buscar usuarios por identificador.
- Buscar todos los usuarios.

Permite inyectar UsuarioDAO en UsuarioServicio para que pueda sustituirse mediante Mockito durante las pruebas unitarias y utilizarse con una conexión real durante las pruebas de integración.

No cambies las firmas de los métodos existentes sin una razón justificada.

## 6. Pruebas unitarias con Mockito

Crear una clase llamada UsuarioServicioTest.

Utilizar JUnit 5 y Mockito.

Las pruebas deben realizarse sobre UsuarioServicio, simulando UsuarioDAO mediante mocks.

No deben conectarse a la base de datos real.

Implementar exactamente las siguientes nueve pruebas, respetando su orden.

### Prueba 1. Crear un usuario - camino feliz

Método sugerido: crearUsuarioCaminoFeliz.

- Preparar un usuario válido.
- Simular que el correo electrónico no existe.
- Ejecutar el método para crear el usuario.
- Verificar que el usuario se crea correctamente.
- Verificar que se llama al método correspondiente de UsuarioDAO.

### Prueba 2. Crear usuario con correo existente - camino no feliz

Método sugerido: crearUsuarioCorreoExistente.

- Preparar un usuario con un correo electrónico registrado.
- Simular que el correo ya existe.
- Ejecutar el método para crear el usuario.
- Comprobar que la operación es rechazada según el contrato de UsuarioServicio.
- Verificar que no se inserta un usuario duplicado.

### Prueba 3. Borrar usuario - camino feliz

Método sugerido: borrarUsuarioCaminoFeliz.

- Simular la existencia de un usuario.
- Ejecutar el método para eliminarlo.
- Verificar que la operación se realiza correctamente.
- Comprobar que se invoca el método de eliminación.

### Prueba 4. Borrar usuario inexistente - camino no feliz

Método sugerido: borrarUsuarioNoExiste.

- Simular que el usuario no existe.
- Intentar eliminarlo.
- Verificar que la operación es rechazada según el comportamiento definido en UsuarioServicio.
- Comprobar que no se elimina ningún usuario.

### Prueba 5. Actualizar password - camino feliz

Método sugerido: actualizarPasswordCaminoFeliz.

- Simular la existencia de un usuario.
- Proporcionar una contraseña nueva.
- Ejecutar el método correspondiente.
- Verificar que la actualización se realiza correctamente.

### Prueba 6. Actualizar password de usuario inexistente - camino no feliz

Método sugerido: actualizarPasswordUsuarioNoExiste.

- Simular que el usuario no existe.
- Intentar actualizar su contraseña.
- Verificar que la operación es rechazada.
- Comprobar que no se modifica ningún registro.

### Prueba 7. Buscar por email

Método sugerido: buscarPorEmail.

- Simular un usuario registrado.
- Buscarlo por su correo electrónico.
- Verificar que el resultado corresponde al usuario esperado.

### Prueba 8. Buscar por id

Método sugerido: buscarPorId.

- Simular un usuario con un identificador conocido.
- Ejecutar la búsqueda.
- Verificar que se obtiene el usuario correspondiente.

### Prueba 9. Buscar todos

Método sugerido: buscarTodos.

- Simular una lista de usuarios.
- Ejecutar el método de búsqueda general.
- Verificar que los usuarios devueltos corresponden a los esperados.

Utiliza las herramientas de Mockito y JUnit que correspondan:

- @Mock.
- @InjectMocks.
- @ExtendWith(MockitoExtension.class).
- when().
- thenReturn().
- verify().
- never().
- assertEquals().
- assertNotNull().
- assertThrows(), cuando corresponda.

No utilices assertThrows si el contrato real del servicio utiliza otro mecanismo para informar errores.

Mantén la estructura Arrange, Act y Assert en cada prueba.

Configura @TestMethodOrder y @Order para conservar el orden solicitado.

No agregar una décima prueba unitaria.

## 7. Pruebas de integración con DBUnit

Crear una clase llamada UsuarioServicioIntegracionTest.

Las pruebas deben utilizar UsuarioServicio, UsuarioDAO y una conexión real a MySQL ejecutándose mediante Docker.

No utilizar Mockito en estas pruebas.

Todas las pruebas de integración deben realizar comparaciones utilizando archivos XML mediante DBUnit.

No sustituir las comparaciones XML por simples comprobaciones con assertEquals sobre cantidades de registros o valores individuales.

Crear una carpeta:

`src/test/resources/datasets`

Dentro de ella, incluir los archivos XML iniciales y esperados correspondientes a cada prueba.

Antes de cada prueba:

- Establecer una conexión con la base de datos de pruebas.
- Cargar el dataset inicial correspondiente.
- Restablecer el estado de las tablas mediante DBUnit.
- Evitar que los resultados de una prueba afecten a otra.

Utilizar herramientas como FlatXmlDataSetBuilder, DatabaseOperation.CLEAN_INSERT y Assertion.assertEquals de DBUnit.

Para comparar los resultados de las búsquedas, convertir los resultados devueltos por UsuarioServicio en una tabla o dataset de DBUnit y compararlos con el XML esperado.

Comparar las columnas correctas y ordenar los resultados de manera determinista, utilizando el identificador cuando sea necesario.

Implementar exactamente las siguientes cinco pruebas.

### Prueba 1. Crear un usuario

Método sugerido: crearUsuario.

Archivos XML:

- crearUsuarioInicial.xml.
- crearUsuarioEsperado.xml.

Cargar los registros iniciales, crear un usuario mediante UsuarioServicio y comparar el contenido final de la tabla con el XML esperado.

### Prueba 2. Borrar usuario

Método sugerido: borrarUsuario.

Archivos XML:

- borrarUsuarioInicial.xml.
- borrarUsuarioEsperado.xml.

Cargar los registros iniciales, eliminar el usuario correspondiente y comparar la tabla resultante con el XML esperado.

### Prueba 3. Actualizar password

Método sugerido: actualizarPassword.

Archivos XML:

- actualizarPasswordInicial.xml.
- actualizarPasswordEsperado.xml.

Cargar los datos iniciales, modificar la contraseña mediante UsuarioServicio y comparar los datos finales con el XML esperado.

### Prueba 4. Buscar por email

Método sugerido: buscarPorEmail.

Archivos XML:

- buscarPorEmailInicial.xml.
- buscarPorEmailEsperado.xml.

Cargar los usuarios iniciales, buscar un usuario mediante su correo electrónico y comparar el resultado devuelto por UsuarioServicio con el XML esperado.

No limitarse a comparar el estado de la tabla completa, ya que debe validarse el resultado de la búsqueda.

### Prueba 5. Buscar todos

Método sugerido: buscarTodos.

Archivos XML:

- buscarTodosInicial.xml.
- buscarTodosEsperado.xml.

Cargar los registros iniciales, ejecutar la búsqueda general y comparar todos los usuarios devueltos con el XML esperado.

Controlar correctamente los identificadores autoincrementables y el estado inicial de las tablas para evitar errores en las comparaciones.

Si existe una diferencia entre la cantidad de registros esperados y obtenidos, revisar los archivos XML y la lógica de las operaciones. No modificar los resultados esperados únicamente para hacer que las pruebas pasen.

Configurar @TestMethodOrder y @Order para respetar el orden establecido.

No agregar una sexta prueba de integración.

## 8. Archivo obligatorio schema.sql

Incluir el archivo:

`src/test/resources/schema.sql`

Este archivo debe contener el esquema real de la base de datos MySQL utilizada en las pruebas de integración.

Debe contener las instrucciones necesarias para reproducir las tablas, columnas, tipos de datos, claves primarias y restricciones correspondientes.

Generarlo desde la base de datos utilizada mediante mysqldump con la opción --no-data.

Comando proporcionado por la profesora:

`mysqldump -u your_username -p --no-data your_database_name > schema.sql`

Si MySQL se encuentra dentro de Docker, adaptar el comando utilizando docker exec y guardar el resultado en la carpeta resources correspondiente.

No incluir registros personales, contraseñas reales ni información sensible dentro del archivo SQL.

Verificar que el esquema coincide con los archivos XML utilizados por DBUnit.

## 9. Pruebas funcionales con Selenium 4.54.0

Crear una clase llamada UsuarioFuncionalTest.

Utilizar Selenium WebDriver con Java, JUnit 5 y Google Chrome.

Incluir la siguiente dependencia de Maven:

- groupId: org.seleniumhq.selenium
- artifactId: selenium-java
- version: 4.54.0

La aplicación web sobre la cual se realizarán las pruebas es:

https://mern-crud-mpfr.onrender.com/

Utilizar ChromeDriver con Selenium Manager.

No utilizar Firefox ni otros navegadores.

Ejecutar Chrome en modo visible por defecto para que pueda observarse el funcionamiento de las pruebas.

Antes de implementar los localizadores, inspeccionar la página web real para identificar correctamente:

- Botón Add New User.
- Campos del formulario.
- Botón de guardado.
- Botón Edit.
- Botón Delete.
- Tabla de usuarios.
- Campo de búsqueda, si existe.
- Mensajes de validación.
- Alertas o diálogos de confirmación.

No inventar identificadores HTML, selectores CSS, XPath ni mensajes de error.

Utilizar WebDriverWait y ExpectedConditions para esperar la disponibilidad de los elementos.

Considerar que la aplicación está alojada en Render y puede tardar en responder al iniciar.

Evitar Thread.sleep como mecanismo principal de espera.

Cerrar correctamente el navegador utilizando driver.quit() al finalizar cada prueba.

Cada prueba debe ser independiente. Preparar los datos necesarios mediante métodos auxiliares que no estén anotados con @Test.

Utilizar correos electrónicos únicos para evitar conflictos con registros existentes y eliminar únicamente los usuarios creados por nuestras propias pruebas.

Implementar exactamente las siguientes seis pruebas en el orden establecido.

### Prueba 1. Crear un usuario - camino feliz

Método sugerido: crearUsuarioCaminoFeliz.

Procedimiento:

1. Abrir la aplicación web.
2. Seleccionar Add New User.
3. Completar todos los campos obligatorios con información válida.
4. Guardar el usuario.
5. Verificar que el usuario aparece en la tabla.
6. Comprobar que los datos mostrados corresponden a los datos ingresados.

### Prueba 2. Crear usuario con correo repetido - camino no feliz

Método sugerido: crearUsuarioCorreoRepetido.

Procedimiento:

1. Abrir la aplicación.
2. Preparar un usuario con un correo electrónico registrado por la propia prueba.
3. Seleccionar Add New User.
4. Completar los campos utilizando el mismo correo electrónico.
5. Intentar guardar.
6. Verificar que la aplicación rechaza el registro duplicado.
7. Comprobar que no existe un segundo usuario con ese correo.

### Prueba 3. Actualizar usuario - camino feliz

Método sugerido: actualizarUsuarioCaminoFeliz.

Procedimiento:

1. Preparar un usuario de prueba.
2. Localizarlo dentro de la tabla.
3. Seleccionar el botón Edit correspondiente a ese usuario.
4. Modificar los campos necesarios con información válida.
5. Guardar los cambios.
6. Verificar que la tabla muestra los datos actualizados.

### Prueba 4. Actualizar usuario con correo inválido - camino no feliz

Método sugerido: actualizarUsuarioCorreoInvalido.

Procedimiento:

1. Preparar un usuario de prueba.
2. Localizarlo en la tabla.
3. Seleccionar Edit.
4. Cambiar el correo electrónico por uno con formato incorrecto, por ejemplo: correoIncorrecto.
5. Intentar guardar los cambios.
6. Verificar que la aplicación o el navegador presenta una validación que impide guardar el correo inválido.
7. Comprobar que los datos originales permanecen sin cambios.

Esta prueba debe validar un correo con formato incorrecto, no un correo duplicado.

### Prueba 5. Borrar usuario

Método sugerido: borrarUsuario.

Procedimiento:

1. Preparar un usuario de prueba.
2. Localizar el usuario dentro de la tabla.
3. Seleccionar el botón Delete correspondiente.
4. Confirmar la eliminación si la aplicación lo solicita.
5. Verificar que el usuario ya no aparece en la tabla.

No eliminar usuarios pertenecientes a otras personas.

### Prueba 6. Buscar usuario en la tabla

Método sugerido: buscarUsuarioEnTabla.

Procedimiento:

1. Preparar un usuario con información conocida.
2. Abrir la tabla de usuarios.
3. Buscar al usuario mediante su nombre o correo electrónico.
4. Si existe un buscador en la aplicación, utilizarlo.
5. Si no existe un buscador, localizar el registro directamente entre las filas de la tabla.
6. Verificar que el usuario encontrado corresponde a los datos esperados.

Configurar @TestMethodOrder y @Order para ejecutar las pruebas en el orden solicitado.

No agregar pruebas adicionales de inicio de sesión, campos vacíos, correos duplicados durante la edición u otras funcionalidades que no estén expresamente solicitadas.

Si la aplicación presenta un defecto real y permite una operación que debería rechazar, conservar la prueba correcta y documentar el fallo. No alterar las validaciones para obtener resultados falsamente exitosos.

## 10. Estructura final del proyecto

Organiza el proyecto de forma similar a la siguiente, respetando los paquetes existentes si ya están implementados:

Prueba-Calidad/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/fca/desarrollo/
│   │   │       ├── modelo/
│   │   │       │   └── Usuario.java
│   │   │       ├── dao/
│   │   │       │   └── UsuarioDAO.java
│   │   │       ├── servicio/
│   │   │       │   └── UsuarioServicio.java
│   │   │       └── conexion/
│   │   │           └── ConexionBD.java
│   │   └── resources/
│   └── test/
│       ├── java/
│       │   └── com/fca/desarrollo/
│       │       ├── unitarias/
│       │       │   └── UsuarioServicioTest.java
│       │       ├── integracion/
│       │       │   └── UsuarioServicioIntegracionTest.java
│       │       └── funcionales/
│       │           └── UsuarioFuncionalTest.java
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
├── .gitignore
├── README.md
└── PROMPTS.md

La estructura de paquetes puede adaptarse al proyecto existente, pero src y pom.xml deben permanecer obligatoriamente en la raíz.

## 11. Configuración y ejecución con Maven

Configurar correctamente Maven Compiler Plugin y Maven Surefire Plugin para ejecutar las pruebas con Java 17 y JUnit 5.

Asegurarse de que Maven detecta exactamente las 20 pruebas solicitadas.

Proporcionar los comandos para iniciar Docker, preparar la base de datos y ejecutar las pruebas.

Compilar el proyecto:

`mvn clean compile`

Ejecutar únicamente las pruebas unitarias:

`mvn -Dtest=UsuarioServicioTest test`

Ejecutar únicamente las pruebas de integración:

`mvn -Dtest=UsuarioServicioIntegracionTest test`

Ejecutar únicamente las pruebas funcionales:

`mvn -Dtest=UsuarioFuncionalTest test`

Ejecutar todas las pruebas:

`mvn clean test`

Si existen errores de compilación, dependencias, conexión, configuración, archivos XML o localizadores de Selenium, identificar la causa y corregirla.

No utilizar @Disabled ni omitir pruebas para aparentar que el proyecto funciona correctamente.

No afirmar que todas las pruebas son exitosas sin haberlas ejecutado.

## 12. Documentación de los prompts

Crear el archivo PROMPTS.md en la raíz del repositorio.

Este archivo es importante porque la documentación de los prompts representa el 20% de la calificación.

Incluir:

- El prompt inicial completo utilizado para desarrollar el proyecto.
- Los prompts realmente utilizados para las pruebas unitarias.
- Los prompts realmente utilizados para las pruebas de integración.
- Los prompts realmente utilizados para las pruebas funcionales.
- Los prompts utilizados para corregir errores, si existen.
- Las instrucciones utilizadas para configurar Docker, Maven y GitHub.

Conservar las instrucciones originales y registrar las correcciones posteriores.

No inventar prompts que no fueron utilizados.

## 13. Documentación README.md

Crear un README.md profesional, pero fácil de entender.

Debe contener:

- Descripción del proyecto.
- Objetivo de las pruebas.
- Tecnologías utilizadas.
- Requisitos de instalación.
- Configuración de Docker y MySQL.
- Configuración de las credenciales locales.
- Estructura del proyecto.
- Descripción de las 20 pruebas solicitadas.
- Comandos para ejecutar cada grupo de pruebas.
- Comando para ejecutar todas las pruebas.
- Resultados reales obtenidos.
- Posibles errores y soluciones.

No incluir credenciales reales dentro de la documentación.

## 14. Preparación para subir a GitHub

Configurar el archivo .gitignore para evitar subir:

- Carpeta target.
- Archivos compilados.
- Archivos temporales.
- Configuraciones privadas del IDE.
- Credenciales.
- Archivos .env.
- Archivos locales innecesarios.

Verificar que el repositorio remoto corresponde a:

https://github.com/Paola-Rosado/Prueba-Calidad.git

Revisar la rama actual, los cambios existentes y el estado del repositorio antes de realizar un commit.

Proporcionar los comandos correctos para subir el proyecto.

No utilizar git push --force ni eliminar el historial del repositorio.

Verificar que la profesora patylu001 tenga acceso al repositorio.

## 15. Verificación final obligatoria

Antes de finalizar el proyecto, verificar los siguientes puntos:

- Existen exactamente 9 pruebas unitarias.
- Existen exactamente 5 pruebas de integración.
- Existen exactamente 6 pruebas funcionales.
- No existen pruebas adicionales.
- Todas las pruebas respetan el orden solicitado dentro de su grupo.
- Las pruebas unitarias utilizan Mockito.
- Las pruebas de integración utilizan DBUnit y comparaciones XML.
- Las pruebas funcionales utilizan Selenium 4.54.0 con Google Chrome.
- Existe el archivo schema.sql dentro de resources.
- Existe el archivo pom.xml en la raíz.
- Existe la carpeta src en la raíz.
- No existen nombres de clases, métodos o variables con acentos o ñ.
- Las clases comienzan con mayúscula.
- Los métodos y variables comienzan con minúscula.
- Existe el archivo PROMPTS.md.
- La configuración del repositorio es correcta.
- El proyecto puede importarse como proyecto Maven.
- No se incluyen credenciales reales.
- Se documenta cualquier prueba que falle y su causa.
- Se comprueba el acceso de la profesora al repositorio.

## 16. Instrucción final de desarrollo

Realiza el desarrollo directamente sobre los archivos del proyecto y no te limites a mostrar ejemplos de código.

Trabaja en el siguiente orden:

1. Revisar el proyecto existente.
2. Configurar Maven y Docker.
3. Preparar las clases de Usuario, UsuarioDAO y UsuarioServicio.
4. Implementar las nueve pruebas unitarias.
5. Implementar las cinco pruebas de integración con XML.
6. Generar el archivo schema.sql.
7. Implementar las seis pruebas funcionales con Selenium.
8. Ejecutar las pruebas y corregir errores.
9. Generar README.md y PROMPTS.md.
10. Verificar todos los requisitos de entrega.
11. Preparar el proyecto para subirlo a GitHub.

No omitas archivos, no dejes métodos incompletos, no inventes resultados y no agregues funcionalidades o pruebas que la profesora no solicitó.

El resultado debe ser un proyecto académico funcional, reproducible, entendible y listo para su entrega mediante GitHub.
````

---

## 2. Prompts reales utilizados para pruebas unitarias, integración, funcionales, Docker, Maven y GitHub

Durante el desarrollo y verificación del proyecto base y del proyecto final se utilizaron exactamente los siguientes prompts reales:

### A. Pruebas unitarias (Mockito) e integración (DBUnit + Docker MySQL)
* `"tienes instalado el mockito"`
* `"puedes mostrarme la base de datos de docker"`
* `"Quiero completar mi proyecto de pruebas de calidad de software utilizando Java, Maven, JUnit 5, Mockito, DBUnit, Selenium WebDriver y una base de datos MySQL alojada en Docker..."` *(prompt previo con el detalle de las 9 pruebas de Mockito en `UsuarioServicio`, las 5 pruebas de DBUnit con XML, la configuración del contenedor MySQL en Docker y las 10 pruebas en Selenium WebDriver)*.

### B. Pruebas funcionales (Selenium WebDriver 4.54.0 + Google Chrome)
* `"reparalo"` *(corrección inicial de `UntitledTestCase.java`: paquete, import `java.time.Duration` y configuración de Selenium en `pom.xml`)*.
* `"quiero utilizar la version mas reciente de selenio la version 4.54 de crear usuario add new user y la misma con un correo repetido con el navegaro de chrome https://mern-crud-mpfr.onrender.com/"`
* `"Quiero continuar con mi proyecto de pruebas automatizadas utilizando Selenium WebDriver versión 4.54 y el navegador Google Chrome, en la siguiente aplicación web: https://mern-crud-mpfr.onrender.com/ ..."`
* `"ejecuta las pruebas con chrome"`
* `"ejecutalo"`

### C. Diagnóstico, Docker, GitHub y cierre del proyecto final
* `"porque tarda mucho?"` *(diagnóstico del tiempo de arranque de WSL2/Docker y cold-start de Render en pruebas Selenium)*.
* `"puedes vincularte a mi repositorio: https://github.com/Paola-Rosado/Prueba.git"` y `"si hazlo"` *(vinculación, commit y push del repositorio previo)*.
* `"la opcion a y hazme el docker primero luego vemos la colaboracíon"` *(confirmación para iniciar Docker Desktop con el contenedor `mysql-calidad` y construir el proyecto limpio `Prueba-Calidad` en Java 17 con exactamente 20 pruebas sin alterar el proyecto previo)*.
* `"que sigue o falta?"`
* `"haz todo menos ponner a patylu001 como colaboradora"` *(completar `PROMPTS.md` con el prompt íntegro y subir el repositorio `Prueba-Calidad` a GitHub)*.

---

## 3. Correcciones y decisiones técnicas registradas

1. **Aislamiento del proyecto final (`Prueba-Calidad`):** se creó una carpeta limpia para evitar mezclar pruebas adicionales (`AppTest`, `LoginServiceTest`, `UntitledTestCase`) y respetar exactamente las **20 pruebas** (9 unitarias, 5 de integración y 6 funcionales) sin nombres con acentos ni `ñ`.
2. **Base de datos `calidad2024` y `schema.sql`:** se reutilizó el contenedor `mysql-calidad` (`mysql:8.0`, puerto `3307`), se creó la tabla `Usuario` (`id`, `nombre`, `email` `UNIQUE`, `password`) acorde a la entidad `Usuario.java`, y se generó `src/test/resources/schema.sql` con `mysqldump --no-data --skip-comments`.
3. **Credenciales seguras:** `ConexionBD` lee `-Ddb.*`, variables de entorno o `.env` local (ignorado en `.gitignore`), evitando publicar contraseñas reales en GitHub.
4. **Espera explícita en Selenium (`UsuarioFuncionalTest`):** en `https://mern-crud-mpfr.onrender.com/`, el modal *Edit User* carga los valores de forma asíncrona tras abrirse; se implementó espera explícita con `WebDriverWait` hasta que `name` tenga valor, sin usar `Thread.sleep()`.
5. **Búsqueda en tabla sin input de filtro:** tras inspeccionar la aplicación real, se comprobó que no cuenta con buscador, por lo que `buscarUsuarioEnTabla` recorre directamente las filas de `table tbody tr`.

package com.fca.desarrollo.funcionales;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Pruebas funcionales restantes en Chrome para MERN CRUD")
public class MernCrudRestantesTest {

    private static final String BASE_URL = "https://mern-crud-mpfr.onrender.com/";
    private static final Duration WAIT_TIMEOUT = Duration.ofSeconds(60);
    private static final Path CARPETA_EVIDENCIAS = Paths.get("evidencias");

    private static final By MODAL_ACTIVO = By.cssSelector("div.ui.modal.visible.active");
    private static final By DIMMER_ACTIVO = By.cssSelector("div.ui.modals.dimmer.visible.active");
    private static final By MENSAJE_EXITO = By.cssSelector(".ui.green.success.message");
    private static final By MENSAJE_ADVERTENCIA = By.cssSelector(".ui.yellow.warning.message");

    private WebDriver driver;
    private WebDriverWait wait;
    private JavascriptExecutor js;
    private List<String> correosParaLimpiar;

    @BeforeEach
    void setUp() throws IOException {
        Files.createDirectories(CARPETA_EVIDENCIAS);
        ChromeOptions options = new ChromeOptions();
        boolean isHeadless = Boolean.parseBoolean(System.getProperty("chrome.headless", "false"))
                || Boolean.parseBoolean(System.getenv("CI"));
        if (isHeadless) {
            options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--disable-gpu",
                    "--window-size=1920,1080");
        }
        driver = new ChromeDriver(options);
        if (!isHeadless) {
            driver.manage().window().setSize(new Dimension(1920, 1080));
        }
        wait = new WebDriverWait(driver, WAIT_TIMEOUT);
        js = (JavascriptExecutor) driver;
        correosParaLimpiar = new ArrayList<>();
    }

    @AfterEach
    void tearDown() {
        try {
            if (driver != null && correosParaLimpiar != null) {
                for (String correo : correosParaLimpiar) {
                    eliminarUsuarioPruebaSiExiste(correo);
                }
            }
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }

    @Test
    @Order(3)
    @Tag("funcional-rubrica")
    @DisplayName("3. Editar usuario (Edit) - camino feliz")
    void prueba03_editarUsuarioConDatosValidos() {
        String correoInicial = generarCorreoUnico("edit_orig");
        String correoEditado = generarCorreoUnico("edit_nuevo");
        correosParaLimpiar.add(correoInicial);
        correosParaLimpiar.add(correoEditado);

        abrirAplicacion();
        crearUsuarioDePrueba("Usuario Editar", correoInicial, "24", "Male");

        abrirModalEditarPorCorreo(correoInicial);
        llenarFormularioUsuario("Usuario Editado", correoEditado, "31", "Female");
        driver.findElement(By.xpath("//form//button[normalize-space()='Save']")).click();

        WebElement exito = wait.until(ExpectedConditions.visibilityOfElementLocated(MENSAJE_EXITO));
        String textoExito = exito.getText();
        String evidenciaModal = tomarCaptura("03_edit_exito_modal");

        assertTrue(textoExito.contains("Nice one!"), "Se esperaba 'Nice one!' pero fue: " + textoExito);
        assertTrue(textoExito.contains("Successfully updated!"),
                "Se esperaba 'Successfully updated!' pero fue: " + textoExito);

        cerrarModal();

        WebElement filaActualizada = wait.until(
                ExpectedConditions.visibilityOfElementLocated(filaPorCorreo(correoEditado)));
        String textoFila = filaActualizada.getText();
        String evidenciaTabla = tomarCaptura("03_edit_exito_tabla");

        assertTrue(textoFila.contains("Usuario Editado"), "No se actualizó el nombre: " + textoFila);
        assertTrue(textoFila.contains(correoEditado), "No se actualizó el correo: " + textoFila);
        assertTrue(textoFila.contains("31"), "No se actualizó la edad: " + textoFila);
        assertTrue(driver.findElements(filaPorCorreo(correoInicial)).isEmpty(),
                "El correo anterior debería haberse reemplazado en la tabla");

        imprimirResultado("3. Editar usuario (Edit) - camino feliz",
                "PASSED - Usuario actualizado correctamente en modal y tabla.",
                evidenciaModal + " | " + evidenciaTabla);
    }

    @Test
    @Order(4)
    @DisplayName("4. Editar usuario con correo electrónico duplicado - camino no feliz")
    void prueba04_editarUsuarioConCorreoDuplicado() {
        String correoUsuarioA = generarCorreoUnico("dup_a");
        String correoUsuarioB = generarCorreoUnico("dup_b");
        correosParaLimpiar.add(correoUsuarioA);
        correosParaLimpiar.add(correoUsuarioB);

        abrirAplicacion();
        crearUsuarioDePrueba("Usuario A", correoUsuarioA, "22", "Male");
        crearUsuarioDePrueba("Usuario B", correoUsuarioB, "27", "Female");

        abrirModalEditarPorCorreo(correoUsuarioA);
        WebElement campoEmail = driver.findElement(By.name("email"));
        limpiarCampo(campoEmail);
        campoEmail.sendKeys(correoUsuarioB);

        driver.findElement(By.xpath("//form//button[normalize-space()='Save']")).click();

        // Esperar respuesta del servidor (warning o success)
        wait.until(d -> d.findElement(MENSAJE_ADVERTENCIA).isDisplayed()
                || d.findElement(MENSAJE_EXITO).isDisplayed());

        String evidencia = tomarCaptura("04_edit_correo_duplicado");
        boolean permitioGuardar = driver.findElement(MENSAJE_EXITO).isDisplayed();

        if (permitioGuardar) {
            cerrarModal();
            imprimirResultado("4. Editar usuario con correo electrónico duplicado - camino no feliz",
                    "DEFECTO FUNCIONAL DETECTADO: El sistema permitió guardar un correo duplicado.",
                    evidencia);
        }
        assertFalse(permitioGuardar,
                "DEFECTO FUNCIONAL: El sistema permitió actualizar el usuario con un correo duplicado.");

        String textoAdvertencia = driver.findElement(MENSAJE_ADVERTENCIA).getText();
        assertTrue(textoAdvertencia.contains("Woah!"), "Se esperaba 'Woah!' pero fue: " + textoAdvertencia);
        assertTrue(textoAdvertencia.contains("That email is already taken."),
                "Se esperaba 'That email is already taken.' pero fue: " + textoAdvertencia);

        cerrarModal();
        assertEquals(1, driver.findElements(filaPorCorreo(correoUsuarioA)).size(),
                "El usuario A debe conservar su correo original");
        assertEquals(1, driver.findElements(filaPorCorreo(correoUsuarioB)).size(),
                "El usuario B debe mantener un único registro con su correo");

        imprimirResultado("4. Editar usuario con correo electrónico duplicado - camino no feliz",
                "PASSED - El sistema bloqueó el correo duplicado con mensaje: '" + textoAdvertencia.replace("\n", " ")
                        + "'.",
                evidencia);
    }

    @Test
    @Order(5)
    @DisplayName("5. Editar usuario con campos obligatorios vacíos")
    void prueba05_editarUsuarioConCamposVacios() {
        String correo = generarCorreoUnico("vacios");
        correosParaLimpiar.add(correo);

        abrirAplicacion();
        crearUsuarioDePrueba("Usuario Vacios", correo, "29", "Male");

        abrirModalEditarPorCorreo(correo);
        WebElement campoNombre = driver.findElement(By.name("name"));
        WebElement campoEmail = driver.findElement(By.name("email"));
        WebElement campoEdad = driver.findElement(By.name("age"));

        limpiarCampo(campoNombre);
        limpiarCampo(campoEmail);
        limpiarCampo(campoEdad);

        driver.findElement(By.xpath("//form//button[normalize-space()='Save']")).click();

        String mensajeValidacionNombre = obtenerMensajeValidacionHtml5(campoNombre);
        Boolean nombreValido = esCampoValidoHtml5(campoNombre);
        Boolean emailValido = esCampoValidoHtml5(campoEmail);
        Boolean edadValida = esCampoValidoHtml5(campoEdad);
        String evidencia = tomarCaptura("05_edit_campos_vacios");

        assertFalse(nombreValido, "El campo obligatorio Name no debería ser válido vacío");
        assertFalse(emailValido, "El campo obligatorio Email no debería ser válido vacío");
        assertFalse(edadValida, "El campo obligatorio Age no debería ser válido vacío");
        assertFalse(mensajeValidacionNombre.isEmpty(),
                "El navegador debe mostrar validación HTML5 'required' para Name vacío");
        assertFalse(driver.findElement(MENSAJE_EXITO).isDisplayed(),
                "No debe mostrarse mensaje de éxito al enviar campos vacíos");

        cerrarModal();
        WebElement fila = wait.until(ExpectedConditions.visibilityOfElementLocated(filaPorCorreo(correo)));
        assertTrue(fila.getText().contains("Usuario Vacios"),
                "Los datos originales deben permanecer intactos en la tabla");

        imprimirResultado("5. Editar usuario con campos obligatorios vacíos",
                "PASSED - Validación HTML5 'required' impidió guardar ('" + mensajeValidacionNombre + "').",
                evidencia);
    }

    @Test
    @Order(6)
    @Tag("funcional-rubrica")
    @DisplayName("6. Editar usuario con correo electrónico inválido")
    void prueba06_editarUsuarioConCorreoInvalido() {
        String correoOriginal = generarCorreoUnico("invalido");
        correosParaLimpiar.add(correoOriginal);

        abrirAplicacion();
        crearUsuarioDePrueba("Usuario Correo Invalido", correoOriginal, "33", "Female");

        // Subcaso A: formato sin '@' bloqueado por validación HTML5 type="email"
        abrirModalEditarPorCorreo(correoOriginal);
        WebElement campoEmail = driver.findElement(By.name("email"));
        limpiarCampo(campoEmail);
        campoEmail.sendKeys("correo-invalido");
        driver.findElement(By.xpath("//form//button[normalize-space()='Save']")).click();

        Boolean correoSinArrobaValido = esCampoValidoHtml5(campoEmail);
        String validacionHtml5 = obtenerMensajeValidacionHtml5(campoEmail);
        String evidenciaHtml5 = tomarCaptura("06_edit_correo_invalido_html5");

        assertFalse(correoSinArrobaValido, "Un correo sin '@' debe fallar validación HTML5 type='email'");
        assertFalse(validacionHtml5.isEmpty(), "Debe existir mensaje de validación HTML5 del navegador");
        assertFalse(driver.findElement(MENSAJE_EXITO).isDisplayed(),
                "No debe guardar cuando falla la validación HTML5");

        // Subcaso B: formato 'a@b' (pasa HTML5 básico, validado por el backend de la
        // app)
        limpiarCampo(campoEmail);
        campoEmail.sendKeys("a@b");
        driver.findElement(By.xpath("//form//button[normalize-space()='Save']")).click();

        WebElement advertencia = wait.until(ExpectedConditions.visibilityOfElementLocated(MENSAJE_ADVERTENCIA));
        String textoAdvertencia = advertencia.getText();
        String evidenciaBackend = tomarCaptura("06_edit_correo_invalido_backend");

        assertTrue(textoAdvertencia.contains("Woah!"), "Se esperaba 'Woah!' pero fue: " + textoAdvertencia);
        assertTrue(textoAdvertencia.contains("Email must be valid."),
                "Se esperaba 'Email must be valid.' pero fue: " + textoAdvertencia);

        cerrarModal();
        assertEquals(1, driver.findElements(filaPorCorreo(correoOriginal)).size(),
                "El usuario debe conservar su correo original tras rechazar el correo inválido");

        imprimirResultado("6. Editar usuario con correo electrónico inválido",
                "PASSED - Validación HTML5 ('" + validacionHtml5 + "') y validación backend ('"
                        + textoAdvertencia.replace("\n", " ") + "') activadas correctamente.",
                evidenciaHtml5 + " | " + evidenciaBackend);
    }

    @Test
    @Order(7)
    @DisplayName("7. Cancelar la edición de un usuario")
    void prueba07_cancelarEdicionDeUsuario() {
        String correoOriginal = generarCorreoUnico("cancel_edit");
        String correoModificado = generarCorreoUnico("no_guardado");
        correosParaLimpiar.add(correoOriginal);
        correosParaLimpiar.add(correoModificado);

        abrirAplicacion();
        crearUsuarioDePrueba("Nombre Original", correoOriginal, "40", "Male");

        abrirModalEditarPorCorreo(correoOriginal);
        // Nota real de UI: el modal Edit User no posee botón "Cancel"; se cancela
        // cerrando con 'i.close.icon'
        llenarFormularioUsuario("Nombre Modificado Sin Guardar", correoModificado, "99", "Female");
        String evidenciaAntesDeCancelar = tomarCaptura("07_cancelar_edit_modal");

        cerrarModal();

        WebElement fila = wait.until(ExpectedConditions.visibilityOfElementLocated(filaPorCorreo(correoOriginal)));
        String textoFila = fila.getText();
        String evidenciaTabla = tomarCaptura("07_cancelar_edit_tabla");

        assertTrue(textoFila.contains("Nombre Original"),
                "El nombre original debe permanecer intacto: " + textoFila);
        assertTrue(textoFila.contains("40"), "La edad original debe permanecer intacta: " + textoFila);
        assertTrue(driver.findElements(filaPorCorreo(correoModificado)).isEmpty(),
                "El correo modificado no debe haberse guardado");

        imprimirResultado("7. Cancelar la edición de un usuario",
                "PASSED - Modal cerrado con icono 'X' (sin botón Cancel dedicado); datos originales intactos.",
                evidenciaAntesDeCancelar + " | " + evidenciaTabla);
    }

    @Test
    @Order(8)
    @Tag("funcional-rubrica")
    @DisplayName("8. Eliminar usuario (Delete) - camino feliz")
    void prueba08_eliminarUsuarioConfirmando() {
        String correo = generarCorreoUnico("delete_ok");
        correosParaLimpiar.add(correo);

        abrirAplicacion();
        crearUsuarioDePrueba("Usuario A Eliminar", correo, "26", "Female");

        WebElement btnDelete = wait.until(ExpectedConditions.elementToBeClickable(botonDeletePorCorreo(correo)));
        btnDelete.click();

        WebElement modalDelete = wait.until(ExpectedConditions.visibilityOfElementLocated(MODAL_ACTIVO));
        assertTrue(modalDelete.getText().contains("Delete User"), "Debe abrirse el modal Delete User");
        assertTrue(modalDelete.getText().contains("Are you sure you want to delete"),
                "Debe mostrar el mensaje de confirmación");
        String evidenciaConfirmacion = tomarCaptura("08_delete_confirmacion");

        modalDelete.findElement(By.cssSelector("button.ui.red.button")).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(DIMMER_ACTIVO));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(filaPorCorreo(correo)));

        String evidenciaTabla = tomarCaptura("08_delete_eliminado");
        assertTrue(driver.findElements(filaPorCorreo(correo)).isEmpty(),
                "El usuario eliminado ya no debe aparecer en la lista");

        imprimirResultado("8. Eliminar usuario (Delete) - camino feliz",
                "PASSED - Usuario eliminado tras confirmar con el botón 'Yes'.",
                evidenciaConfirmacion + " | " + evidenciaTabla);
    }

    @Test
    @Order(9)
    @DisplayName("9. Cancelar la eliminación de un usuario")
    void prueba09_cancelarEliminacionDeUsuario() {
        String correo = generarCorreoUnico("delete_cancel");
        correosParaLimpiar.add(correo);

        abrirAplicacion();
        crearUsuarioDePrueba("Usuario No Eliminar", correo, "35", "Male");

        wait.until(ExpectedConditions.elementToBeClickable(botonDeletePorCorreo(correo))).click();
        WebElement modalDelete = wait.until(ExpectedConditions.visibilityOfElementLocated(MODAL_ACTIVO));
        String evidenciaModal = tomarCaptura("09_delete_cancelar_modal");

        WebElement botonNo = modalDelete.findElement(By.xpath(".//button[normalize-space()='No']"));
        botonNo.click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(DIMMER_ACTIVO));

        WebElement fila = wait.until(ExpectedConditions.visibilityOfElementLocated(filaPorCorreo(correo)));
        String evidenciaTabla = tomarCaptura("09_delete_cancelar_tabla");
        assertTrue(fila.getText().contains("Usuario No Eliminar"),
                "El usuario debe permanecer registrado tras cancelar la eliminación");

        imprimirResultado("9. Cancelar la eliminación de un usuario",
                "PASSED - Eliminación cancelada con botón 'No'; el usuario permanece en la tabla.",
                evidenciaModal + " | " + evidenciaTabla);
    }

    @Test
    @Order(10)
    @DisplayName("10. Funcionalidades restantes reales: lectura de tabla y enlaces externos")
    void prueba10_funcionalidadesRestantesTablaYEnlaces() {
        abrirAplicacion();

        // 10.1 Verificar lectura de estructura de tabla (READ) y encabezado principal
        WebElement titulo = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("h1.App-intro")));
        assertEquals("MERN CRUD", titulo.getText().trim());

        List<WebElement> encabezados = driver.findElements(By.cssSelector("table thead th"));
        List<String> nombresColumnas = new ArrayList<>();
        for (WebElement th : encabezados) {
            nombresColumnas.add(th.getText().trim());
        }
        assertEquals(Arrays.asList("Name", "Email", "Age", "Gender", "Actions"), nombresColumnas,
                "Las columnas de la tabla deben coincidir con Name, Email, Age, Gender, Actions");

        // 10.2 Verificar enlaces externos existentes en la interfaz (sin inventar
        // buscador/paginación inexistentes)
        WebElement enlaceGitHub = driver.findElement(By.xpath("//a[contains(.,'Fork me on GitHub')]"));
        WebElement enlaceShirts = driver.findElement(By.xpath("//a[contains(.,'Buy MERN Shirts')]"));

        assertEquals("https://github.com/cefjoeii/mern-crud", enlaceGitHub.getAttribute("href"));
        assertEquals("https://www.teepublic.com/en-au/user/codeweario/albums/4812-tech-stacks",
                enlaceShirts.getAttribute("href"));
        assertEquals("_blank", enlaceShirts.getAttribute("target"));

        // Confirmar que no existen buscadores, filtros ni paginación en la app
        assertTrue(driver.findElements(By.cssSelector("input[type='search'], .ui.pagination.menu")).isEmpty(),
                "La aplicación no cuenta con buscador ni paginación");

        String evidencia = tomarCaptura("10_funcionalidades_restantes");

        imprimirResultado("10. Funcionalidades restantes (tabla READ y enlaces externos)",
                "PASSED - Encabezados de tabla y enlaces ('Fork me on GitHub', 'Buy MERN Shirts') verificados. "
                        + "No existen buscador, filtros ni paginación en la app.",
                evidencia);
    }

    @Test
    @Order(11)
    @Tag("funcional-rubrica")
    @DisplayName("11. Buscar usuario en la tabla")
    void prueba11_buscarUsuarioEnTabla() {
        String nombreConocido = "Sofia Busqueda";
        String correoConocido = generarCorreoUnico("buscar");
        correosParaLimpiar.add(correoConocido);

        abrirAplicacion();
        crearUsuarioDePrueba(nombreConocido, correoConocido, "27", "Female");

        // La aplicación no tiene campo de búsqueda, por lo que se localiza el registro
        // en las filas de la tabla
        List<WebElement> filas = wait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector("table tbody tr")));
        WebElement filaEncontrada = null;
        for (WebElement fila : filas) {
            if (fila.getText().contains(correoConocido)) {
                filaEncontrada = fila;
                break;
            }
        }

        assertTrue(filaEncontrada != null, "Debe encontrarse el usuario registrado en la tabla");
        String textoFila = filaEncontrada.getText();
        assertTrue(textoFila.contains(nombreConocido), "No coincide el nombre en la fila: " + textoFila);
        assertTrue(textoFila.contains(correoConocido), "No coincide el correo en la fila: " + textoFila);
        assertTrue(textoFila.contains("27"), "No coincide la edad en la fila: " + textoFila);

        String evidencia = tomarCaptura("11_buscar_usuario_tabla");
        imprimirResultado("11. Buscar usuario en la tabla",
                "PASSED - Usuario localizado directamente en las filas de la tabla.",
                evidencia);
    }

    private void abrirAplicacion() {
        driver.get(BASE_URL);
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Add New']")));
    }

    private void crearUsuarioDePrueba(String nombre, String email, String edad, String genero) {
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Add New']"))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("name")));
        llenarFormularioUsuario(nombre, email, edad, genero);
        driver.findElement(By.xpath("//form//button[normalize-space()='Add']")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(MENSAJE_EXITO));
        cerrarModal();
        wait.until(ExpectedConditions.visibilityOfElementLocated(filaPorCorreo(email)));
    }

    private void abrirModalEditarPorCorreo(String email) {
        wait.until(ExpectedConditions.elementToBeClickable(botonEditPorCorreo(email))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(MODAL_ACTIVO));
        // El modal Edit User carga los datos de forma asíncrona vía API; esperar a que
        // se llenen antes de editar
        wait.until(d -> !d.findElement(By.name("name")).getAttribute("value").isEmpty());
    }

    private void llenarFormularioUsuario(String nombre, String email, String edad, String genero) {
        WebElement campoNombre = driver.findElement(By.name("name"));
        limpiarCampo(campoNombre);
        campoNombre.sendKeys(nombre);

        WebElement campoEmail = driver.findElement(By.name("email"));
        limpiarCampo(campoEmail);
        campoEmail.sendKeys(email);

        WebElement campoEdad = driver.findElement(By.name("age"));
        limpiarCampo(campoEdad);
        campoEdad.sendKeys(edad);

        driver.findElement(By.cssSelector("div.ui.selection.dropdown")).click();
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[@role='option'][.//span[normalize-space()='" + genero + "']]"))).click();
    }

    private void limpiarCampo(WebElement elemento) {
        elemento.click();
        elemento.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
    }

    private void cerrarModal() {
        List<WebElement> botonesCerrar = driver
                .findElements(By.cssSelector("div.ui.modal.visible.active i.close.icon"));
        if (!botonesCerrar.isEmpty()) {
            botonesCerrar.get(0).click();
            wait.until(ExpectedConditions.invisibilityOfElementLocated(DIMMER_ACTIVO));
        }
    }

    private void eliminarUsuarioPruebaSiExiste(String email) {
        try {
            cerrarModal();
            By btnEliminar = botonDeletePorCorreo(email);
            while (!driver.findElements(btnEliminar).isEmpty()) {
                wait.until(ExpectedConditions.elementToBeClickable(btnEliminar)).click();
                wait.until(ExpectedConditions.elementToBeClickable(
                        By.cssSelector("div.ui.modal.visible.active button.ui.red.button"))).click();
                wait.until(ExpectedConditions.invisibilityOfElementLocated(DIMMER_ACTIVO));
                wait.until(ExpectedConditions.invisibilityOfElementLocated(filaPorCorreo(email)));
            }
        } catch (Exception ignored) {
            // No ocultar el resultado real de la prueba si falla la limpieza
        }
    }

    private Boolean esCampoValidoHtml5(WebElement campo) {
        return (Boolean) js.executeScript("return arguments[0].checkValidity();", campo);
    }

    private String obtenerMensajeValidacionHtml5(WebElement campo) {
        Object msg = js.executeScript("return arguments[0].validationMessage;", campo);
        return msg == null ? "" : msg.toString();
    }

    private String generarCorreoUnico(String prefijo) {
        return "sel_" + prefijo + "_" + UUID.randomUUID().toString().substring(0, 6) + "@correo.com";
    }

    private By filaPorCorreo(String email) {
        return By.xpath("//tr[td[contains(text(),'" + email + "')]]");
    }

    private By botonEditPorCorreo(String email) {
        return By.xpath("//tr[td[contains(text(),'" + email + "')]]//button[normalize-space()='Edit']");
    }

    private By botonDeletePorCorreo(String email) {
        return By.xpath("//tr[td[contains(text(),'" + email + "')]]//button[normalize-space()='Delete']");
    }

    private String tomarCaptura(String nombreArchivo) {
        try {
            byte[] bytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Path destino = CARPETA_EVIDENCIAS.resolve(nombreArchivo + ".png");
            Files.write(destino, bytes);
            return destino.toString();
        } catch (IOException e) {
            return "Error al guardar captura: " + e.getMessage();
        }
    }

    private void imprimirResultado(String prueba, String detalle, String rutaCaptura) {
        System.out.println("============================================================");
        System.out.println("[PRUEBA] " + prueba);
        System.out.println("[RESULTADO] " + detalle);
        System.out.println("[EVIDENCIA] " + rutaCaptura);
        System.out.println("============================================================");
    }
}

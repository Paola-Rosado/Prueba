package com.fca.desarrollo.funcionales;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Pruebas funcionales con Selenium 4.54.0 y Chrome")
public class UsuarioFuncionalTest {

    private static final String URL_APLICACION = "https://mern-crud-mpfr.onrender.com/";
    private static final Duration TIEMPO_ESPERA = Duration.ofSeconds(60);

    private static final By BOTON_ADD_NEW = By.xpath("//button[normalize-space()='Add New']");
    private static final By MODAL_ACTIVO = By.cssSelector("div.ui.modal.visible.active");
    private static final By DIMMER_ACTIVO = By.cssSelector("div.ui.modals.dimmer.visible.active");
    private static final By MENSAJE_EXITO = By.cssSelector(".ui.green.success.message");
    private static final By MENSAJE_ADVERTENCIA = By.cssSelector(".ui.yellow.warning.message");

    private WebDriver driver;
    private WebDriverWait wait;
    private JavascriptExecutor js;
    private List<String> correosParaLimpiar;

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, TIEMPO_ESPERA);
        js = (JavascriptExecutor) driver;
        correosParaLimpiar = new ArrayList<>();
    }

    @AfterEach
    void tearDown() {
        try {
            if (driver != null && correosParaLimpiar != null) {
                for (String correo : correosParaLimpiar) {
                    eliminarUsuarioSiExiste(correo);
                }
            }
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }

    @Test
    @Order(1)
    @DisplayName("1. Crear un usuario - camino feliz")
    void crearUsuarioCaminoFeliz() {
        String correo = generarCorreoUnico("crear");
        correosParaLimpiar.add(correo);

        abrirAplicacion();
        abrirModalAddNew();
        llenarFormulario("Ana Prueba", correo, "25", "Female");
        driver.findElement(By.xpath("//form//button[normalize-space()='Add']")).click();

        WebElement mensajeExito = wait.until(ExpectedConditions.visibilityOfElementLocated(MENSAJE_EXITO));
        assertTrue(mensajeExito.getText().contains("Successfully added!"));

        cerrarModal();

        WebElement fila = wait.until(ExpectedConditions.visibilityOfElementLocated(filaPorCorreo(correo)));
        String textoFila = fila.getText();
        assertTrue(textoFila.contains("Ana Prueba"));
        assertTrue(textoFila.contains(correo));
        assertTrue(textoFila.contains("25"));
    }

    @Test
    @Order(2)
    @DisplayName("2. Crear usuario con correo repetido - camino no feliz")
    void crearUsuarioCorreoRepetido() {
        String correoRepetido = generarCorreoUnico("duplicado");
        correosParaLimpiar.add(correoRepetido);

        abrirAplicacion();
        crearUsuarioDePrueba("Usuario Original", correoRepetido, "28", "Male");

        abrirModalAddNew();
        llenarFormulario("Usuario Duplicado", correoRepetido, "30", "Female");
        driver.findElement(By.xpath("//form//button[normalize-space()='Add']")).click();

        WebElement advertencia = wait.until(ExpectedConditions.visibilityOfElementLocated(MENSAJE_ADVERTENCIA));
        assertTrue(advertencia.getText().contains("That email is already taken."));

        cerrarModal();
        assertEquals(1, driver.findElements(filaPorCorreo(correoRepetido)).size());
    }

    @Test
    @Order(3)
    @DisplayName("3. Actualizar usuario - camino feliz")
    void actualizarUsuarioCaminoFeliz() {
        String correoInicial = generarCorreoUnico("editar_orig");
        String correoActualizado = generarCorreoUnico("editar_nuevo");
        correosParaLimpiar.add(correoInicial);
        correosParaLimpiar.add(correoActualizado);

        abrirAplicacion();
        crearUsuarioDePrueba("Luis Inicial", correoInicial, "24", "Male");

        abrirModalEditarPorCorreo(correoInicial);
        llenarFormulario("Luis Actualizado", correoActualizado, "31", "Female");
        driver.findElement(By.xpath("//form//button[normalize-space()='Save']")).click();

        WebElement mensajeExito = wait.until(ExpectedConditions.visibilityOfElementLocated(MENSAJE_EXITO));
        assertTrue(mensajeExito.getText().contains("Successfully updated!"));

        cerrarModal();

        WebElement filaActualizada = wait.until(
                ExpectedConditions.visibilityOfElementLocated(filaPorCorreo(correoActualizado)));
        String textoFila = filaActualizada.getText();
        assertTrue(textoFila.contains("Luis Actualizado"));
        assertTrue(textoFila.contains(correoActualizado));
        assertTrue(textoFila.contains("31"));
        assertTrue(driver.findElements(filaPorCorreo(correoInicial)).isEmpty());
    }

    @Test
    @Order(4)
    @DisplayName("4. Actualizar usuario con correo invalido - camino no feliz")
    void actualizarUsuarioCorreoInvalido() {
        String correoOriginal = generarCorreoUnico("invalido");
        correosParaLimpiar.add(correoOriginal);

        abrirAplicacion();
        crearUsuarioDePrueba("Carlos Prueba", correoOriginal, "29", "Male");

        abrirModalEditarPorCorreo(correoOriginal);
        WebElement campoEmail = driver.findElement(By.name("email"));
        limpiarCampo(campoEmail);
        campoEmail.sendKeys("correoIncorrecto");
        driver.findElement(By.xpath("//form//button[normalize-space()='Save']")).click();

        Boolean correoValido = (Boolean) js.executeScript("return arguments[0].checkValidity();", campoEmail);
        String mensajeValidacion = String.valueOf(
                js.executeScript("return arguments[0].validationMessage;", campoEmail));

        assertFalse(correoValido);
        assertFalse(mensajeValidacion.isEmpty());
        assertFalse(driver.findElement(MENSAJE_EXITO).isDisplayed());

        cerrarModal();

        WebElement fila = wait.until(ExpectedConditions.visibilityOfElementLocated(filaPorCorreo(correoOriginal)));
        assertTrue(fila.getText().contains("Carlos Prueba"));
        assertTrue(fila.getText().contains(correoOriginal));
    }

    @Test
    @Order(5)
    @DisplayName("5. Borrar usuario")
    void borrarUsuario() {
        String correo = generarCorreoUnico("borrar");
        correosParaLimpiar.add(correo);

        abrirAplicacion();
        crearUsuarioDePrueba("Usuario Borrar", correo, "26", "Female");

        wait.until(ExpectedConditions.elementToBeClickable(botonDeletePorCorreo(correo))).click();
        WebElement modalDelete = wait.until(ExpectedConditions.visibilityOfElementLocated(MODAL_ACTIVO));
        assertTrue(modalDelete.getText().contains("Delete User"));

        modalDelete.findElement(By.cssSelector("button.ui.red.button")).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(DIMMER_ACTIVO));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(filaPorCorreo(correo)));

        assertTrue(driver.findElements(filaPorCorreo(correo)).isEmpty());
    }

    @Test
    @Order(6)
    @DisplayName("6. Buscar usuario en la tabla")
    void buscarUsuarioEnTabla() {
        String nombreConocido = "Sofia Busqueda";
        String correoConocido = generarCorreoUnico("buscar");
        correosParaLimpiar.add(correoConocido);

        abrirAplicacion();
        crearUsuarioDePrueba(nombreConocido, correoConocido, "27", "Female");

        // La aplicacion no cuenta con campo de busqueda, por lo que se localiza en la tabla
        List<WebElement> filas = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector("table tbody tr")));
        WebElement filaEncontrada = null;
        for (WebElement fila : filas) {
            if (fila.getText().contains(correoConocido)) {
                filaEncontrada = fila;
                break;
            }
        }

        assertTrue(filaEncontrada != null, "Debe encontrarse el usuario registrado en la tabla");
        String textoFila = filaEncontrada.getText();
        assertTrue(textoFila.contains(nombreConocido));
        assertTrue(textoFila.contains(correoConocido));
        assertTrue(textoFila.contains("27"));
    }

    private void abrirAplicacion() {
        driver.get(URL_APLICACION);
        wait.until(ExpectedConditions.elementToBeClickable(BOTON_ADD_NEW));
    }

    private void abrirModalAddNew() {
        wait.until(ExpectedConditions.elementToBeClickable(BOTON_ADD_NEW)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("name")));
    }

    private void abrirModalEditarPorCorreo(String email) {
        wait.until(ExpectedConditions.elementToBeClickable(botonEditPorCorreo(email))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(MODAL_ACTIVO));
        wait.until(d -> !d.findElement(By.name("name")).getAttribute("value").isEmpty());
    }

    private void crearUsuarioDePrueba(String nombre, String email, String edad, String genero) {
        abrirModalAddNew();
        llenarFormulario(nombre, email, edad, genero);
        driver.findElement(By.xpath("//form//button[normalize-space()='Add']")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(MENSAJE_EXITO));
        cerrarModal();
        wait.until(ExpectedConditions.visibilityOfElementLocated(filaPorCorreo(email)));
    }

    private void llenarFormulario(String nombre, String email, String edad, String genero) {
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
        List<WebElement> botonesCerrar = driver.findElements(By.cssSelector("div.ui.modal.visible.active i.close.icon"));
        if (!botonesCerrar.isEmpty()) {
            botonesCerrar.get(0).click();
            wait.until(ExpectedConditions.invisibilityOfElementLocated(DIMMER_ACTIVO));
        }
    }

    private void eliminarUsuarioSiExiste(String email) {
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
            // Evitar ocultar fallos reales de las pruebas durante la limpieza
        }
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
}

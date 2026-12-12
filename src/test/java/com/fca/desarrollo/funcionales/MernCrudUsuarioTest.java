package com.fca.desarrollo.funcionales;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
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
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Pruebas funcionales en Chrome para MERN CRUD (Creación de usuario)")
public class MernCrudUsuarioTest {

    private static final String BASE_URL = "https://mern-crud-mpfr.onrender.com/";
    private static final Duration WAIT_TIMEOUT = Duration.ofSeconds(60);
    private static final Path CARPETA_EVIDENCIAS = Paths.get("evidencias");
    private static final By DIMMER_ACTIVO = By.cssSelector("div.ui.modals.dimmer.visible.active");

    private WebDriver driver;
    private WebDriverWait wait;
    private String correoDePruebaParaLimpiar;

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
        correoDePruebaParaLimpiar = null;
    }

    @AfterEach
    void tearDown() {
        try {
            if (driver != null && correoDePruebaParaLimpiar != null) {
                eliminarUsuarioSiExiste(correoDePruebaParaLimpiar);
            }
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }

    @Test
    @Order(1)
    @Tag("funcional-rubrica")
    @DisplayName("1. Crear usuario (Add New User) - camino feliz")
    void crearUsuarioNuevo_datosValidos_creaUsuarioYLoMuestraEnTabla() {
        String correoUnico = generarCorreoUnico();
        correoDePruebaParaLimpiar = correoUnico;

        driver.get(BASE_URL);
        abrirFormularioAddNew();
        llenarYEnviarUsuario("Ana Prueba", correoUnico, "25", "Female");

        WebElement mensajeExito = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".ui.green.success.message")));
        String textoExito = mensajeExito.getText();
        String evidenciaModal = tomarCaptura("01_crear_usuario_exito_modal");

        assertTrue(textoExito.contains("Nice one!"), "Se esperaba encabezado 'Nice one!' pero fue: " + textoExito);
        assertTrue(textoExito.contains("Successfully added!"),
                "Se esperaba 'Successfully added!' pero fue: " + textoExito);

        cerrarModal();

        WebElement filaUsuario = wait.until(
                ExpectedConditions.visibilityOfElementLocated(filaPorCorreo(correoUnico)));
        String evidenciaTabla = tomarCaptura("01_crear_usuario_exito_tabla");
        assertTrue(filaUsuario.getText().contains("Ana Prueba"));

        imprimirResultado("1. Crear usuario (Add New User) - camino feliz",
                "PASSED - Usuario creado correctamente y mostrado en la tabla.",
                evidenciaModal + " | " + evidenciaTabla);
    }

    @Test
    @Order(2)
    @Tag("funcional-rubrica")
    @DisplayName("2. Crear usuario con correo electrónico duplicado - camino no feliz")
    void crearUsuarioConCorreoRepetido_muestraMensajeDeCorreoYaRegistrado() {
        String correoRepetido = generarCorreoUnico();
        correoDePruebaParaLimpiar = correoRepetido;

        driver.get(BASE_URL);

        // Primer registro con el correo único
        abrirFormularioAddNew();
        llenarYEnviarUsuario("Usuario Original", correoRepetido, "28", "Male");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".ui.green.success.message")));
        cerrarModal();

        // Segundo intento reutilizando el mismo correo
        abrirFormularioAddNew();
        llenarYEnviarUsuario("Usuario Duplicado", correoRepetido, "30", "Female");

        WebElement mensajeAdvertencia = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".ui.yellow.warning.message")));
        String textoAdvertencia = mensajeAdvertencia.getText();
        String evidencia = tomarCaptura("02_crear_usuario_correo_duplicado");

        assertTrue(textoAdvertencia.contains("Woah!"),
                "Se esperaba encabezado 'Woah!' pero fue: " + textoAdvertencia);
        assertTrue(textoAdvertencia.contains("That email is already taken."),
                "Se esperaba 'That email is already taken.' pero fue: " + textoAdvertencia);

        cerrarModal();

        imprimirResultado("2. Crear usuario con correo electrónico duplicado - camino no feliz",
                "PASSED - El sistema impidió el registro duplicado ('" + textoAdvertencia.replace("\n", " ") + "').",
                evidencia);
    }

    private String generarCorreoUnico() {
        return "selenium_" + UUID.randomUUID().toString().substring(0, 8) + "@correo.com";
    }

    private void abrirFormularioAddNew() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space()='Add New']"))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("name")));
    }

    private void llenarYEnviarUsuario(String nombre, String email, String edad, String genero) {
        WebElement campoNombre = driver.findElement(By.name("name"));
        campoNombre.clear();
        campoNombre.sendKeys(nombre);

        WebElement campoEmail = driver.findElement(By.name("email"));
        campoEmail.clear();
        campoEmail.sendKeys(email);

        WebElement campoEdad = driver.findElement(By.name("age"));
        campoEdad.clear();
        campoEdad.sendKeys(edad);

        driver.findElement(By.cssSelector("div.ui.selection.dropdown")).click();
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[@role='option'][.//span[normalize-space()='" + genero + "']]"))).click();

        driver.findElement(By.xpath("//form//button[normalize-space()='Add']")).click();
    }

    private void cerrarModal() {
        By modalActivo = By.cssSelector("div.ui.modal.visible.active");
        if (!driver.findElements(modalActivo).isEmpty()) {
            driver.findElement(By.cssSelector("div.ui.modal.visible.active i.close.icon")).click();
            wait.until(ExpectedConditions.invisibilityOfElementLocated(DIMMER_ACTIVO));
        }
    }

    private void eliminarUsuarioSiExiste(String email) {
        try {
            cerrarModal();
            By botonEliminar = By
                    .xpath("//tr[td[contains(text(),'" + email + "')]]//button[normalize-space()='Delete']");
            if (driver.findElements(botonEliminar).isEmpty()) {
                return;
            }
            driver.findElement(botonEliminar).click();
            wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("div.ui.modal.visible.active button.red"))).click();
            wait.until(ExpectedConditions.invisibilityOfElementLocated(DIMMER_ACTIVO));
            wait.until(ExpectedConditions.invisibilityOfElementLocated(filaPorCorreo(email)));
        } catch (Exception ignored) {
            // No ocultar el resultado real de la prueba si falla la limpieza
        }
    }

    private By filaPorCorreo(String email) {
        return By.xpath("//tr[td[contains(text(),'" + email + "')]]");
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

package com.fca.desarrollo.integracion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.dbunit.Assertion;
import org.dbunit.database.DatabaseConfig;
import org.dbunit.database.IDatabaseConnection;
import org.dbunit.dataset.DefaultTable;
import org.dbunit.dataset.IDataSet;
import org.dbunit.dataset.ITable;
import org.dbunit.dataset.SortedTable;
import org.dbunit.dataset.xml.FlatXmlDataSetBuilder;
import org.dbunit.ext.mysql.MySqlConnection;
import org.dbunit.ext.mysql.MySqlDataTypeFactory;
import org.dbunit.ext.mysql.MySqlMetadataHandler;
import org.dbunit.operation.DatabaseOperation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import com.fca.desarrollo.unitarias.unitcrud.dao.DAOUsuarioMySQL;
import com.fca.desarrollo.unitarias.unitcrud.dao.modelo.Usuario;
import com.fca.desarrollo.unitarias.unitcrud.servicio.UsuarioServicio;

@Tag("integracion-rubrica")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Pruebas de integración con DBUnit y MySQL (Docker) para UsuarioServicio")
public class UsuarioServicioIntegrationTest {

    private static final String TEST_SCHEMA = "calidad2026_test";
    private static final Map<String, String> ENV_LOCAL = cargarEnvLocal();
    private static final String SERVER_URL = resolverConfig(
            "db.server.url",
            "DB_SERVER_URL",
            "jdbc:mysql://localhost:3307/?allowMultiQueries=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    private static final String TEST_DB_URL = resolverConfig(
            "db.url",
            "DB_URL",
            "jdbc:mysql://localhost:3307/" + TEST_SCHEMA
                    + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    private static final String DB_USER = resolverConfig("db.user", "DB_USER", null);
    private static final String DB_PASSWORD = resolverConfig("db.password", "DB_PASSWORD", null);

    private DAOUsuarioMySQL dao;
    private UsuarioServicio usuarioServicio;
    private IDatabaseConnection dbUnitConnection;

    @BeforeAll
    static void inicializarEsquemaDePruebas() throws Exception {
        if (DB_USER == null || DB_USER.isBlank() || DB_PASSWORD == null) {
            throw new IllegalStateException(
                    "Faltan credenciales de BD. Configura DB_USER y DB_PASSWORD en .env o variables de entorno.");
        }
        Class.forName("com.mysql.cj.jdbc.Driver");
        String schemaSql = leerRecursoTexto("schema.sql");
        try (Connection conn = DriverManager.getConnection(SERVER_URL, DB_USER, DB_PASSWORD);
                Statement stmt = conn.createStatement()) {
            stmt.execute(schemaSql);
        }
    }

    private static String resolverConfig(String prop, String envKey, String fallback) {
        String p = System.getProperty(prop);
        if (p != null && !p.isBlank()) {
            return p.trim();
        }
        String e = System.getenv(envKey);
        if (e != null && !e.isBlank()) {
            return e.trim();
        }
        String f = ENV_LOCAL.get(envKey);
        if (f != null && !f.isBlank()) {
            return f.trim();
        }
        return fallback;
    }

    private static Map<String, String> cargarEnvLocal() {
        Map<String, String> valores = new HashMap<>();
        Path rutaEnv = Paths.get(".env");
        if (!Files.exists(rutaEnv)) {
            return valores;
        }
        try {
            for (String linea : Files.readAllLines(rutaEnv, StandardCharsets.UTF_8)) {
                String limpia = linea.trim();
                if (limpia.isEmpty() || limpia.startsWith("#")) {
                    continue;
                }
                int sep = limpia.indexOf('=');
                if (sep > 0) {
                    valores.put(limpia.substring(0, sep).trim(), limpia.substring(sep + 1).trim());
                }
            }
        } catch (IOException ignored) {
            // Se mantienen variables de entorno o propiedades -D
        }
        return valores;
    }

    @BeforeEach
    void setUp() throws Exception {
        dao = new DAOUsuarioMySQL(TEST_DB_URL, DB_USER, DB_PASSWORD);
        usuarioServicio = new UsuarioServicio(dao);

        dbUnitConnection = new MySqlConnection(dao.getConnection(), TEST_SCHEMA);
        DatabaseConfig config = dbUnitConnection.getConfig();
        config.setProperty(DatabaseConfig.FEATURE_CASE_SENSITIVE_TABLE_NAMES, Boolean.TRUE);
        config.setProperty(DatabaseConfig.PROPERTY_DATATYPE_FACTORY, new MySqlDataTypeFactory());
        config.setProperty(DatabaseConfig.PROPERTY_METADATA_HANDLER, new MySqlMetadataHandler());

        // Reiniciar el autoincremental antes de CLEAN_INSERT para controlar los IDs generados
        try (Statement stmt = dao.getConnection().createStatement()) {
            stmt.execute("TRUNCATE TABLE Usuario");
        }
        IDataSet dataSetInicial = cargarDataSet("datasets/dataset-inicial.xml");
        DatabaseOperation.CLEAN_INSERT.execute(dbUnitConnection, dataSetInicial);
    }

    @AfterEach
    void tearDown() throws Exception {
        if (dbUnitConnection != null) {
            dbUnitConnection.close();
        }
    }

    @Test
    @Order(1)
    @DisplayName("1. Crear un usuario comparando XML con DBUnit")
    void crearUsuario_comparandoConXml() throws Exception {
        Usuario creado = usuarioServicio.createUser("Carlos Ruiz", "carlos@correo.com", "claveNueva1");

        assertNotNull(creado);
        assertEquals(3, creado.getId());

        ITable tablaEsperada = cargarDataSet("datasets/esperado-crear-usuario.xml").getTable("Usuario");
        ITable tablaReal = dbUnitConnection.createDataSet().getTable("Usuario");

        compararTablasOrdenadasPorId(tablaEsperada, tablaReal);
    }

    @Test
    @Order(2)
    @DisplayName("2. Borrar un usuario comparando XML con DBUnit")
    void borrarUsuario_comparandoConXml() throws Exception {
        boolean eliminado = usuarioServicio.deleteUser(2);

        assertTrue(eliminado);

        ITable tablaEsperada = cargarDataSet("datasets/esperado-borrar-usuario.xml").getTable("Usuario");
        ITable tablaReal = dbUnitConnection.createDataSet().getTable("Usuario");

        compararTablasOrdenadasPorId(tablaEsperada, tablaReal);
    }

    @Test
    @Order(3)
    @DisplayName("3. Actualizar password comparando XML con DBUnit")
    void actualizarPassword_comparandoConXml() throws Exception {
        Usuario cambios = new Usuario(null, "ana@correo.com", "claveNueva16", 1);

        Usuario actualizado = usuarioServicio.updateUser(cambios);

        assertNotNull(actualizado);
        assertEquals("claveNueva16", actualizado.getPassword());

        ITable tablaEsperada = cargarDataSet("datasets/esperado-actualizar-password.xml").getTable("Usuario");
        ITable tablaReal = dbUnitConnection.createDataSet().getTable("Usuario");

        compararTablasOrdenadasPorId(tablaEsperada, tablaReal);
    }

    @Test
    @Order(4)
    @DisplayName("4. Buscar por email comparando XML con DBUnit")
    void buscarPorEmail_comparandoConXml() throws Exception {
        Usuario encontrado = usuarioServicio.findUserByEmail("ana@correo.com");

        assertNotNull(encontrado);

        ITable tablaEsperada = cargarDataSet("datasets/esperado-buscar-email.xml").getTable("Usuario");
        ITable tablaReal = construirTablaDesdeUsuarios(Arrays.asList(encontrado), tablaEsperada);

        compararTablasOrdenadasPorId(tablaEsperada, tablaReal);
    }

    @Test
    @Order(5)
    @DisplayName("5. Buscar todos los usuarios comparando XML con DBUnit")
    void buscarTodos_comparandoConXml() throws Exception {
        List<Usuario> usuarios = usuarioServicio.findAllUsers();

        assertEquals(2, usuarios.size());

        ITable tablaEsperada = cargarDataSet("datasets/esperado-buscar-todos.xml").getTable("Usuario");
        ITable tablaReal = construirTablaDesdeUsuarios(usuarios, tablaEsperada);

        compararTablasOrdenadasPorId(tablaEsperada, tablaReal);
    }

    /**
     * Construye una tabla DBUnit en memoria a partir de los resultados reales de
     * {@link UsuarioServicio} para validarlos contra el dataset XML esperado.
     */
    private ITable construirTablaDesdeUsuarios(List<Usuario> usuarios, ITable tablaReferencia) throws Exception {
        DefaultTable tabla = new DefaultTable(tablaReferencia.getTableMetaData());
        for (Usuario u : usuarios) {
            tabla.addRow(new Object[] {
                    String.valueOf(u.getId()),
                    u.getNombre(),
                    u.getEmail(),
                    u.getPassword()
            });
        }
        return tabla;
    }

    private void compararTablasOrdenadasPorId(ITable esperada, ITable real) throws Exception {
        SortedTable esperadaOrdenada = new SortedTable(esperada, new String[] { "id" });
        SortedTable realOrdenada = new SortedTable(real, new String[] { "id" });
        esperadaOrdenada.setUseComparable(true);
        realOrdenada.setUseComparable(true);
        Assertion.assertEquals(esperadaOrdenada, realOrdenada);
    }

    private IDataSet cargarDataSet(String rutaRecurso) throws Exception {
        try (InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream(rutaRecurso)) {
            if (is == null) {
                throw new IllegalArgumentException("No se encontró el archivo dataset: " + rutaRecurso);
            }
            return new FlatXmlDataSetBuilder().setColumnSensing(true).build(is);
        }
    }

    private static String leerRecursoTexto(String rutaRecurso) throws IOException {
        try (InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream(rutaRecurso)) {
            if (is == null) {
                throw new IllegalArgumentException("No se encontró el recurso: " + rutaRecurso);
            }
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}

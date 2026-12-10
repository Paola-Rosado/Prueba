package com.fca.desarrollo.integracion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import com.fca.desarrollo.conexion.ConexionBD;
import com.fca.desarrollo.dao.UsuarioDAO;
import com.fca.desarrollo.modelo.Usuario;
import com.fca.desarrollo.servicio.UsuarioServicio;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Pruebas de integracion con DBUnit para UsuarioServicio")
public class UsuarioServicioIntegracionTest {

    private ConexionBD conexionBD;
    private Connection jdbcConnection;
    private IDatabaseConnection dbUnitConnection;
    private UsuarioServicio usuarioServicio;

    @BeforeEach
    void setUp() throws Exception {
        conexionBD = new ConexionBD();
        jdbcConnection = conexionBD.abrirConexion();
        usuarioServicio = new UsuarioServicio(new UsuarioDAO(conexionBD));

        dbUnitConnection = new MySqlConnection(jdbcConnection, conexionBD.getNombreEsquema());
        DatabaseConfig config = dbUnitConnection.getConfig();
        config.setProperty(DatabaseConfig.FEATURE_CASE_SENSITIVE_TABLE_NAMES, Boolean.TRUE);
        config.setProperty(DatabaseConfig.PROPERTY_DATATYPE_FACTORY, new MySqlDataTypeFactory());
        config.setProperty(DatabaseConfig.PROPERTY_METADATA_HANDLER, new MySqlMetadataHandler());
    }

    @AfterEach
    void tearDown() throws Exception {
        if (dbUnitConnection != null) {
            dbUnitConnection.close();
        }
        if (jdbcConnection != null && !jdbcConnection.isClosed()) {
            jdbcConnection.close();
        }
    }

    @Test
    @Order(1)
    @DisplayName("1. Crear un usuario")
    void crearUsuario() throws Exception {
        prepararDatasetInicial("datasets/crearUsuarioInicial.xml");

        Usuario creado = usuarioServicio.crearUsuario("Carlos Ruiz", "carlos@correo.com", "claveNueva1");

        assertNotNull(creado);
        assertEquals(3, creado.getId());

        ITable tablaEsperada = cargarDataSet("datasets/crearUsuarioEsperado.xml").getTable("Usuario");
        ITable tablaReal = dbUnitConnection.createDataSet().getTable("Usuario");
        compararTablasOrdenadasPorId(tablaEsperada, tablaReal);
    }

    @Test
    @Order(2)
    @DisplayName("2. Borrar usuario")
    void borrarUsuario() throws Exception {
        prepararDatasetInicial("datasets/borrarUsuarioInicial.xml");

        boolean eliminado = usuarioServicio.borrarUsuario(2);

        assertTrue(eliminado);

        ITable tablaEsperada = cargarDataSet("datasets/borrarUsuarioEsperado.xml").getTable("Usuario");
        ITable tablaReal = dbUnitConnection.createDataSet().getTable("Usuario");
        compararTablasOrdenadasPorId(tablaEsperada, tablaReal);
    }

    @Test
    @Order(3)
    @DisplayName("3. Actualizar password")
    void actualizarPassword() throws Exception {
        prepararDatasetInicial("datasets/actualizarPasswordInicial.xml");

        Usuario actualizado = usuarioServicio.actualizarPassword(1, "claveNueva16");

        assertNotNull(actualizado);
        assertEquals("claveNueva16", actualizado.getPassword());

        ITable tablaEsperada = cargarDataSet("datasets/actualizarPasswordEsperado.xml").getTable("Usuario");
        ITable tablaReal = dbUnitConnection.createDataSet().getTable("Usuario");
        compararTablasOrdenadasPorId(tablaEsperada, tablaReal);
    }

    @Test
    @Order(4)
    @DisplayName("4. Buscar por email")
    void buscarPorEmail() throws Exception {
        prepararDatasetInicial("datasets/buscarPorEmailInicial.xml");

        Usuario encontrado = usuarioServicio.buscarPorEmail("ana@correo.com");

        assertNotNull(encontrado);

        ITable tablaEsperada = cargarDataSet("datasets/buscarPorEmailEsperado.xml").getTable("Usuario");
        DefaultTable tablaReal = new DefaultTable(tablaEsperada.getTableMetaData());
        tablaReal.addRow(new Object[] {
                String.valueOf(encontrado.getId()),
                encontrado.getNombre(),
                encontrado.getEmail(),
                encontrado.getPassword()
        });

        compararTablasOrdenadasPorId(tablaEsperada, tablaReal);
    }

    @Test
    @Order(5)
    @DisplayName("5. Buscar todos")
    void buscarTodos() throws Exception {
        prepararDatasetInicial("datasets/buscarTodosInicial.xml");

        List<Usuario> usuarios = usuarioServicio.buscarTodos();

        assertEquals(2, usuarios.size());

        ITable tablaEsperada = cargarDataSet("datasets/buscarTodosEsperado.xml").getTable("Usuario");
        DefaultTable tablaReal = new DefaultTable(tablaEsperada.getTableMetaData());
        for (Usuario usuario : usuarios) {
            tablaReal.addRow(new Object[] {
                    String.valueOf(usuario.getId()),
                    usuario.getNombre(),
                    usuario.getEmail(),
                    usuario.getPassword()
            });
        }

        compararTablasOrdenadasPorId(tablaEsperada, tablaReal);
    }

    private void prepararDatasetInicial(String rutaDataset) throws Exception {
        try (Statement stmt = jdbcConnection.createStatement()) {
            stmt.execute("TRUNCATE TABLE Usuario");
        }
        IDataSet dataSetInicial = cargarDataSet(rutaDataset);
        DatabaseOperation.CLEAN_INSERT.execute(dbUnitConnection, dataSetInicial);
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
                throw new IllegalArgumentException("No se encontro el archivo XML: " + rutaRecurso);
            }
            return new FlatXmlDataSetBuilder().setColumnSensing(true).build(is);
        }
    }
}

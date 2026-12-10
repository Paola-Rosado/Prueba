package com.fca.desarrollo.conexion;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Administra la configuracion y apertura de conexiones JDBC hacia MySQL.
 * Lee propiedades del sistema (-Ddb.*), variables de entorno o archivo local .env.
 */
public class ConexionBD {

    private static final String URL_POR_DEFECTO =
            "jdbc:mysql://localhost:3307/calidad2024?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String NOMBRE_ESQUEMA_DEFECTO = "calidad2024";

    private final String url;
    private final String usuario;
    private final String password;
    private final String nombreEsquema;

    public ConexionBD() {
        Map<String, String> envLocal = cargarArchivoEnvLocal();
        this.url = resolverConfiguracion("db.url", "DB_URL", envLocal, URL_POR_DEFECTO);
        this.nombreEsquema = resolverConfiguracion("db.name", "DB_NAME", envLocal, NOMBRE_ESQUEMA_DEFECTO);
        this.usuario = resolverConfiguracion("db.user", "DB_USER", envLocal, null);
        this.password = resolverConfiguracion("db.password", "DB_PASSWORD", envLocal, null);
    }

    public ConexionBD(String url, String nombreEsquema, String usuario, String password) {
        this.url = url;
        this.nombreEsquema = nombreEsquema;
        this.usuario = usuario;
        this.password = password;
    }

    public Connection abrirConexion() throws SQLException {
        if (usuario == null || usuario.isBlank() || password == null) {
            throw new IllegalStateException(
                    "Faltan credenciales de BD. Configura DB_USER y DB_PASSWORD en el archivo .env o variables de entorno.");
        }
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("No se encontro el driver JDBC de MySQL", e);
        }
        return DriverManager.getConnection(url, usuario, password);
    }

    public String getUrl() {
        return url;
    }

    public String getNombreEsquema() {
        return nombreEsquema;
    }

    private String resolverConfiguracion(
            String propiedadSistema,
            String variableEntorno,
            Map<String, String> envLocal,
            String valorPorDefecto) {
        String valorPropiedad = System.getProperty(propiedadSistema);
        if (valorPropiedad != null && !valorPropiedad.isBlank()) {
            return valorPropiedad.trim();
        }
        String valorEnv = System.getenv(variableEntorno);
        if (valorEnv != null && !valorEnv.isBlank()) {
            return valorEnv.trim();
        }
        String valorArchivo = envLocal.get(variableEntorno);
        if (valorArchivo != null && !valorArchivo.isBlank()) {
            return valorArchivo.trim();
        }
        return valorPorDefecto;
    }

    private Map<String, String> cargarArchivoEnvLocal() {
        Map<String, String> valores = new HashMap<>();
        Path rutaEnv = Paths.get(".env");
        if (!Files.exists(rutaEnv)) {
            return valores;
        }
        try {
            List<String> lineas = Files.readAllLines(rutaEnv, StandardCharsets.UTF_8);
            for (String linea : lineas) {
                String limpia = linea.trim();
                if (limpia.isEmpty() || limpia.startsWith("#")) {
                    continue;
                }
                int indiceIgual = limpia.indexOf('=');
                if (indiceIgual > 0) {
                    String clave = limpia.substring(0, indiceIgual).trim();
                    String valor = limpia.substring(indiceIgual + 1).trim();
                    valores.put(clave, valor);
                }
            }
        } catch (IOException ignored) {
            // Si no se puede leer .env, continuara con variables de entorno o propiedades
        }
        return valores;
    }
}

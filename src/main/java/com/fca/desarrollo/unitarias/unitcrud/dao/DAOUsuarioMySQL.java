package com.fca.desarrollo.unitarias.unitcrud.dao;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fca.desarrollo.unitarias.unitcrud.dao.modelo.Usuario;

public class DAOUsuarioMySQL implements IDAOUsuario {

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3307/calidad2026?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private Connection connection;
    private final String jdbcUrl;

    public DAOUsuarioMySQL() {
        Map<String, String> env = cargarEnvLocal();
        String url = resolverConfig("db.app.url", "DB_APP_URL", env, DEFAULT_URL);
        String user = resolverConfig("db.user", "DB_USER", env, null);
        String password = resolverConfig("db.password", "DB_PASSWORD", env, null);
        if (user == null || user.isBlank() || password == null) {
            throw new IllegalStateException(
                    "Faltan credenciales de BD. Configura DB_USER y DB_PASSWORD en .env o variables de entorno.");
        }
        this.jdbcUrl = url;
        inicializarConexion(url, user, password);
    }

    /**
     * Constructor parametrizado para conectar a una base de datos específica
     * (por ejemplo, la base de datos exclusiva de pruebas de integración).
     */
    public DAOUsuarioMySQL(String url, String user, String password) {
        this.jdbcUrl = url;
        inicializarConexion(url, user, password);
    }

    private void inicializarConexion(String url, String user, String password) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(url, user, password);
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo establecer conexión con MySQL en " + url, e);
        }
    }

    private static String resolverConfig(String prop, String envKey, Map<String, String> env, String fallback) {
        String p = System.getProperty(prop);
        if (p != null && !p.isBlank()) {
            return p.trim();
        }
        String e = System.getenv(envKey);
        if (e != null && !e.isBlank()) {
            return e.trim();
        }
        String f = env.get(envKey);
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
            // Si .env no es legible, se usan variables de entorno o propiedades -D
        }
        return valores;
    }

    public Connection getConnection() {
        return requireConnection();
    }

    private Connection requireConnection() {
        if (connection == null) {
            throw new IllegalStateException(
                    "No se pudo establecer conexión con MySQL en " + jdbcUrl);
        }
        return connection;
    }

    private Usuario mapRow(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getString("nombre"),
                rs.getString("email"),
                rs.getString("password"),
                rs.getInt("id"));
    }

    @Override
    public Usuario findUserByEmail(String email) {
        String sql = "SELECT id, nombre, email, password FROM Usuario WHERE email = ?";
        try (PreparedStatement ps = requireConnection().prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar usuario por email: " + email, e);
        }
        return null;
    }

    @Override
    public Usuario findUserEmail(String email) {
        return findUserByEmail(email);
    }

    @Override
    public Usuario findByUserName(String name) {
        return findUserByEmail(name);
    }

    @Override
    public int save(Usuario u) {
        String sql = "INSERT INTO Usuario (nombre, email, password) VALUES (?, ?, ?)";
        try (PreparedStatement ps = requireConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPassword());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar usuario: " + u.getEmail(), e);
        }
        throw new RuntimeException("No se generó id al guardar el usuario: " + u.getEmail());
    }

    @Override
    public List<Usuario> findAll() {
        String sql = "SELECT id, nombre, email, password FROM Usuario";
        List<Usuario> lista = new ArrayList<>();
        try (PreparedStatement ps = requireConnection().prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener todos los usuarios", e);
        }
        return lista;
    }

    @Override
    public Usuario findById(int id) {
        String sql = "SELECT id, nombre, email, password FROM Usuario WHERE id = ?";
        try (PreparedStatement ps = requireConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar usuario por id: " + id, e);
        }
        return null;
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM Usuario WHERE id = ?";
        try (PreparedStatement ps = requireConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar usuario con id: " + id, e);
        }
    }

    @Override
    public boolean delateById(int id) {
        return deleteById(id);
    }

    @Override
    public Usuario update(Usuario u) {
        String sql = "UPDATE Usuario SET nombre = ?, password = ? WHERE id = ?";
        try (PreparedStatement ps = requireConnection().prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getPassword());
            ps.setInt(3, u.getId());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new RuntimeException("No se encontró usuario con id: " + u.getId());
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar usuario con id: " + u.getId(), e);
        }
        return findById(u.getId());
    }
}

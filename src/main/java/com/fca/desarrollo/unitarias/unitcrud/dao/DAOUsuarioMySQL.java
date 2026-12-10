package com.fca.desarrollo.unitarias.unitcrud.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.fca.desarrollo.unitarias.unitcrud.dao.modelo.Usuario;

public class DAOUsuarioMySQL implements IDAOUsuario {

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3307/calidad2026";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "123456";

    private Connection connection;
    private final String jdbcUrl;

    public DAOUsuarioMySQL() {
        this(DEFAULT_URL, DEFAULT_USER, DEFAULT_PASSWORD);
    }

    /**
     * Constructor parametrizado para conectar a una base de datos específica
     * (por ejemplo, la base de datos exclusiva de pruebas de integración).
     */
    public DAOUsuarioMySQL(String url, String user, String password) {
        this.jdbcUrl = url;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(url, user, password);
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo establecer conexión con MySQL en " + url, e);
        }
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

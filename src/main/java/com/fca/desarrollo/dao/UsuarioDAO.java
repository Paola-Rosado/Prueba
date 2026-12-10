package com.fca.desarrollo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.fca.desarrollo.conexion.ConexionBD;
import com.fca.desarrollo.modelo.Usuario;

/**
 * Objeto de acceso a datos para realizar operaciones CRUD de Usuario en MySQL.
 */
public class UsuarioDAO {

    private final ConexionBD conexionBD;

    public UsuarioDAO() {
        this(new ConexionBD());
    }

    public UsuarioDAO(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    public int save(Usuario usuario) {
        String sql = "INSERT INTO Usuario (nombre, email, password) VALUES (?, ?, ?)";
        try (Connection conn = conexionBD.abrirConexion();
                PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getEmail());
            ps.setString(3, usuario.getPassword());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            throw new IllegalStateException("No se genero identificador al guardar el usuario");
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar usuario en MySQL: " + usuario.getEmail(), e);
        }
    }

    public boolean deleteById(int id) {
        String sql = "DELETE FROM Usuario WHERE id = ?";
        try (Connection conn = conexionBD.abrirConexion();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar usuario con id: " + id, e);
        }
    }

    public Usuario update(Usuario usuario) {
        String sql = "UPDATE Usuario SET nombre = ?, password = ? WHERE id = ?";
        try (Connection conn = conexionBD.abrirConexion();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getPassword());
            ps.setInt(3, usuario.getId());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new IllegalArgumentException("No existe un usuario con id: " + usuario.getId());
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar usuario con id: " + usuario.getId(), e);
        }
        return findById(usuario.getId());
    }

    public Usuario findByEmail(String email) {
        String sql = "SELECT id, nombre, email, password FROM Usuario WHERE email = ?";
        try (Connection conn = conexionBD.abrirConexion();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearFila(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar usuario por email: " + email, e);
        }
    }

    public Usuario findById(int id) {
        String sql = "SELECT id, nombre, email, password FROM Usuario WHERE id = ?";
        try (Connection conn = conexionBD.abrirConexion();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearFila(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar usuario por id: " + id, e);
        }
    }

    public List<Usuario> findAll() {
        String sql = "SELECT id, nombre, email, password FROM Usuario ORDER BY id ASC";
        List<Usuario> usuarios = new ArrayList<>();
        try (Connection conn = conexionBD.abrirConexion();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                usuarios.add(mapearFila(rs));
            }
            return usuarios;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar todos los usuarios", e);
        }
    }

    private Usuario mapearFila(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("email"),
                rs.getString("password"));
    }
}

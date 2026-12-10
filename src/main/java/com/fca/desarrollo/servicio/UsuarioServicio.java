package com.fca.desarrollo.servicio;

import java.util.ArrayList;
import java.util.List;

import com.fca.desarrollo.dao.UsuarioDAO;
import com.fca.desarrollo.modelo.Usuario;

/**
 * Capa de servicio con la logica de negocio para la gestion de usuarios.
 */
public class UsuarioServicio {

    private final UsuarioDAO usuarioDAO;

    public UsuarioServicio(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    /**
     * Crea un usuario nuevo si nombre, email y password (8 a 16 caracteres) son validos
     * y el correo no se encuentra registrado previamente.
     */
    public Usuario crearUsuario(String nombre, String email, String password) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return null;
        }
        if (email == null || !email.contains("@")) {
            return null;
        }
        if (password == null || password.length() < 8 || password.length() > 16) {
            return null;
        }

        Usuario existente = usuarioDAO.findByEmail(email);
        if (existente != null) {
            return null;
        }

        Usuario nuevoUsuario = new Usuario(nombre, email, password);
        int idGenerado = usuarioDAO.save(nuevoUsuario);
        nuevoUsuario.setId(idGenerado);
        return nuevoUsuario;
    }

    /**
     * Elimina un usuario por su identificador si existe en el repositorio.
     */
    public boolean borrarUsuario(int id) {
        Usuario existente = usuarioDAO.findById(id);
        if (existente == null) {
            return false;
        }
        return usuarioDAO.deleteById(id);
    }

    /**
     * Actualiza la contrasena de un usuario existente tras validar longitud (8 a 16 caracteres).
     */
    public Usuario actualizarPassword(int id, String nuevoPassword) {
        Usuario existente = usuarioDAO.findById(id);
        if (existente == null) {
            throw new IllegalArgumentException("No existe un usuario con id: " + id);
        }
        if (nuevoPassword == null || nuevoPassword.length() < 8 || nuevoPassword.length() > 16) {
            throw new IllegalArgumentException("El password debe tener entre 8 y 16 caracteres");
        }
        existente.setPassword(nuevoPassword);
        return usuarioDAO.update(existente);
    }

    public Usuario buscarPorEmail(String email) {
        return usuarioDAO.findByEmail(email);
    }

    public Usuario buscarPorId(int id) {
        return usuarioDAO.findById(id);
    }

    public List<Usuario> buscarTodos() {
        List<Usuario> usuarios = usuarioDAO.findAll();
        return usuarios != null ? usuarios : new ArrayList<>();
    }
}

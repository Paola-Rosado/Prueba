package com.fca.desarrollo.unitarias;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fca.desarrollo.dao.UsuarioDAO;
import com.fca.desarrollo.modelo.Usuario;
import com.fca.desarrollo.servicio.UsuarioServicio;

@ExtendWith(MockitoExtension.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Pruebas unitarias con Mockito para UsuarioServicio")
public class UsuarioServicioTest {

    @Mock
    private UsuarioDAO usuarioDAO;

    @InjectMocks
    private UsuarioServicio usuarioServicio;

    @Test
    @Order(1)
    @DisplayName("1. Crear un usuario - camino feliz")
    void crearUsuarioCaminoFeliz() {
        // Arrange
        when(usuarioDAO.findByEmail("ana@correo.com")).thenReturn(null);
        when(usuarioDAO.save(any(Usuario.class))).thenReturn(1);

        // Act
        Usuario resultado = usuarioServicio.crearUsuario("Ana Lopez", "ana@correo.com", "clave1234");

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.getId());
        assertEquals("Ana Lopez", resultado.getNombre());
        assertEquals("ana@correo.com", resultado.getEmail());
        assertEquals("clave1234", resultado.getPassword());
        verify(usuarioDAO).findByEmail("ana@correo.com");
        verify(usuarioDAO).save(any(Usuario.class));
    }

    @Test
    @Order(2)
    @DisplayName("2. Crear usuario con correo existente - camino no feliz")
    void crearUsuarioCorreoExistente() {
        // Arrange
        Usuario existente = new Usuario(5, "Ana Original", "ana@correo.com", "clave1234");
        when(usuarioDAO.findByEmail("ana@correo.com")).thenReturn(existente);

        // Act
        Usuario resultado = usuarioServicio.crearUsuario("Ana Nueva", "ana@correo.com", "otraClave99");

        // Assert
        assertNull(resultado);
        verify(usuarioDAO).findByEmail("ana@correo.com");
        verify(usuarioDAO, never()).save(any(Usuario.class));
    }

    @Test
    @Order(3)
    @DisplayName("3. Borrar usuario - camino feliz")
    void borrarUsuarioCaminoFeliz() {
        // Arrange
        Usuario existente = new Usuario(1, "Ana Lopez", "ana@correo.com", "clave1234");
        when(usuarioDAO.findById(1)).thenReturn(existente);
        when(usuarioDAO.deleteById(1)).thenReturn(true);

        // Act
        boolean resultado = usuarioServicio.borrarUsuario(1);

        // Assert
        assertTrue(resultado);
        verify(usuarioDAO).findById(1);
        verify(usuarioDAO).deleteById(1);
    }

    @Test
    @Order(4)
    @DisplayName("4. Borrar usuario inexistente - camino no feliz")
    void borrarUsuarioNoExiste() {
        // Arrange
        when(usuarioDAO.findById(99)).thenReturn(null);

        // Act
        boolean resultado = usuarioServicio.borrarUsuario(99);

        // Assert
        assertFalse(resultado);
        verify(usuarioDAO).findById(99);
        verify(usuarioDAO, never()).deleteById(anyInt());
    }

    @Test
    @Order(5)
    @DisplayName("5. Actualizar password - camino feliz")
    void actualizarPasswordCaminoFeliz() {
        // Arrange
        Usuario existente = new Usuario(1, "Ana Lopez", "ana@correo.com", "claveAntigua");
        Usuario actualizado = new Usuario(1, "Ana Lopez", "ana@correo.com", "claveNueva12");
        when(usuarioDAO.findById(1)).thenReturn(existente);
        when(usuarioDAO.update(existente)).thenReturn(actualizado);

        // Act
        Usuario resultado = usuarioServicio.actualizarPassword(1, "claveNueva12");

        // Assert
        assertNotNull(resultado);
        assertEquals("claveNueva12", resultado.getPassword());
        verify(usuarioDAO).findById(1);
        verify(usuarioDAO).update(existente);
    }

    @Test
    @Order(6)
    @DisplayName("6. Actualizar password de usuario inexistente - camino no feliz")
    void actualizarPasswordUsuarioNoExiste() {
        // Arrange
        when(usuarioDAO.findById(404)).thenReturn(null);

        // Act & Assert
        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioServicio.actualizarPassword(404, "claveNueva12"));

        assertEquals("No existe un usuario con id: 404", excepcion.getMessage());
        verify(usuarioDAO).findById(404);
        verify(usuarioDAO, never()).update(any(Usuario.class));
    }

    @Test
    @Order(7)
    @DisplayName("7. Buscar por email")
    void buscarPorEmail() {
        // Arrange
        Usuario esperado = new Usuario(1, "Ana Lopez", "ana@correo.com", "clave1234");
        when(usuarioDAO.findByEmail("ana@correo.com")).thenReturn(esperado);

        // Act
        Usuario resultado = usuarioServicio.buscarPorEmail("ana@correo.com");

        // Assert
        assertNotNull(resultado);
        assertSame(esperado, resultado);
        verify(usuarioDAO).findByEmail("ana@correo.com");
    }

    @Test
    @Order(8)
    @DisplayName("8. Buscar por id")
    void buscarPorId() {
        // Arrange
        Usuario esperado = new Usuario(2, "Luis Perez", "luis@correo.com", "secreto12");
        when(usuarioDAO.findById(2)).thenReturn(esperado);

        // Act
        Usuario resultado = usuarioServicio.buscarPorId(2);

        // Assert
        assertNotNull(resultado);
        assertSame(esperado, resultado);
        verify(usuarioDAO).findById(2);
    }

    @Test
    @Order(9)
    @DisplayName("9. Buscar todos")
    void buscarTodos() {
        // Arrange
        Usuario usuarioUno = new Usuario(1, "Ana Lopez", "ana@correo.com", "clave1234");
        Usuario usuarioDos = new Usuario(2, "Luis Perez", "luis@correo.com", "secreto12");
        when(usuarioDAO.findAll()).thenReturn(Arrays.asList(usuarioUno, usuarioDos));

        // Act
        List<Usuario> resultado = usuarioServicio.buscarTodos();

        // Assert
        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        assertEquals("ana@correo.com", resultado.get(0).getEmail());
        assertEquals("luis@correo.com", resultado.get(1).getEmail());
        verify(usuarioDAO).findAll();
    }
}

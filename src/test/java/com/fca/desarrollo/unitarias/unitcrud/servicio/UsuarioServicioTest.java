package com.fca.desarrollo.unitarias.unitcrud.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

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

import org.junit.jupiter.api.ClassOrderer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;

import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestClassOrder;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fca.desarrollo.unitarias.unitcrud.dao.IDAOUsuario;
import com.fca.desarrollo.unitarias.unitcrud.dao.modelo.Usuario;

@ExtendWith(MockitoExtension.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestClassOrder(ClassOrderer.OrderAnnotation.class)
@DisplayName("Pruebas unitarias con Mockito para UsuarioServicio")
public class UsuarioServicioTest {

    @Mock
    private IDAOUsuario dao;

    @InjectMocks
    private UsuarioServicio usuarioServicio;

    // =========================================================================
    // Pruebas principales en orden (1 a 9)
    // =========================================================================

    @Test
    @Order(1)
    @Tag("unitaria-rubrica")
    @DisplayName("1. Crear un usuario - camino feliz")
    void createUser_datosValidos_creaYRetornaUsuarioConId() {
        when(dao.findUserByEmail("ana@correo.com")).thenReturn(null);
        when(dao.save(any(Usuario.class))).thenReturn(10);

        Usuario resultado = usuarioServicio.createUser("Ana López", "ana@correo.com", "clave12345");

        assertNotNull(resultado);
        assertEquals(99, resultado.getId());
        assertEquals("Ana López", resultado.getNombre());
        assertEquals("ana@correo.com", resultado.getEmail());
        assertEquals("clave12345", resultado.getPassword());

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(dao).findUserByEmail("ana@correo.com");
        verify(dao).save(captor.capture());
        assertEquals("Ana López", captor.getValue().getNombre());
        assertEquals("ana@correo.com", captor.getValue().getEmail());
        assertEquals("clave12345", captor.getValue().getPassword());
    }

    @Test
    @Order(2)
    @Tag("unitaria-rubrica")
    @DisplayName("2. Crear un usuario con un correo que ya existe - camino no feliz")
    void createUser_emailYaExistente_retornaExistenteSinGuardar() {
        Usuario existente = new Usuario("Ana Original", "ana@correo.com", "password12", 5);
        when(dao.findUserByEmail("ana@correo.com")).thenReturn(existente);

        Usuario resultado = usuarioServicio.createUser("Ana Nueva", "ana@correo.com", "otraClave99");

        assertSame(existente, resultado);
        verify(dao).findUserByEmail("ana@correo.com");
        verify(dao, never()).save(any(Usuario.class));
    }

    @Test
    @Order(3)
    @Tag("unitaria-rubrica")
    @DisplayName("3. Borrar un usuario - camino feliz")
    void deleteUser_usuarioExistente_eliminaYRetornaTrue() {
        Usuario existente = new Usuario("Ana", "ana@correo.com", "clave1234", 1);
        when(dao.findById(1)).thenReturn(existente);
        when(dao.deleteById(1)).thenReturn(true);

        boolean resultado = usuarioServicio.deleteUser(1);

        assertTrue(resultado);
        verify(dao).findById(1);
        verify(dao).deleteById(1);
    }

    @Test
    @Order(4)
    @Tag("unitaria-rubrica")
    @DisplayName("4. Borrar un usuario que no existe - camino no feliz")
    void deleteUser_usuarioInexistente_retornaFalseSinLlamarDeleteById() {
        when(dao.findById(99)).thenReturn(null);

        boolean resultado = usuarioServicio.deleteUser(99);

        assertFalse(resultado);
        verify(dao).findById(99);
        verify(dao, never()).deleteById(anyInt());
    }

    @Test
    @Order(5)
    @Tag("unitaria-rubrica")
    @DisplayName("5. Actualizar password - camino feliz")
    void updateUser_soloPasswordConNombreNull_conservaNombreAnterior() {
        Usuario existente = new Usuario("Ana Vieja", "ana@correo.com", "claveAntigua", 1);
        Usuario cambios = new Usuario(null, "ana@correo.com", "12345678", 1);
        Usuario actualizado = new Usuario("Ana Vieja", "ana@correo.com", "12345678", 1);

        when(dao.findById(1)).thenReturn(existente);
        when(dao.update(existente)).thenReturn(actualizado);

        Usuario resultado = usuarioServicio.updateUser(cambios);

        assertNotNull(resultado);
        assertEquals("Ana Vieja", resultado.getNombre());
        assertEquals("12345678", resultado.getPassword());
        verify(dao).findById(1);
        verify(dao).update(existente);
    }

    @Test
    @Order(6)
    @Tag("unitaria-rubrica")
    @DisplayName("6. Actualizar password de un usuario que no existe - camino no feliz")
    void updateUser_usuarioInexistente_lanzaIllegalArgumentException() {
        Usuario cambios = new Usuario("Ana Nueva", "ana@correo.com", "nuevaClave12", 404);
        when(dao.findById(404)).thenReturn(null);

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioServicio.updateUser(cambios));

        assertEquals("No existe un usuario con id: 404", excepcion.getMessage());
        verify(dao).findById(404);
        verify(dao, never()).update(any(Usuario.class));
    }

    @Test
    @Order(7)
    @Tag("unitaria-rubrica")
    @DisplayName("7. Buscar por email")
    void findUserByEmail_existente_retornaUsuario() {
        Usuario esperado = new Usuario("Ana", "ana@correo.com", "clave1234", 1);
        when(dao.findUserByEmail("ana@correo.com")).thenReturn(esperado);

        Usuario resultado = usuarioServicio.findUserByEmail("ana@correo.com");

        assertSame(esperado, resultado);
        verify(dao).findUserByEmail("ana@correo.com");
    }

    @Test
    @Order(8)
    @Tag("unitaria-rubrica")
    @DisplayName("8. Buscar por ID")
    void findUserById_existente_retornaUsuario() {
        Usuario esperado = new Usuario("Luis", "luis@correo.com", "clave5678", 2);
        when(dao.findById(2)).thenReturn(esperado);

        Usuario resultado = usuarioServicio.findUserById(2);

        assertSame(esperado, resultado);
        verify(dao).findById(2);
    }

    @Test
    @Order(9)
    @Tag("unitaria-rubrica")
    @DisplayName("9. Buscar todos los usuarios")
    void findAllUsers_conUsuarios_retornaListaCompleta() {
        Usuario u1 = new Usuario("Ana", "ana@correo.com", "clave1234", 1);
        Usuario u2 = new Usuario("Luis", "luis@correo.com", "clave5678", 2);
        when(dao.findAll()).thenReturn(Arrays.asList(u1, u2));

        List<Usuario> resultado = usuarioServicio.findAllUsers();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        assertSame(u1, resultado.get(0));
        assertSame(u2, resultado.get(1));
        verify(dao).findAll();
    }
}

package com.fca.desarrollo.unitarias.unitcrud.servicio;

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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.ClassOrderer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Nested;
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
        assertEquals(10, resultado.getId());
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

    // =========================================================================
    // Pruebas adicionales existentes (validaciones y casos borde)
    // =========================================================================

    @Nested
    @Order(10)
    @DisplayName("CREATE - Validaciones adicionales de createUser")
    class CreateUserTests {

        @Test
        @DisplayName("Debe permitir crear usuario con password de longitud mínima exacta (8 caracteres)")
        void createUser_passwordLongitudMinima_creaUsuario() {
            when(dao.findUserByEmail("min@correo.com")).thenReturn(null);
            when(dao.save(any(Usuario.class))).thenReturn(1);

            Usuario resultado = usuarioServicio.createUser("Luis", "min@correo.com", "12345678");

            assertNotNull(resultado);
            assertEquals(1, resultado.getId());
            assertEquals("12345678", resultado.getPassword());
            verify(dao).save(any(Usuario.class));
        }

        @Test
        @DisplayName("Debe permitir crear usuario con password de longitud máxima exacta (16 caracteres)")
        void createUser_passwordLongitudMaxima_creaUsuario() {
            when(dao.findUserByEmail("max@correo.com")).thenReturn(null);
            when(dao.save(any(Usuario.class))).thenReturn(2);

            Usuario resultado = usuarioServicio.createUser("Luis", "max@correo.com", "1234567890123456");

            assertNotNull(resultado);
            assertEquals(2, resultado.getId());
            assertEquals("1234567890123456", resultado.getPassword());
            verify(dao).save(any(Usuario.class));
        }

        @Test
        @DisplayName("Debe retornar null cuando el nombre es null")
        void createUser_nombreNull_retornaNull() {
            Usuario resultado = usuarioServicio.createUser(null, "ana@correo.com", "clave12345");

            assertNull(resultado);
            verifyNoInteractions(dao);
        }

        @Test
        @DisplayName("Debe retornar null cuando el nombre está vacío")
        void createUser_nombreVacio_retornaNull() {
            Usuario resultado = usuarioServicio.createUser("", "ana@correo.com", "clave12345");

            assertNull(resultado);
            verifyNoInteractions(dao);
        }

        @Test
        @DisplayName("Debe retornar null cuando el nombre solo contiene espacios")
        void createUser_nombreSoloEspacios_retornaNull() {
            Usuario resultado = usuarioServicio.createUser("   ", "ana@correo.com", "clave12345");

            assertNull(resultado);
            verifyNoInteractions(dao);
        }

        @Test
        @DisplayName("Debe retornar null cuando el email es null")
        void createUser_emailNull_retornaNull() {
            Usuario resultado = usuarioServicio.createUser("Ana", null, "clave12345");

            assertNull(resultado);
            verifyNoInteractions(dao);
        }

        @Test
        @DisplayName("Debe retornar null cuando el email no contiene '@'")
        void createUser_emailSinArroba_retornaNull() {
            Usuario resultado = usuarioServicio.createUser("Ana", "anacorreo.com", "clave12345");

            assertNull(resultado);
            verifyNoInteractions(dao);
        }

        @Test
        @DisplayName("Debe retornar null cuando la password es null")
        void createUser_passwordNull_retornaNull() {
            Usuario resultado = usuarioServicio.createUser("Ana", "ana@correo.com", null);

            assertNull(resultado);
            verifyNoInteractions(dao);
        }

        @Test
        @DisplayName("Debe retornar null cuando la password tiene menos de 8 caracteres")
        void createUser_passwordMenorA8Caracteres_retornaNull() {
            Usuario resultado = usuarioServicio.createUser("Ana", "ana@correo.com", "1234567");

            assertNull(resultado);
            verifyNoInteractions(dao);
        }

        @Test
        @DisplayName("Debe retornar null cuando la password tiene más de 16 caracteres")
        void createUser_passwordMayorA16Caracteres_retornaNull() {
            Usuario resultado = usuarioServicio.createUser("Ana", "ana@correo.com", "12345678901234567");

            assertNull(resultado);
            verifyNoInteractions(dao);
        }
    }

    @Nested
    @Order(11)
    @DisplayName("READ - Casos adicionales de consulta")
    class ReadUserTests {

        @Test
        @DisplayName("findAllUsers debe retornar una lista vacía cuando el DAO retorna lista vacía")
        void findAllUsers_sinUsuarios_retornaListaVacia() {
            when(dao.findAll()).thenReturn(Collections.emptyList());

            List<Usuario> resultado = usuarioServicio.findAllUsers();

            assertNotNull(resultado);
            assertTrue(resultado.isEmpty());
            verify(dao).findAll();
        }

        @Test
        @DisplayName("findAllUsers nunca debe retornar null aunque el DAO retorne null")
        void findAllUsers_daoRetornaNull_retornaListaVaciaNoNula() {
            when(dao.findAll()).thenReturn(null);

            List<Usuario> resultado = usuarioServicio.findAllUsers();

            assertNotNull(resultado);
            assertTrue(resultado.isEmpty());
            verify(dao).findAll();
        }

        @Test
        @DisplayName("findUserByEmail debe retornar null cuando no existe")
        void findUserByEmail_inexistente_retornaNull() {
            when(dao.findUserByEmail("noexiste@correo.com")).thenReturn(null);

            Usuario resultado = usuarioServicio.findUserByEmail("noexiste@correo.com");

            assertNull(resultado);
            verify(dao).findUserByEmail("noexiste@correo.com");
        }

        @Test
        @DisplayName("findUserById debe retornar null cuando no existe")
        void findUserById_inexistente_retornaNull() {
            when(dao.findById(99)).thenReturn(null);

            Usuario resultado = usuarioServicio.findUserById(99);

            assertNull(resultado);
            verify(dao).findById(99);
        }
    }

    @Nested
    @Order(12)
    @DisplayName("UPDATE - Casos adicionales de actualización")
    class UpdateUserTests {

        @Test
        @DisplayName("Debe actualizar nombre y password cuando ambos son válidos")
        void updateUser_nombreYPasswordValidos_actualizaAmbos() {
            Usuario existente = new Usuario("Ana Vieja", "ana@correo.com", "claveAntigua", 1);
            Usuario cambios = new Usuario("Ana Nueva", "otro@correo.com", "nuevaClave12", 1);

            when(dao.findById(1)).thenReturn(existente);
            when(dao.update(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

            Usuario resultado = usuarioServicio.updateUser(cambios);

            assertNotNull(resultado);
            assertEquals(1, resultado.getId());
            assertEquals("Ana Nueva", resultado.getNombre());
            assertEquals("nuevaClave12", resultado.getPassword());
            assertEquals("ana@correo.com", resultado.getEmail());
            verify(dao).findById(1);
            verify(dao).update(existente);
        }

        @Test
        @DisplayName("Debe actualizar solo el nombre cuando la password es null")
        void updateUser_soloNombreConPasswordNull_conservaPasswordAnterior() {
            Usuario existente = new Usuario("Ana Vieja", "ana@correo.com", "claveAntigua", 1);
            Usuario cambios = new Usuario("Ana Nueva", "ana@correo.com", null, 1);

            when(dao.findById(1)).thenReturn(existente);
            when(dao.update(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

            Usuario resultado = usuarioServicio.updateUser(cambios);

            assertEquals("Ana Nueva", resultado.getNombre());
            assertEquals("claveAntigua", resultado.getPassword());
            verify(dao).update(existente);
        }

        @Test
        @DisplayName("Debe conservar la password anterior cuando la nueva es demasiado corta (< 8)")
        void updateUser_passwordMuyCorta_conservaPasswordAnterior() {
            Usuario existente = new Usuario("Ana Vieja", "ana@correo.com", "claveAntigua", 1);
            Usuario cambios = new Usuario("Ana Nueva", "ana@correo.com", "1234567", 1);

            when(dao.findById(1)).thenReturn(existente);
            when(dao.update(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

            Usuario resultado = usuarioServicio.updateUser(cambios);

            assertEquals("Ana Nueva", resultado.getNombre());
            assertEquals("claveAntigua", resultado.getPassword());
            verify(dao).update(existente);
        }

        @Test
        @DisplayName("Debe conservar la password anterior cuando la nueva es demasiado larga (> 16)")
        void updateUser_passwordMuyLarga_conservaPasswordAnterior() {
            Usuario existente = new Usuario("Ana Vieja", "ana@correo.com", "claveAntigua", 1);
            Usuario cambios = new Usuario("Ana Nueva", "ana@correo.com", "12345678901234567", 1);

            when(dao.findById(1)).thenReturn(existente);
            when(dao.update(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

            Usuario resultado = usuarioServicio.updateUser(cambios);

            assertEquals("Ana Nueva", resultado.getNombre());
            assertEquals("claveAntigua", resultado.getPassword());
            verify(dao).update(existente);
        }

        @Test
        @DisplayName("Debe actualizar solo la password cuando el nuevo nombre está vacío o solo tiene espacios")
        void updateUser_soloPasswordConNombreEnBlanco_conservaNombreAnterior() {
            Usuario existente = new Usuario("Ana Vieja", "ana@correo.com", "claveAntigua", 1);
            Usuario cambios = new Usuario("   ", "ana@correo.com", "1234567890123456", 1);

            when(dao.findById(1)).thenReturn(existente);
            when(dao.update(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

            Usuario resultado = usuarioServicio.updateUser(cambios);

            assertEquals("Ana Vieja", resultado.getNombre());
            assertEquals("1234567890123456", resultado.getPassword());
            verify(dao).update(existente);
        }
    }

    @Nested
    @Order(13)
    @DisplayName("DELETE - Casos adicionales de eliminación")
    class DeleteUserTests {

        @Test
        @DisplayName("Debe retornar false si el DAO no logra eliminar un usuario existente")
        void deleteUser_usuarioExistenteDaoFalla_retornaFalse() {
            Usuario existente = new Usuario("Ana", "ana@correo.com", "clave1234", 1);
            when(dao.findById(1)).thenReturn(existente);
            when(dao.deleteById(1)).thenReturn(false);

            boolean resultado = usuarioServicio.deleteUser(1);

            assertFalse(resultado);
            verify(dao).findById(1);
            verify(dao).deleteById(1);
        }
    }
}

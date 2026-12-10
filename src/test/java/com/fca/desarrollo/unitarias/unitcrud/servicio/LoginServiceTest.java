package com.fca.desarrollo.unitarias.unitcrud.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import com.fca.desarrollo.unitarias.unitcrud.dao.IDAOUsuario;
import com.fca.desarrollo.unitarias.unitcrud.dao.modelo.Usuario;

@DisplayName("Pruebas unitarias de LoginService y variaciones CRUD con HashMap y when-thenAnswer")
public class LoginServiceTest {

    private HashMap<Integer, Usuario> baseDeDatos;
    private int siguienteId;
    private IDAOUsuario dao;
    private LoginService loginService;
    private UsuarioServicio usuarioServicio;

    @BeforeEach
    void setUp() {
        baseDeDatos = new HashMap<>();
        siguienteId = 1;
        dao = mock(IDAOUsuario.class);

        // CREATE simulado en HashMap
        when(dao.save(any(Usuario.class))).thenAnswer(new Answer<Integer>() {
            @Override
            public Integer answer(InvocationOnMock invocation) {
                Usuario usuario = invocation.getArgument(0);
                int id = siguienteId++;
                usuario.setId(id);
                baseDeDatos.put(id, usuario);
                return id;
            }
        });

        // READ por username/email (usado por LoginService)
        when(dao.findByUserName(nullable(String.class))).thenAnswer(new Answer<Usuario>() {
            @Override
            public Usuario answer(InvocationOnMock invocation) {
                String email = invocation.getArgument(0);
                if (email == null) {
                    return null;
                }
                for (Usuario u : baseDeDatos.values()) {
                    if (email.equals(u.getEmail())) {
                        return u;
                    }
                }
                return null;
            }
        });

        // READ por email (usado por UsuarioServicio)
        when(dao.findUserByEmail(nullable(String.class))).thenAnswer(new Answer<Usuario>() {
            @Override
            public Usuario answer(InvocationOnMock invocation) {
                String email = invocation.getArgument(0);
                if (email == null) {
                    return null;
                }
                for (Usuario u : baseDeDatos.values()) {
                    if (email.equals(u.getEmail())) {
                        return u;
                    }
                }
                return null;
            }
        });

        // READ por ID
        when(dao.findById(anyInt())).thenAnswer(new Answer<Usuario>() {
            @Override
            public Usuario answer(InvocationOnMock invocation) {
                int id = invocation.getArgument(0);
                return baseDeDatos.get(id);
            }
        });

        // READ todos
        when(dao.findAll()).thenAnswer(new Answer<List<Usuario>>() {
            @Override
            public List<Usuario> answer(InvocationOnMock invocation) {
                return new ArrayList<>(baseDeDatos.values());
            }
        });

        // UPDATE simulado en HashMap
        when(dao.update(any(Usuario.class))).thenAnswer(new Answer<Usuario>() {
            @Override
            public Usuario answer(InvocationOnMock invocation) {
                Usuario usuario = invocation.getArgument(0);
                if (!baseDeDatos.containsKey(usuario.getId())) {
                    return null;
                }
                baseDeDatos.put(usuario.getId(), usuario);
                return baseDeDatos.get(usuario.getId());
            }
        });

        // DELETE simulado en HashMap
        when(dao.deleteById(anyInt())).thenAnswer(new Answer<Boolean>() {
            @Override
            public Boolean answer(InvocationOnMock invocation) {
                int id = invocation.getArgument(0);
                return baseDeDatos.remove(id) != null;
            }
        });

        loginService = new LoginService(dao);
        usuarioServicio = new UsuarioServicio(dao);
    }

    // =========================================================================
    // VARIACIONES DE LOGIN
    // =========================================================================
    @Nested
    @DisplayName("Variaciones directas de LoginService.login")
    class LoginVariacionesTests {

        @Test
        @DisplayName("Debe retornar true con credenciales válidas existentes en el HashMap")
        void login_credencialesValidas_retornaTrue() {
            baseDeDatos.put(1, new Usuario("Ana", "ana@correo.com", "clave1234", 1));

            boolean resultado = loginService.login("ana@correo.com", new String("clave1234"));

            assertTrue(resultado);
            verify(dao).findByUserName("ana@correo.com");
        }

        @Test
        @DisplayName("Debe retornar false cuando la contraseña no coincide")
        void login_passwordIncorrecta_retornaFalse() {
            baseDeDatos.put(1, new Usuario("Ana", "ana@correo.com", "clave1234", 1));

            boolean resultado = loginService.login("ana@correo.com", "otraClave");

            assertFalse(resultado);
            verify(dao).findByUserName("ana@correo.com");
        }

        @Test
        @DisplayName("Debe distinguir mayúsculas y minúsculas en la contraseña")
        void login_passwordDiferenteMayusculas_retornaFalse() {
            baseDeDatos.put(1, new Usuario("Ana", "ana@correo.com", "Clave1234", 1));

            boolean resultado = loginService.login("ana@correo.com", "clave1234");

            assertFalse(resultado);
        }

        @Test
        @DisplayName("Debe retornar false cuando el usuario no existe en el HashMap")
        void login_usuarioInexistente_retornaFalse() {
            baseDeDatos.put(1, new Usuario("Ana", "ana@correo.com", "clave1234", 1));

            boolean resultado = loginService.login("noexiste@correo.com", "clave1234");

            assertFalse(resultado);
            verify(dao).findByUserName("noexiste@correo.com");
        }

        @Test
        @DisplayName("Debe retornar false cuando el HashMap está vacío")
        void login_baseDeDatosVacia_retornaFalse() {
            boolean resultado = loginService.login("ana@correo.com", "clave1234");

            assertFalse(resultado);
        }

        @Test
        @DisplayName("Debe retornar false cuando el email es null")
        void login_emailNull_retornaFalse() {
            baseDeDatos.put(1, new Usuario("Ana", "ana@correo.com", "clave1234", 1));

            boolean resultado = loginService.login(null, "clave1234");

            assertFalse(resultado);
        }

        @Test
        @DisplayName("Debe retornar false cuando el email está vacío")
        void login_emailVacio_retornaFalse() {
            baseDeDatos.put(1, new Usuario("Ana", "ana@correo.com", "clave1234", 1));

            boolean resultado = loginService.login("", "clave1234");

            assertFalse(resultado);
        }

        @Test
        @DisplayName("Debe retornar false cuando la contraseña enviada es null")
        void login_passwordNull_retornaFalse() {
            baseDeDatos.put(1, new Usuario("Ana", "ana@correo.com", "clave1234", 1));

            boolean resultado = loginService.login("ana@correo.com", null);

            assertFalse(resultado);
        }

        @Test
        @DisplayName("Debe retornar false cuando la contraseña enviada está vacía")
        void login_passwordVacia_retornaFalse() {
            baseDeDatos.put(1, new Usuario("Ana", "ana@correo.com", "clave1234", 1));

            boolean resultado = loginService.login("ana@correo.com", "");

            assertFalse(resultado);
        }

        @Test
        @DisplayName("Debe retornar false cuando el usuario en el HashMap tiene contraseña null")
        void login_usuarioConPasswordNullEnBD_retornaFalse() {
            baseDeDatos.put(1, new Usuario("Ana", "ana@correo.com", null, 1));

            assertFalse(loginService.login("ana@correo.com", "clave1234"));
            assertFalse(loginService.login("ana@correo.com", null));
        }

        @Test
        @DisplayName("No debe permitir login con credenciales cruzadas entre usuarios distintos")
        void login_credencialesCruzadasEntreUsuarios_retornaFalse() {
            baseDeDatos.put(1, new Usuario("Ana", "ana@correo.com", "claveAna1", 1));
            baseDeDatos.put(2, new Usuario("Luis", "luis@correo.com", "claveLuis2", 2));

            assertTrue(loginService.login("ana@correo.com", "claveAna1"));
            assertTrue(loginService.login("luis@correo.com", "claveLuis2"));
            assertFalse(loginService.login("ana@correo.com", "claveLuis2"));
            assertFalse(loginService.login("luis@correo.com", "claveAna1"));
        }
    }

    // =========================================================================
    // CREATE + LOGIN
    // =========================================================================
    @Nested
    @DisplayName("CREATE - Creación de usuarios en HashMap y verificación de login")
    class CreateCrudTests {

        @Test
        @DisplayName("Usuario recién creado en el HashMap puede iniciar sesión correctamente")
        void create_usuarioValido_permiteLogin() {
            Usuario creado = usuarioServicio.createUser("Carlos", "carlos@correo.com", "segura123");

            assertNotNull(creado);
            assertEquals(1, baseDeDatos.size());
            assertTrue(loginService.login("carlos@correo.com", "segura123"));
        }

        @Test
        @DisplayName("Usuario creado con contraseña de longitud mínima (8) y máxima (16) puede iniciar sesión")
        void create_passwordLimites_permiteLogin() {
            Usuario min = usuarioServicio.createUser("Min", "min@correo.com", "12345678");
            Usuario max = usuarioServicio.createUser("Max", "max@correo.com", "1234567890123456");

            assertNotNull(min);
            assertNotNull(max);
            assertEquals(2, baseDeDatos.size());
            assertTrue(loginService.login("min@correo.com", "12345678"));
            assertTrue(loginService.login("max@correo.com", "1234567890123456"));
        }

        @Test
        @DisplayName("Creación fallida por validaciones no inserta en HashMap y el login retorna false")
        void create_datosInvalidos_noInsertaYLoginFalla() {
            assertNull(usuarioServicio.createUser("", "vacio@correo.com", "clave1234"));
            assertNull(usuarioServicio.createUser("SinArroba", "correo.invalido", "clave1234"));
            assertNull(usuarioServicio.createUser("Corta", "corta@correo.com", "1234567"));
            assertNull(usuarioServicio.createUser("Larga", "larga@correo.com", "12345678901234567"));

            assertTrue(baseDeDatos.isEmpty());
            assertFalse(loginService.login("vacio@correo.com", "clave1234"));
            assertFalse(loginService.login("corta@correo.com", "1234567"));
        }

        @Test
        @DisplayName("Crear un email duplicado conserva el original y solo funciona el login con la contraseña original")
        void create_emailDuplicado_conservaCredencialesOriginales() {
            Usuario original = usuarioServicio.createUser("Ana", "ana@correo.com", "original12");
            Usuario duplicado = usuarioServicio.createUser("Ana 2", "ana@correo.com", "nuevaClave99");

            assertEquals(original.getId(), duplicado.getId());
            assertEquals(1, baseDeDatos.size());
            assertTrue(loginService.login("ana@correo.com", "original12"));
            assertFalse(loginService.login("ana@correo.com", "nuevaClave99"));
        }
    }

    // =========================================================================
    // READ + LOGIN
    // =========================================================================
    @Nested
    @DisplayName("READ - Lectura de usuarios en HashMap y verificación de login")
    class ReadCrudTests {

        @Test
        @DisplayName("Todos los usuarios listados con findAllUsers pueden autenticarse")
        void read_findAllUsers_todosAutenticanCorrectamente() {
            usuarioServicio.createUser("Ana", "ana@correo.com", "claveAna1");
            usuarioServicio.createUser("Luis", "luis@correo.com", "claveLuis2");

            List<Usuario> usuarios = usuarioServicio.findAllUsers();

            assertEquals(2, usuarios.size());
            for (Usuario u : usuarios) {
                assertTrue(loginService.login(u.getEmail(), u.getPassword()));
            }
        }

        @Test
        @DisplayName("Usuario encontrado por ID y por email coincide con las credenciales de login")
        void read_findByIdYEmail_loginExitoso() {
            Usuario creado = usuarioServicio.createUser("María", "maria@correo.com", "mariaPass1");

            Usuario porId = usuarioServicio.findUserById(creado.getId());
            Usuario porEmail = usuarioServicio.findUserByEmail("maria@correo.com");

            assertNotNull(porId);
            assertNotNull(porEmail);
            assertEquals(porId.getId(), porEmail.getId());
            assertTrue(loginService.login(porEmail.getEmail(), porEmail.getPassword()));
        }

        @Test
        @DisplayName("Búsquedas de usuarios inexistentes retornan null y su login falla")
        void read_usuarioInexistente_retornaNullYLoginFalla() {
            assertNull(usuarioServicio.findUserById(999));
            assertNull(usuarioServicio.findUserByEmail("nadie@correo.com"));
            assertTrue(usuarioServicio.findAllUsers().isEmpty());
            assertFalse(loginService.login("nadie@correo.com", "cualquiera1"));
        }
    }

    // =========================================================================
    // UPDATE + LOGIN
    // =========================================================================
    @Nested
    @DisplayName("UPDATE - Actualización de usuarios en HashMap y verificación de login")
    class UpdateCrudTests {

        @Test
        @DisplayName("Al actualizar contraseña y nombre, falla login con la contraseña anterior y funciona con la nueva")
        void update_nombreYPasswordValidos_actualizaCredencialesDeLogin() {
            Usuario creado = usuarioServicio.createUser("Pedro", "pedro@correo.com", "claveVieja1");
            assertTrue(loginService.login("pedro@correo.com", "claveVieja1"));

            Usuario cambios = new Usuario("Pedro Actualizado", "pedro@correo.com", "claveNueva2", creado.getId());
            Usuario actualizado = usuarioServicio.updateUser(cambios);

            assertEquals("Pedro Actualizado", actualizado.getNombre());
            assertFalse(loginService.login("pedro@correo.com", "claveVieja1"));
            assertTrue(loginService.login("pedro@correo.com", "claveNueva2"));
        }

        @Test
        @DisplayName("Al actualizar solo el nombre (password null o inválida), el login mantiene la contraseña anterior")
        void update_soloNombreOPasswordInvalida_mantienePasswordEnLogin() {
            Usuario creado = usuarioServicio.createUser("Sofía", "sofia@correo.com", "claveSegura1");

            // Password null
            usuarioServicio.updateUser(new Usuario("Sofía G.", "sofia@correo.com", null, creado.getId()));
            assertTrue(loginService.login("sofia@correo.com", "claveSegura1"));

            // Password demasiado corta (< 8)
            usuarioServicio.updateUser(new Usuario("Sofía Gómez", "sofia@correo.com", "1234567", creado.getId()));
            assertFalse(loginService.login("sofia@correo.com", "1234567"));
            assertTrue(loginService.login("sofia@correo.com", "claveSegura1"));

            // Password demasiado larga (> 16)
            usuarioServicio.updateUser(
                    new Usuario("Sofía Final", "sofia@correo.com", "12345678901234567", creado.getId()));
            assertFalse(loginService.login("sofia@correo.com", "12345678901234567"));
            assertTrue(loginService.login("sofia@correo.com", "claveSegura1"));
            assertEquals("Sofía Final", baseDeDatos.get(creado.getId()).getNombre());
        }

        @Test
        @DisplayName("Al actualizar solo la contraseña (nombre vacío o null), cambia la contraseña para el login")
        void update_soloPassword_conservaNombreYActualizaLogin() {
            Usuario creado = usuarioServicio.createUser("Jorge", "jorge@correo.com", "claveInicial");

            Usuario actualizado = usuarioServicio.updateUser(
                    new Usuario("   ", "jorge@correo.com", "nuevaClave12", creado.getId()));

            assertEquals("Jorge", actualizado.getNombre());
            assertFalse(loginService.login("jorge@correo.com", "claveInicial"));
            assertTrue(loginService.login("jorge@correo.com", "nuevaClave12"));
        }

        @Test
        @DisplayName("Intentar actualizar un usuario inexistente lanza IllegalArgumentException y no permite login")
        void update_usuarioInexistente_lanzaExcepcion() {
            Usuario inexistente = new Usuario("Fantasma", "fantasma@correo.com", "clave1234", 404);

            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> usuarioServicio.updateUser(inexistente));

            assertEquals("No existe un usuario con id: 404", ex.getMessage());
            assertFalse(loginService.login("fantasma@correo.com", "clave1234"));
        }
    }

    // =========================================================================
    // DELETE + LOGIN
    // =========================================================================
    @Nested
    @DisplayName("DELETE - Eliminación de usuarios en HashMap y verificación de login")
    class DeleteCrudTests {

        @Test
        @DisplayName("Después de eliminar un usuario del HashMap, su login debe retornar false")
        void delete_usuarioExistente_bloqueaLoginPosterior() {
            Usuario creado = usuarioServicio.createUser("Elena", "elena@correo.com", "elenaPass1");
            assertTrue(loginService.login("elena@correo.com", "elenaPass1"));

            boolean eliminado = usuarioServicio.deleteUser(creado.getId());

            assertTrue(eliminado);
            assertFalse(baseDeDatos.containsKey(creado.getId()));
            assertFalse(loginService.login("elena@correo.com", "elenaPass1"));
        }

        @Test
        @DisplayName("Eliminar un usuario no afecta el login de otros usuarios en el HashMap")
        void delete_unUsuario_otrosUsuariosSiguenAutenticando() {
            Usuario u1 = usuarioServicio.createUser("Ana", "ana@correo.com", "claveAna1");
            usuarioServicio.createUser("Luis", "luis@correo.com", "claveLuis2");

            assertTrue(usuarioServicio.deleteUser(u1.getId()));
            assertEquals(1, baseDeDatos.size());
            assertFalse(loginService.login("ana@correo.com", "claveAna1"));
            assertTrue(loginService.login("luis@correo.com", "claveLuis2"));
        }

        @Test
        @DisplayName("Eliminar un usuario inexistente retorna false y no altera el login de los existentes")
        void delete_usuarioInexistente_retornaFalseYNoAlteraExistentes() {
            usuarioServicio.createUser("Ana", "ana@correo.com", "claveAna1");

            boolean eliminado = usuarioServicio.deleteUser(999);

            assertFalse(eliminado);
            assertEquals(1, baseDeDatos.size());
            assertTrue(loginService.login("ana@correo.com", "claveAna1"));
        }
    }
}

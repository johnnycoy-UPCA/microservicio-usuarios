package co.edu.clase.microservicio_usuarios.dominio.casouso;

import co.edu.clase.microservicio_usuarios.dominio.excepcion.ExcepcionUsuarios;
import co.edu.clase.microservicio_usuarios.dominio.modelo.PaginaResultado;
import co.edu.clase.microservicio_usuarios.dominio.modelo.Rol;
import co.edu.clase.microservicio_usuarios.dominio.modelo.Usuario;
import co.edu.clase.microservicio_usuarios.dominio.spi.UsuarioPersistenciaPuerto;
import co.edu.clase.microservicio_usuarios.util.constantes.CodigosError;
import co.edu.clase.microservicio_usuarios.util.enumeraciones.PerfilUsuario;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListarPropietariosCasoUsoTest {

    @Mock
    private UsuarioPersistenciaPuerto
            usuarioPersistenciaPuerto;

    private ListarPropietariosCasoUso casoUso;

    @BeforeEach
    void configurar() {
        casoUso = new ListarPropietariosCasoUso(
                usuarioPersistenciaPuerto
        );
    }

    @Test
    void debeListarPropietariosActivosEInactivos() {

        Usuario activo = crearPropietario(
                10L,
                true
        );

        Usuario inactivo = crearPropietario(
                11L,
                false
        );

        PaginaResultado<Usuario> pagina =
                new PaginaResultado<>(
                        List.of(activo, inactivo),
                        0,
                        10,
                        2,
                        1,
                        true,
                        true
                );

        when(usuarioPersistenciaPuerto
                .listarPorPerfil(
                        PerfilUsuario.PROPIETARIO,
                        0,
                        10
                ))
                .thenReturn(pagina);

        PaginaResultado<Usuario> resultado =
                casoUso.listar(0, 10);

        assertEquals(
                2,
                resultado.getContenido().size()
        );

        assertEquals(
                2,
                resultado.getTotalElementos()
        );

        assertTrue(
                resultado.getContenido()
                        .get(0)
                        .getActivo()
        );

        assertFalse(
                resultado.getContenido()
                        .get(1)
                        .getActivo()
        );

        verify(usuarioPersistenciaPuerto)
                .listarPorPerfil(
                        PerfilUsuario.PROPIETARIO,
                        0,
                        10
                );
    }

    @Test
    void debeDevolverPaginaVacia() {

        PaginaResultado<Usuario> pagina =
                new PaginaResultado<>(
                        List.of(),
                        0,
                        10,
                        0,
                        0,
                        true,
                        true
                );

        when(usuarioPersistenciaPuerto
                .listarPorPerfil(
                        PerfilUsuario.PROPIETARIO,
                        0,
                        10
                ))
                .thenReturn(pagina);

        PaginaResultado<Usuario> resultado =
                casoUso.listar(0, 10);

        assertTrue(
                resultado.getContenido().isEmpty()
        );

        assertEquals(
                0,
                resultado.getTotalElementos()
        );
    }

    @Test
    void debeRechazarPaginaNegativa() {

        ExcepcionUsuarios excepcion =
                assertThrows(
                        ExcepcionUsuarios.class,
                        () -> casoUso.listar(-1, 10)
                );

        assertEquals(
                CodigosError.SOLICITUD_INVALIDA,
                excepcion.getCodigo()
        );

        verifyNoInteractions(
                usuarioPersistenciaPuerto
        );
    }

    @Test
    void debeRechazarTamanoCero() {

        assertThrows(
                ExcepcionUsuarios.class,
                () -> casoUso.listar(0, 0)
        );

        verifyNoInteractions(
                usuarioPersistenciaPuerto
        );
    }

    @Test
    void debeRechazarTamanoMayorACien() {

        assertThrows(
                ExcepcionUsuarios.class,
                () -> casoUso.listar(0, 101)
        );

        verifyNoInteractions(
                usuarioPersistenciaPuerto
        );
    }

    @Test
    void debeAceptarTamanoMaximo() {

        PaginaResultado<Usuario> pagina =
                new PaginaResultado<>(
                        List.of(),
                        0,
                        100,
                        0,
                        0,
                        true,
                        true
                );

        when(usuarioPersistenciaPuerto
                .listarPorPerfil(
                        PerfilUsuario.PROPIETARIO,
                        0,
                        100
                ))
                .thenReturn(pagina);

        PaginaResultado<Usuario> resultado =
                casoUso.listar(0, 100);

        assertEquals(
                100,
                resultado.getTamanoPagina()
        );

        verify(usuarioPersistenciaPuerto)
                .listarPorPerfil(
                        PerfilUsuario.PROPIETARIO,
                        0,
                        100
                );
    }

    private Usuario crearPropietario(
            Long id,
            boolean activo) {

        Usuario usuario = new Usuario();

        usuario.setId(id);
        usuario.setNombre("Propietario");
        usuario.setApellido("Prueba");
        usuario.setActivo(activo);

        usuario.setRol(
                new Rol(
                        2L,
                        PerfilUsuario.PROPIETARIO,
                        "Propietario",
                        true
                )
        );

        return usuario;
    }
}
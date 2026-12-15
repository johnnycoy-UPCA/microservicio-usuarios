package co.edu.clase.microservicio_usuarios.infraestructura.entrada.seguridad;

import co.edu.clase.microservicio_usuarios.aplicacion.dto.respuesta.PaginaRespuestaDto;
import co.edu.clase.microservicio_usuarios.aplicacion.dto.respuesta.UsuarioRespuestaDto;
import co.edu.clase.microservicio_usuarios.aplicacion.handler.ListarPropietariosHandler;
import co.edu.clase.microservicio_usuarios.dominio.spi.TokenSeguridadPuerto;
import co.edu.clase.microservicio_usuarios.util.constantes.ConstantesApi;
import co.edu.clase.microservicio_usuarios.util.enumeraciones.EstadoToken;
import co.edu.clase.microservicio_usuarios.util.enumeraciones.PerfilUsuario;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("desarrollo")
class ListarPropietariosSeguridadTest {

    private static final String RUTA =
            ConstantesApi.API_USUARIOS
                    + ConstantesApi.PROPIETARIOS;

    private static final String TOKEN =
            "token-prueba-ext01";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TokenSeguridadPuerto
            tokenSeguridadPuerto;

    @MockitoBean
    private ListarPropietariosHandler
            listarPropietariosHandler;

    @Test
    void debePermitirConsultaAlAdministrador()
            throws Exception {

        configurarToken(
                PerfilUsuario.ADMINISTRADOR
        );

        PaginaRespuestaDto<UsuarioRespuestaDto>
                pagina =
                new PaginaRespuestaDto<>(
                        List.of(),
                        0,
                        10,
                        0,
                        0,
                        true,
                        true
                );

        when(listarPropietariosHandler.ejecutar(
                0,
                10
        )).thenReturn(pagina);

        mockMvc.perform(
                        get(RUTA)
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer " + TOKEN
                                )
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.contenido.length()")
                                .value(0)
                )
                .andExpect(
                        jsonPath("$.paginaActual")
                                .value(0)
                );

        verify(listarPropietariosHandler)
                .ejecutar(0, 10);
    }

    @Test
    void debeRechazarConsultaDelPropietario()
            throws Exception {

        verificarAccesoDenegado(
                PerfilUsuario.PROPIETARIO
        );
    }

    @Test
    void debeRechazarConsultaDelEmpleado()
            throws Exception {

        verificarAccesoDenegado(
                PerfilUsuario.EMPLEADO
        );
    }

    @Test
    void debeRechazarConsultaDelCliente()
            throws Exception {

        verificarAccesoDenegado(
                PerfilUsuario.CLIENTE
        );
    }

    @Test
    void debeRechazarConsultaSinToken()
            throws Exception {

        mockMvc.perform(
                        get(RUTA)
                )
                .andExpect(
                        status().isUnauthorized()
                );

        verify(
                listarPropietariosHandler,
                never()
        ).ejecutar(
                0,
                10
        );
    }

    private void verificarAccesoDenegado(
            PerfilUsuario perfil)
            throws Exception {

        configurarToken(perfil);

        mockMvc.perform(
                        get(RUTA)
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer " + TOKEN
                                )
                )
                .andExpect(
                        status().isForbidden()
                );

        verify(
                listarPropietariosHandler,
                never()
        ).ejecutar(
                0,
                10
        );
    }

    private void configurarToken(
            PerfilUsuario perfil) {

        when(tokenSeguridadPuerto.validar(TOKEN))
                .thenReturn(
                        EstadoToken.VALIDO
                );

        when(tokenSeguridadPuerto.extraerCorreo(TOKEN))
                .thenReturn(
                        "usuario@prueba.com"
                );

        when(tokenSeguridadPuerto.extraerUsuarioId(TOKEN))
                .thenReturn(10L);

        when(tokenSeguridadPuerto.extraerPerfil(TOKEN))
                .thenReturn(perfil);
    }
}

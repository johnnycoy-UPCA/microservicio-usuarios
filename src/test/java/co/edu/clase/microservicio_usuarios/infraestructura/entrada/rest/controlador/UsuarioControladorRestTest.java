package co.edu.clase.microservicio_usuarios.infraestructura.entrada.rest.controlador;

import co.edu.clase.microservicio_usuarios.aplicacion.dto.respuesta.PaginaRespuestaDto;
import co.edu.clase.microservicio_usuarios.aplicacion.dto.respuesta.UsuarioRespuestaDto;
import co.edu.clase.microservicio_usuarios.aplicacion.dto.solicitud.CrearEmpleadoSolicitudDto;
import co.edu.clase.microservicio_usuarios.aplicacion.dto.solicitud.CrearPropietarioSolicitudDto;
import co.edu.clase.microservicio_usuarios.aplicacion.dto.solicitud.RegistrarClienteSolicitudDto;
import co.edu.clase.microservicio_usuarios.aplicacion.handler.ConsultarContactoClienteHandler;
import co.edu.clase.microservicio_usuarios.aplicacion.handler.ConsultarUsuarioHandler;
import co.edu.clase.microservicio_usuarios.aplicacion.handler.CrearEmpleadoHandler;
import co.edu.clase.microservicio_usuarios.aplicacion.handler.CrearPropietarioHandler;
import co.edu.clase.microservicio_usuarios.aplicacion.handler.ListarPropietariosHandler;
import co.edu.clase.microservicio_usuarios.aplicacion.handler.RegistrarClienteHandler;
import co.edu.clase.microservicio_usuarios.aplicacion.handler.ValidarEmpleadoHandler;
import co.edu.clase.microservicio_usuarios.dominio.excepcion.ExcepcionUsuarios;
import co.edu.clase.microservicio_usuarios.infraestructura.entrada.rest.manejador.ManejadorGlobalExcepciones;
import co.edu.clase.microservicio_usuarios.infraestructura.entrada.seguridad.UsuarioAutenticado;
import co.edu.clase.microservicio_usuarios.util.constantes.ConstantesApi;
import co.edu.clase.microservicio_usuarios.util.constantes.MensajesError;
import co.edu.clase.microservicio_usuarios.util.constantes.CodigosError;
import co.edu.clase.microservicio_usuarios.util.enumeraciones.CategoriaError;
import co.edu.clase.microservicio_usuarios.util.enumeraciones.PerfilUsuario;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
// import static org.mockito.Mockito.never;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@ExtendWith(MockitoExtension.class)
class UsuarioControladorRestTest {

	@Mock
	private CrearPropietarioHandler crearPropietarioHandler;
	@Mock
	private ConsultarUsuarioHandler consultarUsuarioHandler;
	@Mock
	private RegistrarClienteHandler registrarClienteHandler;
	@Mock
	private CrearEmpleadoHandler crearEmpleadoHandler;
	@Mock
	private ValidarEmpleadoHandler validarEmpleadoHandler;
	@Mock
	private ConsultarContactoClienteHandler consultarContactoClienteHandler;
	@Mock
	private ListarPropietariosHandler listarPropietariosHandler;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void configurar() {
        UsuarioControladorRest controlador =
			new UsuarioControladorRest(
				crearPropietarioHandler,
				consultarUsuarioHandler,
				registrarClienteHandler,
				crearEmpleadoHandler,
				validarEmpleadoHandler,
				consultarContactoClienteHandler,
				listarPropietariosHandler
			);

        // Validator validador = Validation
        //         .buildDefaultValidatorFactory()
        //         .getValidator();

        LocalValidatorFactoryBean validador =
			new LocalValidatorFactoryBean();

        validador.afterPropertiesSet();
        
        mockMvc = MockMvcBuilders
			.standaloneSetup(controlador)
			.setControllerAdvice(
				new ManejadorGlobalExcepciones()
			)
			.setValidator(validador)
			.setCustomArgumentResolvers(
					new AuthenticationPrincipalArgumentResolver()
			)
			.build();

        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();
    }

	@AfterEach
	void limpiarContextoSeguridad() {
		SecurityContextHolder.clearContext();
	}

    @Test
    void debeCrearPropietarioYResponderCreado() throws Exception {
        CrearPropietarioSolicitudDto solicitud =
			crearSolicitudValida();

        UsuarioRespuestaDto respuesta =
			crearRespuestaValida();

        when(crearPropietarioHandler.ejecutar(
			any(CrearPropietarioSolicitudDto.class)
        )).thenReturn(respuesta);

        mockMvc.perform(post(
				ConstantesApi.API_USUARIOS
				+ ConstantesApi.PROPIETARIOS
			)
			.contentType(MediaType.APPLICATION_JSON)
			.content(objectMapper.writeValueAsString(
					solicitud
			)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(1))
			.andExpect(jsonPath("$.nombre").value("Ana"))
			.andExpect(jsonPath("$.perfil").value("PROPIETARIO"))
			.andExpect(jsonPath("$.activo").value(true))
			.andExpect(jsonPath("$.clave").doesNotExist());

        verify(crearPropietarioHandler)
			.ejecutar(any(
					CrearPropietarioSolicitudDto.class
			));
    }

    @Test
    void debeRechazarSolicitudConDocumentoInvalido()
		throws Exception {

        CrearPropietarioSolicitudDto solicitud =
			crearSolicitudValida();

        solicitud.setDocumentoIdentidad("ABC123");

        mockMvc.perform(post(
				ConstantesApi.API_USUARIOS
				+ ConstantesApi.PROPIETARIOS
			)
			.contentType(MediaType.APPLICATION_JSON)
			.content(objectMapper.writeValueAsString(
					solicitud
			)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.codigo").value("VAL-001"))
			.andExpect(jsonPath(
				"$.detalles.documentoIdentidad"
			).exists());
    }

    @Test
    void debeRechazarCuerpoJsonInvalido() throws Exception {
        String cuerpoInvalido = """
                {
                  "nombre": "Ana",
                  "apellido": "Martinez",
                }
                """;

        mockMvc.perform(post(
				ConstantesApi.API_USUARIOS
				+ ConstantesApi.PROPIETARIOS
			)
			.contentType(MediaType.APPLICATION_JSON)
			.content(cuerpoInvalido))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.codigo").value("VAL-002"));
    }

    @Test
    void debeRegistrarClienteYResponderCreado()
            throws Exception {

        RegistrarClienteSolicitudDto solicitud =
                crearSolicitudClienteValida();

        UsuarioRespuestaDto respuesta =
                crearRespuestaCliente();

        when(registrarClienteHandler.ejecutar(
                any(RegistrarClienteSolicitudDto.class)
        )).thenReturn(respuesta);

        mockMvc.perform(post(
                        ConstantesApi.API_USUARIOS
                        + ConstantesApi.CLIENTES
                )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                solicitud
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(20))
                .andExpect(jsonPath("$.nombre")
                        .value("Cliente"))
                .andExpect(jsonPath("$.perfil")
                        .value("CLIENTE"))
                .andExpect(jsonPath("$.activo")
                        .value(true))
                .andExpect(jsonPath("$.clave")
                        .doesNotExist());

        verify(registrarClienteHandler).ejecutar(
                any(RegistrarClienteSolicitudDto.class)
        );
    }

	@Test
	void debeCrearEmpleadoYResponderCreado()
			throws Exception {

		CrearEmpleadoSolicitudDto solicitud =
				crearSolicitudEmpleadoValida();

		UsuarioRespuestaDto respuesta =
				crearRespuestaEmpleado();

		when(crearEmpleadoHandler.ejecutar(
				any(CrearEmpleadoSolicitudDto.class),
				eq("token-propietario")
		)).thenReturn(respuesta);

		mockMvc.perform(post(
						ConstantesApi.API_USUARIOS
								+ ConstantesApi.EMPLEADOS
				)
						.with(autenticacionPropietario())
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(
								solicitud
						)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(30))
				.andExpect(jsonPath("$.perfil")
						.value("EMPLEADO"))
				.andExpect(jsonPath("$.restauranteId")
						.value(1))
				.andExpect(jsonPath("$.activo")
						.value(true))
				.andExpect(jsonPath("$.clave")
						.doesNotExist());

		verify(crearEmpleadoHandler).ejecutar(
				any(CrearEmpleadoSolicitudDto.class),
				eq("token-propietario")
		);
	}

    private CrearPropietarioSolicitudDto crearSolicitudValida() {
        CrearPropietarioSolicitudDto solicitud =
			new CrearPropietarioSolicitudDto();

        solicitud.setNombre("Ana");
        solicitud.setApellido("Martinez");
        solicitud.setDocumentoIdentidad("1020304050");
        solicitud.setCelular("+573001234567");
        solicitud.setFechaNacimiento(
			LocalDate.of(1990, 5, 20)
        );
        solicitud.setCorreo("ana.martinez@correo.com");
        solicitud.setClave("ClaveSegura123");

        return solicitud;
    }

    private UsuarioRespuestaDto crearRespuestaValida() {
        UsuarioRespuestaDto respuesta =
			new UsuarioRespuestaDto();

        respuesta.setId(1L);
        respuesta.setNombre("Ana");
        respuesta.setApellido("Martinez");
        respuesta.setDocumentoIdentidad("1020304050");
        respuesta.setCelular("+573001234567");
        respuesta.setFechaNacimiento(
			LocalDate.of(1990, 5, 20)
        );
        respuesta.setCorreo("ana.martinez@correo.com");
        respuesta.setPerfil(PerfilUsuario.PROPIETARIO);
        respuesta.setActivo(Boolean.TRUE);
        respuesta.setFechaCreacion(
			LocalDateTime.of(2026, 11, 8, 11, 21)
        );

        return respuesta;
    }

    private RegistrarClienteSolicitudDto
            crearSolicitudClienteValida() {

        RegistrarClienteSolicitudDto solicitud =
                new RegistrarClienteSolicitudDto();

        solicitud.setNombre("Cliente");
        solicitud.setApellido("Prueba");
        solicitud.setDocumentoIdentidad("123456789");
        solicitud.setCelular("+573001234567");
        solicitud.setFechaNacimiento(
                LocalDate.of(2008, 5, 20)
        );
        solicitud.setCorreo("cliente@correo.com");
        solicitud.setClave("ClaveCliente123");

        return solicitud;
    }

    private UsuarioRespuestaDto crearRespuestaCliente() {
        UsuarioRespuestaDto respuesta =
                new UsuarioRespuestaDto();

        respuesta.setId(20L);
        respuesta.setNombre("Cliente");
        respuesta.setApellido("Prueba");
        respuesta.setDocumentoIdentidad("123456789");
        respuesta.setCelular("+573001234567");
        respuesta.setFechaNacimiento(
                LocalDate.of(2008, 5, 20)
        );
        respuesta.setCorreo("cliente@correo.com");
        respuesta.setPerfil(PerfilUsuario.CLIENTE);
        respuesta.setActivo(Boolean.TRUE);
        respuesta.setFechaCreacion(
                LocalDateTime.of(
                        2026, 11, 17, 10, 0
                )
        );

        return respuesta;
    }

	private CrearEmpleadoSolicitudDto
			crearSolicitudEmpleadoValida() {

		CrearEmpleadoSolicitudDto solicitud =
				new CrearEmpleadoSolicitudDto();

		solicitud.setNombre("Empleado");
		solicitud.setApellido("Prueba");
		solicitud.setDocumentoIdentidad("1099001122");
		solicitud.setCelular("+573001234599");
		solicitud.setFechaNacimiento(
				LocalDate.of(1995, 4, 12)
		);
		solicitud.setCorreo("empleado@correo.com");
		solicitud.setClave("ClaveEmpleado#123");
		solicitud.setRestauranteId(1L);

		return solicitud;
	}

	private RequestPostProcessor autenticacionPropietario() {
		return solicitud -> {
			UsuarioAutenticado principal =
					new UsuarioAutenticado(
							10L,
							"propietario@correo.com",
							PerfilUsuario.PROPIETARIO,
							"token-propietario"
					);

			UsernamePasswordAuthenticationToken autenticacion =
					new UsernamePasswordAuthenticationToken(
							principal,
							null,
							List.of(
									new SimpleGrantedAuthority(
											"ROLE_PROPIETARIO"
									)
							)
					);

			SecurityContextHolder
					.getContext()
					.setAuthentication(autenticacion);

			return solicitud;
		};
	}

	private UsuarioRespuestaDto crearRespuestaEmpleado() {
		UsuarioRespuestaDto respuesta =
				new UsuarioRespuestaDto();

		respuesta.setId(30L);
		respuesta.setNombre("Empleado");
		respuesta.setApellido("Prueba");
		respuesta.setDocumentoIdentidad("1099001122");
		respuesta.setCelular("+573001234599");
		respuesta.setFechaNacimiento(
				LocalDate.of(1995, 4, 12)
		);
		respuesta.setCorreo("empleado@correo.com");
		respuesta.setPerfil(PerfilUsuario.EMPLEADO);
		respuesta.setRestauranteId(1L);
		respuesta.setActivo(Boolean.TRUE);
		respuesta.setFechaCreacion(
				LocalDateTime.of(
						2026, 11, 18, 15, 0
				)
		);

		return respuesta;
	}

	@Test
	void debeListarPropietariosYResponderOk()
			throws Exception {

		UsuarioRespuestaDto propietarioActivo =
				crearRespuestaValida();

		UsuarioRespuestaDto propietarioInactivo =
				crearRespuestaValida();

		propietarioInactivo.setId(2L);
		propietarioInactivo.setNombre("Carlos");
		propietarioInactivo.setActivo(false);

		PaginaRespuestaDto<UsuarioRespuestaDto> pagina =
				new PaginaRespuestaDto<>(
						List.of(
								propietarioActivo,
								propietarioInactivo
						),
						0,
						10,
						2,
						1,
						true,
						true
				);

		when(listarPropietariosHandler.ejecutar(
				0,
				10
		)).thenReturn(pagina);

		mockMvc.perform(
						get(
								ConstantesApi.API_USUARIOS
										+ ConstantesApi.PROPIETARIOS
						)
								.param("pagina", "0")
								.param("tamano", "10")
				)
				.andExpect(status().isOk())
				.andExpect(
						jsonPath("$.contenido.length()")
								.value(2)
				)
				.andExpect(
						jsonPath("$.contenido[0].id")
								.value(1)
				)
				.andExpect(
						jsonPath("$.contenido[0].perfil")
								.value("PROPIETARIO")
				)
				.andExpect(
						jsonPath("$.contenido[0].activo")
								.value(true)
				)
				.andExpect(
						jsonPath("$.contenido[1].id")
								.value(2)
				)
				.andExpect(
						jsonPath("$.contenido[1].activo")
								.value(false)
				)
				.andExpect(
						jsonPath("$.paginaActual")
								.value(0)
				)
				.andExpect(
						jsonPath("$.tamanoPagina")
								.value(10)
				)
				.andExpect(
						jsonPath("$.totalElementos")
								.value(2)
				)
				.andExpect(
						jsonPath("$.totalPaginas")
								.value(1)
				)
				.andExpect(
						jsonPath("$.primera")
								.value(true)
				)
				.andExpect(
						jsonPath("$.ultima")
								.value(true)
				)
				.andExpect(
						jsonPath(
								"$.contenido[0].clave"
						).doesNotExist()
				);

		verify(listarPropietariosHandler)
				.ejecutar(0, 10);
	}

	@Test
	void debeDevolverPaginaVacia()
			throws Exception {

		PaginaRespuestaDto<UsuarioRespuestaDto> pagina =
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
						get(
								ConstantesApi.API_USUARIOS
										+ ConstantesApi.PROPIETARIOS
						)
				)
				.andExpect(status().isOk())
				.andExpect(
						jsonPath("$.contenido.length()")
								.value(0)
				)
				.andExpect(
						jsonPath("$.totalElementos")
								.value(0)
				)
				.andExpect(
						jsonPath("$.totalPaginas")
								.value(0)
				);

		verify(listarPropietariosHandler)
				.ejecutar(0, 10);
	}

	@Test
	void debeRecibirPaginacionPersonalizada()
			throws Exception {

		PaginaRespuestaDto<UsuarioRespuestaDto> pagina =
				new PaginaRespuestaDto<>(
						List.of(),
						2,
						5,
						10,
						2,
						false,
						true
				);

		when(listarPropietariosHandler.ejecutar(
				2,
				5
		)).thenReturn(pagina);

		mockMvc.perform(
						get(
								ConstantesApi.API_USUARIOS
										+ ConstantesApi.PROPIETARIOS
						)
								.param("pagina", "2")
								.param("tamano", "5")
				)
				.andExpect(status().isOk())
				.andExpect(
						jsonPath("$.paginaActual")
								.value(2)
				)
				.andExpect(
						jsonPath("$.tamanoPagina")
								.value(5)
				);

		verify(listarPropietariosHandler)
				.ejecutar(2, 5);
	}

	@Test
	void debeRechazarPaginacionInvalida()
			throws Exception {

		when(listarPropietariosHandler.ejecutar(
				-1,
				10
		)).thenThrow(
				new ExcepcionUsuarios(
						CodigosError.SOLICITUD_INVALIDA,
						MensajesError.SOLICITUD_INVALIDA,
						CategoriaError.VALIDACION
				)
		);

		mockMvc.perform(
						get(
								ConstantesApi.API_USUARIOS
										+ ConstantesApi.PROPIETARIOS
						)
								.param("pagina", "-1")
								.param("tamano", "10")
				)
				.andExpect(status().isBadRequest())
				.andExpect(
						jsonPath("$.codigo")
								.value(
										CodigosError
												.SOLICITUD_INVALIDA
								)
				)
				.andExpect(
						jsonPath("$.estado")
								.value(400)
				);

		verify(listarPropietariosHandler)
				.ejecutar(-1, 10);
	}
}
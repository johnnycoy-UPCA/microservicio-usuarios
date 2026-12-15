package co.edu.clase.microservicio_usuarios.infraestructura.salida.persistencia.repositorio;

import co.edu.clase.microservicio_usuarios.infraestructura.salida.persistencia.entidad.RolEntidad;
import co.edu.clase.microservicio_usuarios.infraestructura.salida.persistencia.entidad.UsuarioEntidad;
import co.edu.clase.microservicio_usuarios.util.enumeraciones.PerfilUsuario;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("prueba")
@Transactional
class UsuarioJpaRepositorioTest {

    @Autowired
    private UsuarioJpaRepositorio
            usuarioJpaRepositorio;

    @Autowired
    private RolJpaRepositorio
            rolJpaRepositorio;

    private Long propietarioActivoId;
    private Long propietarioInactivoId;
    private Long clienteId;

    @BeforeEach
    void configurarDatos() {

        RolEntidad rolPropietario =
                obtenerOCrearRol(
                        PerfilUsuario.PROPIETARIO
                );

        RolEntidad rolCliente =
                obtenerOCrearRol(
                        PerfilUsuario.CLIENTE
                );

        UsuarioEntidad propietarioActivo =
                crearUsuario(
                        rolPropietario,
                        true
                );

        UsuarioEntidad propietarioInactivo =
                crearUsuario(
                        rolPropietario,
                        false
                );

        UsuarioEntidad cliente =
                crearUsuario(
                        rolCliente,
                        true
                );

        propietarioActivoId =
                usuarioJpaRepositorio
                        .saveAndFlush(
                                propietarioActivo
                        )
                        .getId();

        propietarioInactivoId =
                usuarioJpaRepositorio
                        .saveAndFlush(
                                propietarioInactivo
                        )
                        .getId();

        clienteId =
                usuarioJpaRepositorio
                        .saveAndFlush(
                                cliente
                        )
                        .getId();
    }

    @Test
    void debeListarUnicamentePropietarios() {

        Page<UsuarioEntidad> resultado =
                consultarPropietarios(
                        0,
                        100
                );

        List<Long> identificadores =
                resultado.getContent()
                        .stream()
                        // .map(UsuarioEntidad::getId)
                        .map(usuario -> usuario.getId())
                        .toList();

        assertTrue(
                identificadores.contains(
                        propietarioActivoId
                )
        );

        assertTrue(
                identificadores.contains(
                        propietarioInactivoId
                )
        );

        assertFalse(
                identificadores.contains(
                        clienteId
                )
        );

        assertTrue(
                resultado.getContent()
                        .stream()
                        .allMatch(
                                usuario ->
                                        usuario.getRol()
                                                .getNombre()
                                                == PerfilUsuario
                                                .PROPIETARIO
                        )
        );
    }

    @Test
    void debeIncluirPropietariosActivosEInactivos() {

        Page<UsuarioEntidad> resultado =
                consultarPropietarios(
                        0,
                        100
                );

        UsuarioEntidad activo =
                resultado.getContent()
                        .stream()
                        .filter(
                                usuario ->
                                        usuario.getId()
                                                .equals(
                                                        propietarioActivoId
                                                )
                        )
                        .findFirst()
                        .orElseThrow();

        UsuarioEntidad inactivo =
                resultado.getContent()
                        .stream()
                        .filter(
                                usuario ->
                                        usuario.getId()
                                                .equals(
                                                        propietarioInactivoId
                                                )
                        )
                        .findFirst()
                        .orElseThrow();

        assertTrue(
                activo.getActivo()
        );

        assertFalse(
                inactivo.getActivo()
        );
    }

    @Test
    void debeOrdenarPorIdentificadorAscendente() {

        Page<UsuarioEntidad> resultado =
                consultarPropietarios(
                        0,
                        100
                );

        List<Long> identificadores =
                resultado.getContent()
                        .stream()
                        // .map(UsuarioEntidad::getId)
                        .map(usuario -> usuario.getId())
                        .toList();

        for (
                int indice = 1;
                indice < identificadores.size();
                indice++
        ) {
            assertTrue(
                    identificadores.get(indice - 1)
                            < identificadores.get(indice)
            );
        }
    }

    @Test
    void debeRespetarPaginacion() {

        Page<UsuarioEntidad> primeraPagina =
                consultarPropietarios(
                        0,
                        1
                );

        Page<UsuarioEntidad> segundaPagina =
                consultarPropietarios(
                        1,
                        1
                );

        assertEquals(
                1,
                primeraPagina.getSize()
        );

        assertEquals(
                1,
                primeraPagina.getContent().size()
        );

        assertEquals(
                1,
                segundaPagina.getContent().size()
        );

        assertNotEquals(
                primeraPagina.getContent()
                        .get(0)
                        .getId(),
                segundaPagina.getContent()
                        .get(0)
                        .getId()
        );

        assertEquals(
                0,
                primeraPagina.getNumber()
        );

        assertEquals(
                1,
                segundaPagina.getNumber()
        );
    }

    @Test
    void debeExcluirUsuariosDeOtrosPerfiles() {

        Page<UsuarioEntidad> resultado =
                consultarPropietarios(
                        0,
                        100
                );

        assertTrue(
                resultado.getContent()
                        .stream()
                        .noneMatch(
                                usuario ->
                                        usuario.getId()
                                                .equals(
                                                        clienteId
                                                )
                        )
        );
    }

    private Page<UsuarioEntidad> consultarPropietarios(
            int pagina,
            int tamano) {

        return usuarioJpaRepositorio
                .findByRolNombre(
                        PerfilUsuario.PROPIETARIO,
                        PageRequest.of(
                                pagina,
                                tamano,
                                Sort.by(
                                        Sort.Direction.ASC,
                                        "id"
                                )
                        )
                );
    }

    private RolEntidad obtenerOCrearRol(
            PerfilUsuario perfil) {

        return rolJpaRepositorio
                .findAll()
                .stream()
                .filter(
                        rol ->
                                rol.getNombre() == perfil
                )
                .findFirst()
                .orElseGet(() -> {

                    RolEntidad rol =
                            new RolEntidad();

                    rol.setNombre(perfil);

                    rol.setDescripcion(
                            "Rol de prueba "
                                    + perfil.name()
                    );

                    rol.setActivo(true);

                    return rolJpaRepositorio
                            .saveAndFlush(rol);
                });
    }

    private UsuarioEntidad crearUsuario(
            RolEntidad rol,
            boolean activo) {

        String identificador =
                UUID.randomUUID()
                        .toString()
                        .replace("-", "")
                        .substring(0, 12);

        LocalDateTime ahora =
                LocalDateTime.now();

        UsuarioEntidad usuario =
                new UsuarioEntidad();

        usuario.setNombre(
                "Usuario"
        );

        usuario.setApellido(
                "Prueba"
        );

        usuario.setDocumentoIdentidad(
                identificador
        );

        usuario.setCelular(
                "+573001234567"
        );

        usuario.setFechaNacimiento(
                LocalDate.of(
                        1990,
                        1,
                        1
                )
        );

        usuario.setCorreo(
                identificador
                        + "@prueba.com"
        );

        usuario.setClave(
                "$2a$10$valorSimuladoSoloParaPrueba"
        );

        usuario.setRol(rol);

        usuario.setRestauranteId(null);

        usuario.setActivo(activo);

        usuario.setFechaCreacion(ahora);
        usuario.setFechaActualizacion(ahora);

        return usuario;
    }
}
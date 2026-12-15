package co.edu.clase.microservicio_usuarios.aplicacion.handler;

import co.edu.clase.microservicio_usuarios.aplicacion.dto.respuesta.PaginaRespuestaDto;
import co.edu.clase.microservicio_usuarios.aplicacion.dto.respuesta.UsuarioRespuestaDto;
import co.edu.clase.microservicio_usuarios.aplicacion.mapeador.UsuarioDtoMapeador;
import co.edu.clase.microservicio_usuarios.dominio.api.ListarPropietariosServicioPuerto;
import co.edu.clase.microservicio_usuarios.dominio.modelo.PaginaResultado;
import co.edu.clase.microservicio_usuarios.dominio.modelo.Usuario;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ListarPropietariosHandler {

    private final ListarPropietariosServicioPuerto
            listarPropietariosServicioPuerto;

    private final UsuarioDtoMapeador
            usuarioDtoMapeador;

    public ListarPropietariosHandler(
            ListarPropietariosServicioPuerto
                    listarPropietariosServicioPuerto,
            UsuarioDtoMapeador usuarioDtoMapeador) {

        this.listarPropietariosServicioPuerto =
                listarPropietariosServicioPuerto;

        this.usuarioDtoMapeador =
                usuarioDtoMapeador;
    }

    @Transactional(readOnly = true)
    public PaginaRespuestaDto<UsuarioRespuestaDto> ejecutar(
            int pagina,
            int tamano) {

        PaginaResultado<Usuario> resultado =
                listarPropietariosServicioPuerto
                        .listar(
                                pagina,
                                tamano
                        );

        return new PaginaRespuestaDto<>(
                resultado.getContenido()
                        .stream()
                        .map(
                                usuarioDtoMapeador
                                        ::aRespuesta
                        )
                        .toList(),
                resultado.getPaginaActual(),
                resultado.getTamanoPagina(),
                resultado.getTotalElementos(),
                resultado.getTotalPaginas(),
                resultado.isPrimera(),
                resultado.isUltima()
        );
    }
}
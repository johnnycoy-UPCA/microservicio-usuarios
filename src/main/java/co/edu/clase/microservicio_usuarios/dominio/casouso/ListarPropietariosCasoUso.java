package co.edu.clase.microservicio_usuarios.dominio.casouso;

import co.edu.clase.microservicio_usuarios.dominio.api.ListarPropietariosServicioPuerto;
import co.edu.clase.microservicio_usuarios.dominio.excepcion.ExcepcionUsuarios;
import co.edu.clase.microservicio_usuarios.dominio.modelo.PaginaResultado;
import co.edu.clase.microservicio_usuarios.dominio.modelo.Usuario;
import co.edu.clase.microservicio_usuarios.dominio.spi.UsuarioPersistenciaPuerto;
import co.edu.clase.microservicio_usuarios.util.constantes.CodigosError;
import co.edu.clase.microservicio_usuarios.util.constantes.MensajesError;
import co.edu.clase.microservicio_usuarios.util.enumeraciones.CategoriaError;
import co.edu.clase.microservicio_usuarios.util.enumeraciones.PerfilUsuario;

public class ListarPropietariosCasoUso
        implements ListarPropietariosServicioPuerto {

    private static final int TAMANO_MAXIMO = 100;

    private final UsuarioPersistenciaPuerto
            usuarioPersistenciaPuerto;

    public ListarPropietariosCasoUso(
            UsuarioPersistenciaPuerto
                    usuarioPersistenciaPuerto) {

        this.usuarioPersistenciaPuerto =
                usuarioPersistenciaPuerto;
    }

    @Override
    public PaginaResultado<Usuario> listar(
            int pagina,
            int tamano) {

        validarPaginacion(pagina, tamano);

        return usuarioPersistenciaPuerto
                .listarPorPerfil(
                        PerfilUsuario.PROPIETARIO,
                        pagina,
                        tamano
                );
    }

    private void validarPaginacion(
            int pagina,
            int tamano) {

        if (pagina < 0
                || tamano < 1
                || tamano > TAMANO_MAXIMO) {

            throw new ExcepcionUsuarios(
                    CodigosError.SOLICITUD_INVALIDA,
                    MensajesError.SOLICITUD_INVALIDA,
                    CategoriaError.VALIDACION
            );
        }
    }
}
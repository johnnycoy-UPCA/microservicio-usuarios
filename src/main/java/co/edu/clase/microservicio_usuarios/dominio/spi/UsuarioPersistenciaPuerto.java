package co.edu.clase.microservicio_usuarios.dominio.spi;

import java.util.Optional;

import co.edu.clase.microservicio_usuarios.dominio.modelo.PaginaResultado;
import co.edu.clase.microservicio_usuarios.dominio.modelo.Usuario;
import co.edu.clase.microservicio_usuarios.util.enumeraciones.PerfilUsuario;

public interface UsuarioPersistenciaPuerto {

    boolean existePorCorreo(String correo);

    boolean existePorDocumentoIdentidad(String documentoIdentidad);

    Optional<Usuario> buscarPorCorreo(String correo);

    Optional<Usuario> buscarPorId(Long usuarioId);

    Usuario guardar(Usuario usuario);

    PaginaResultado<Usuario> listarPorPerfil(
            PerfilUsuario perfil,
            int pagina,
            int tamano
    );
}
package co.edu.clase.microservicio_usuarios.dominio.api;

import co.edu.clase.microservicio_usuarios.dominio.modelo.PaginaResultado;
import co.edu.clase.microservicio_usuarios.dominio.modelo.Usuario;

public interface ListarPropietariosServicioPuerto {

    PaginaResultado<Usuario> listar(
            int pagina,
            int tamano
    );
}
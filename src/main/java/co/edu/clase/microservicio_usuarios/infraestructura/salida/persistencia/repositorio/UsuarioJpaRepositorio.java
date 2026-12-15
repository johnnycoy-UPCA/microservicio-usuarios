package co.edu.clase.microservicio_usuarios.infraestructura.salida.persistencia.repositorio;

import co.edu.clase.microservicio_usuarios.infraestructura.salida.persistencia.entidad.UsuarioEntidad;
import co.edu.clase.microservicio_usuarios.util.enumeraciones.PerfilUsuario;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioJpaRepositorio
        extends JpaRepository<UsuarioEntidad, Long> {

    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByDocumentoIdentidad(String documentoIdentidad);

    Optional<UsuarioEntidad> findByCorreoIgnoreCase(String correo);

    Page<UsuarioEntidad> findByRolNombre(
            PerfilUsuario perfil,
            Pageable paginacion
    );
}
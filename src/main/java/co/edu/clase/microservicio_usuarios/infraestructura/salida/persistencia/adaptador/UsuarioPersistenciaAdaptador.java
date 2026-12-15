package co.edu.clase.microservicio_usuarios.infraestructura.salida.persistencia.adaptador;

import co.edu.clase.microservicio_usuarios.dominio.modelo.PaginaResultado;
import co.edu.clase.microservicio_usuarios.dominio.modelo.Usuario;
import co.edu.clase.microservicio_usuarios.dominio.spi.UsuarioPersistenciaPuerto;
import co.edu.clase.microservicio_usuarios.infraestructura.salida.persistencia.entidad.UsuarioEntidad;
import co.edu.clase.microservicio_usuarios.infraestructura.salida.persistencia.mapeador.UsuarioPersistenciaMapeador;
import co.edu.clase.microservicio_usuarios.infraestructura.salida.persistencia.repositorio.UsuarioJpaRepositorio;
import co.edu.clase.microservicio_usuarios.util.enumeraciones.PerfilUsuario;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class UsuarioPersistenciaAdaptador
	implements UsuarioPersistenciaPuerto {

	private final UsuarioJpaRepositorio usuarioJpaRepositorio;
	private final UsuarioPersistenciaMapeador usuarioPersistenciaMapeador;

	public UsuarioPersistenciaAdaptador(
		UsuarioJpaRepositorio usuarioJpaRepositorio,
		UsuarioPersistenciaMapeador usuarioPersistenciaMapeador) {

		this.usuarioJpaRepositorio = usuarioJpaRepositorio;
		this.usuarioPersistenciaMapeador =
			usuarioPersistenciaMapeador;
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existePorCorreo(String correo) {
		return usuarioJpaRepositorio.existsByCorreoIgnoreCase(correo);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existePorDocumentoIdentidad(
			String documentoIdentidad) {

		return usuarioJpaRepositorio
			.existsByDocumentoIdentidad(documentoIdentidad);
	}

	@Override
	@Transactional
	public Usuario guardar(Usuario usuario) {
		UsuarioEntidad entidad =
			usuarioPersistenciaMapeador.aEntidad(usuario);

		UsuarioEntidad entidadGuardada =
			usuarioJpaRepositorio.save(entidad);

		return usuarioPersistenciaMapeador.aModelo(entidadGuardada);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Usuario> buscarPorCorreo(String correo) {
	return usuarioJpaRepositorio
		.findByCorreoIgnoreCase(correo)
		.map(usuarioPersistenciaMapeador::aModelo);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Usuario> buscarPorId(Long usuarioId) {
		return usuarioJpaRepositorio
				.findById(usuarioId)
				.map(usuarioPersistenciaMapeador::aModelo);
	}

	@Override
	@Transactional(readOnly = true)
	public PaginaResultado<Usuario> listarPorPerfil(
			PerfilUsuario perfil,
			int pagina,
			int tamano) {

		PageRequest paginacion =
				PageRequest.of(
						pagina,
						tamano,
						Sort.by(
								Sort.Direction.ASC,
								"id"
						)
				);

		Page<UsuarioEntidad> resultado =
				usuarioJpaRepositorio.findByRolNombre(
						perfil,
						paginacion
				);

		return new PaginaResultado<>(
				resultado.getContent()
						.stream()
						.map(
								usuarioPersistenciaMapeador
										::aModelo
						)
						.toList(),
				resultado.getNumber(),
				resultado.getSize(),
				resultado.getTotalElements(),
				resultado.getTotalPages(),
				resultado.isFirst(),
				resultado.isLast()
		);
	}
}
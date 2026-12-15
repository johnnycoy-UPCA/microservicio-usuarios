package co.edu.clase.microservicio_usuarios.infraestructura.configuracion;

import co.edu.clase.microservicio_usuarios.dominio.api.AutenticarUsuarioServicioPuerto;
import co.edu.clase.microservicio_usuarios.dominio.api.ConsultarContactoClienteServicioPuerto;
import co.edu.clase.microservicio_usuarios.dominio.api.ConsultarUsuarioServicioPuerto;
import co.edu.clase.microservicio_usuarios.dominio.api.CrearEmpleadoServicioPuerto;
import co.edu.clase.microservicio_usuarios.dominio.api.CrearPropietarioServicioPuerto;
import co.edu.clase.microservicio_usuarios.dominio.api.ListarPropietariosServicioPuerto;
import co.edu.clase.microservicio_usuarios.dominio.api.RegistrarClienteServicioPuerto;
import co.edu.clase.microservicio_usuarios.dominio.api.ValidarEmpleadoServicioPuerto;
import co.edu.clase.microservicio_usuarios.dominio.casouso.AutenticarUsuarioCasoUso;
import co.edu.clase.microservicio_usuarios.dominio.casouso.ConsultarUsuarioCasoUso;
import co.edu.clase.microservicio_usuarios.dominio.casouso.CrearEmpleadoCasoUso;
import co.edu.clase.microservicio_usuarios.dominio.casouso.CrearPropietarioCasoUso;
import co.edu.clase.microservicio_usuarios.dominio.casouso.ListarPropietariosCasoUso;
import co.edu.clase.microservicio_usuarios.dominio.casouso.RegistrarClienteCasoUso;
import co.edu.clase.microservicio_usuarios.dominio.casouso.ValidarEmpleadoCasoUso;
import co.edu.clase.microservicio_usuarios.dominio.casouso.ConsultarContactoClienteCasoUso;
import co.edu.clase.microservicio_usuarios.dominio.spi.CifradorClavePuerto;
import co.edu.clase.microservicio_usuarios.dominio.spi.RestauranteConsultaPuerto;
import co.edu.clase.microservicio_usuarios.dominio.spi.RolPersistenciaPuerto;
import co.edu.clase.microservicio_usuarios.dominio.spi.TokenSeguridadPuerto;
import co.edu.clase.microservicio_usuarios.dominio.spi.UsuarioPersistenciaPuerto;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.RestClient;

import java.time.Clock;

@Configuration
public class BeansConfiguracion {

    @Bean
    public Clock relojAplicacion() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public PasswordEncoder codificadorClave() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CrearPropietarioServicioPuerto crearPropietarioServicioPuerto(
            UsuarioPersistenciaPuerto usuarioPersistenciaPuerto,
            RolPersistenciaPuerto rolPersistenciaPuerto,
            CifradorClavePuerto cifradorClavePuerto,
            Clock relojAplicacion) {

        return new CrearPropietarioCasoUso(
            usuarioPersistenciaPuerto,
            rolPersistenciaPuerto,
            cifradorClavePuerto,
            relojAplicacion
        );
    }

    @Bean
    public AutenticarUsuarioServicioPuerto autenticarUsuarioServicioPuerto(
                    UsuarioPersistenciaPuerto usuarioPersistenciaPuerto,
                    CifradorClavePuerto cifradorClavePuerto,
                    TokenSeguridadPuerto tokenSeguridadPuerto) {

        return new AutenticarUsuarioCasoUso(
            usuarioPersistenciaPuerto,
            cifradorClavePuerto,
            tokenSeguridadPuerto
        );
    }

    @Bean
    public ConsultarUsuarioServicioPuerto
            consultarUsuarioServicioPuerto(
                    UsuarioPersistenciaPuerto
                        usuarioPersistenciaPuerto) {

        return new ConsultarUsuarioCasoUso(
            usuarioPersistenciaPuerto
        );
    }

    @Bean
    public RegistrarClienteServicioPuerto
            registrarClienteServicioPuerto(
                    UsuarioPersistenciaPuerto
                        usuarioPersistenciaPuerto,
                    RolPersistenciaPuerto
                        rolPersistenciaPuerto,
                    CifradorClavePuerto
                        cifradorClavePuerto,
                    Clock relojAplicacion) {

        return new RegistrarClienteCasoUso(
            usuarioPersistenciaPuerto,
            rolPersistenciaPuerto,
            cifradorClavePuerto,
            relojAplicacion
        );
    }

    @Bean
    public RestClient clientePlazoleta(
            PlazoletaServicioPropiedades propiedades) {

        return RestClient.builder()
            .baseUrl(propiedades.getUrlBase())
            .build();
    }

    @Bean
    public CrearEmpleadoServicioPuerto
            crearEmpleadoServicioPuerto(
                    UsuarioPersistenciaPuerto
                        usuarioPersistenciaPuerto,
                    RolPersistenciaPuerto
                        rolPersistenciaPuerto,
                    CifradorClavePuerto
                        cifradorClavePuerto,
                    RestauranteConsultaPuerto
                        restauranteConsultaPuerto,
                    Clock relojAplicacion) {

        return new CrearEmpleadoCasoUso(
            usuarioPersistenciaPuerto,
            rolPersistenciaPuerto,
            cifradorClavePuerto,
            restauranteConsultaPuerto,
            relojAplicacion
        );
    }

    @Bean
    public ValidarEmpleadoServicioPuerto
            validarEmpleadoServicioPuerto(
                    UsuarioPersistenciaPuerto
                            usuarioPersistenciaPuerto) {

        return new ValidarEmpleadoCasoUso(
                usuarioPersistenciaPuerto
        );
    }

    @Bean
    public ConsultarContactoClienteServicioPuerto
            consultarContactoClienteServicioPuerto(
                    UsuarioPersistenciaPuerto
                            usuarioPersistenciaPuerto) {

        return new ConsultarContactoClienteCasoUso(
                usuarioPersistenciaPuerto
        );
    }

    @Bean
    public ListarPropietariosServicioPuerto
            listarPropietariosServicioPuerto(
                    UsuarioPersistenciaPuerto
                            usuarioPersistenciaPuerto) {

        return new ListarPropietariosCasoUso(
                usuarioPersistenciaPuerto
        );
    }
}
package pe.cinemahub.configuracion;
import pe.cinemahub.model.Usuario;
import pe.cinemahub.repositorio.UsuarioRepositorio;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
public class AdministradorInicial {
    @Bean CommandLineRunner crearAdministradorInicial(UsuarioRepositorio usuarios,PasswordEncoder encoder,
            @Value("${CINEMAHUB_ADMIN_CORREO:}") String correo,@Value("${CINEMAHUB_ADMIN_CONTRASENA:}") String contrasena){
        return args->{if(correo.isBlank()&&contrasena.isBlank())return;if(correo.isBlank()||contrasena.isBlank())throw new IllegalStateException("Configure CINEMAHUB_ADMIN_CORREO y CINEMAHUB_ADMIN_CONTRASENA juntos");if(usuarios.findByCorreo(correo).isPresent())return;var u=new Usuario();u.correo=correo.toLowerCase();u.hashContrasena=encoder.encode(contrasena);u.nombre="Administrador";u.apellido="CinemaHub";u.rol="ADMINISTRADOR";usuarios.save(u);};
    }
}

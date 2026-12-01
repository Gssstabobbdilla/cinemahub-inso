package pe.cinemahub.repositorio;
import pe.cinemahub.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface UsuarioRepositorio extends JpaRepository<Usuario,Long> {
    Optional<Usuario> findByCorreo(String correo);
    Optional<Usuario> findByTokenRecuperacion(String tokenRecuperacion);
}

package pe.cinemahub.repositorio;
import pe.cinemahub.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface ClienteRepositorio extends JpaRepository<Cliente,Long> { Optional<Cliente> findByUsuarioIdUsuario(Long idUsuario); }

package pe.cinemahub.repositorio;
import pe.cinemahub.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface ClienteRepositorio extends JpaRepository<Cliente,Long> {
    Optional<Cliente> findByUsuarioIdUsuario(Long idUsuario);
    Optional<Cliente> findByTipoDocumentoAndNumeroDocumento(String tipoDocumento, String numeroDocumento);
    List<Cliente> findByNumeroDocumentoContainingIgnoreCaseOrUsuarioNombreContainingIgnoreCaseOrUsuarioApellidoContainingIgnoreCaseOrUsuarioCorreoContainingIgnoreCase(
        String numeroDocumento, String nombre, String apellido, String correo);
}

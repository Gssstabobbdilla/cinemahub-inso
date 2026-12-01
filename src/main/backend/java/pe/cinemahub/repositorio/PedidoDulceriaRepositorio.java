package pe.cinemahub.repositorio;
import pe.cinemahub.model.PedidoDulceria;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface PedidoDulceriaRepositorio extends JpaRepository<PedidoDulceria,Long> { List<PedidoDulceria> findByEstado(String estado); Optional<PedidoDulceria> findByComprobanteIdComprobante(Long idComprobante); }

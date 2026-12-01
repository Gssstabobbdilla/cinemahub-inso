package pe.cinemahub.repositorio;
import pe.cinemahub.model.DetalleComprobante;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface DetalleComprobanteRepositorio extends JpaRepository<DetalleComprobante,Long> { List<DetalleComprobante> findByComprobanteIdComprobante(Long idComprobante); }

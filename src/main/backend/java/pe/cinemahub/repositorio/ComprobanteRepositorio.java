package pe.cinemahub.repositorio;
import pe.cinemahub.model.Comprobante;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ComprobanteRepositorio extends JpaRepository<Comprobante,Long> { List<Comprobante> findByClienteIdClienteOrderByFechaEmisionDesc(Long idCliente); }

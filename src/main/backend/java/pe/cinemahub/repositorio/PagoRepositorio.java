package pe.cinemahub.repositorio;
import pe.cinemahub.model.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface PagoRepositorio extends JpaRepository<Pago,Long> { Optional<Pago> findByComprobanteIdComprobante(Long idComprobante); }

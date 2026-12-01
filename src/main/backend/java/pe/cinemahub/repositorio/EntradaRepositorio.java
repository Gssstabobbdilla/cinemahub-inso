package pe.cinemahub.repositorio;
import pe.cinemahub.model.Entrada;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;
public interface EntradaRepositorio extends JpaRepository<Entrada,Long> { boolean existsByCodigoQr(String codigoQr); Optional<Entrada> findByCodigoQr(String codigoQr); List<Entrada> findByComprobanteIdComprobante(Long idComprobante); }

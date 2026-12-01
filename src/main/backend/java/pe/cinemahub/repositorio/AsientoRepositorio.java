package pe.cinemahub.repositorio;
import pe.cinemahub.model.Asiento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface AsientoRepositorio extends JpaRepository<Asiento,Long> { List<Asiento> findBySalaIdSala(Long idSala); }

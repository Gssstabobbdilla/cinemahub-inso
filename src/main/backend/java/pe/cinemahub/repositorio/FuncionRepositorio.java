package pe.cinemahub.repositorio;
import pe.cinemahub.model.Funcion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
public interface FuncionRepositorio extends JpaRepository<Funcion,Long> {
    List<Funcion> findByEstadoAndInicioAfter(String estado, LocalDateTime desde);
    boolean existsByPeliculaIdPeliculaAndEstadoAndInicioAfter(Long idPelicula, String estado, LocalDateTime desde);
}

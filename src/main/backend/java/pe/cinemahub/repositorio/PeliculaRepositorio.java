package pe.cinemahub.repositorio;
import pe.cinemahub.model.Pelicula;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PeliculaRepositorio extends JpaRepository<Pelicula,Long> {
    List<Pelicula> findByEstado(String estado);
    boolean existsByTituloIgnoreCase(String titulo);
    boolean existsByTituloIgnoreCaseAndIdPeliculaNot(String titulo, Long idPelicula);
}

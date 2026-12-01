package pe.cinemahub.repositorio;
import pe.cinemahub.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ProductoRepositorio extends JpaRepository<Producto,Long> { List<Producto> findByEstado(String estado); }

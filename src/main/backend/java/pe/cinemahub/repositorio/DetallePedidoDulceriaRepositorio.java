package pe.cinemahub.repositorio;
import pe.cinemahub.model.DetallePedidoDulceria;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface DetallePedidoDulceriaRepositorio extends JpaRepository<DetallePedidoDulceria,Long> {
    List<DetallePedidoDulceria> findByPedidoIdPedido(Long idPedido);
    void deleteByPedidoIdPedido(Long idPedido);
}

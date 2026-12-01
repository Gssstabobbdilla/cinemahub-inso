package pe.cinemahub.repositorio;
import pe.cinemahub.model.FuncionAsiento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface FuncionAsientoRepositorio extends JpaRepository<FuncionAsiento,Long> {
    List<FuncionAsiento> findByFuncionIdFuncion(Long idFuncion);
    List<FuncionAsiento> findByFuncionIdFuncionAndTokenReserva(Long idFuncion,String tokenReserva);
    List<FuncionAsiento> findByEstadoAndVenceReservaBefore(String estado,java.time.LocalDateTime fecha);
    Optional<FuncionAsiento> findByFuncionIdFuncionAndAsientoIdAsiento(Long idFuncion,Long idAsiento);
}

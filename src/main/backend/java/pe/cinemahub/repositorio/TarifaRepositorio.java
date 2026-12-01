package pe.cinemahub.repositorio;
import pe.cinemahub.model.Tarifa;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface TarifaRepositorio extends JpaRepository<Tarifa,Long> {
    List<Tarifa> findByFuncionIdFuncionAndActivaTrue(Long idFuncion);
    List<Tarifa> findByFuncionIdFuncionAndActivaTrueOrderByCategoriaAsc(Long idFuncion);
    Optional<Tarifa> findByFuncionIdFuncionAndCategoriaAndActivaTrue(Long idFuncion,String categoria);
    Optional<Tarifa> findByFuncionIdFuncionAndCategoria(Long idFuncion,String categoria);
}

package pe.cinemahub.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="funcion_asiento",uniqueConstraints=@UniqueConstraint(columnNames={"id_funcion","id_asiento"}))
public class FuncionAsiento {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long idFuncionAsiento;
    @ManyToOne(optional=false) @JoinColumn(name="id_funcion",nullable=false) public Funcion funcion;
    @ManyToOne(optional=false) @JoinColumn(name="id_asiento",nullable=false) public Asiento asiento;
    @Column(nullable=false) public String estado="DISPONIBLE";
    public LocalDateTime venceReserva;
    @Column(length=36) public String tokenReserva;
    @Version public Long version;
}

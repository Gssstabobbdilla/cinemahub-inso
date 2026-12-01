package pe.cinemahub.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="tarifa",uniqueConstraints=@UniqueConstraint(columnNames={"id_funcion","categoria"}))
public class Tarifa {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long idTarifa;
    @ManyToOne(optional=false) @JoinColumn(name="id_funcion",nullable=false) public Funcion funcion;
    @Column(nullable=false,length=30) public String categoria;
    @Column(nullable=false,precision=10,scale=2) public BigDecimal precio;
    @Column(nullable=false) public boolean activa=true;
    @Version public Long version;
}

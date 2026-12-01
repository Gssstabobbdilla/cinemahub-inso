package pe.cinemahub.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="producto")
public class Producto {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long idProducto;
    @Column(nullable=false) public String nombre;
    @Column(nullable=false,length=80) public String categoria;
    @Column(nullable=false,precision=10,scale=2) public BigDecimal precio;
    @Column(nullable=false) public Integer stock=0;
    @Column(nullable=false) public String estado="ACTIVO";
    @Version public Long version;
}

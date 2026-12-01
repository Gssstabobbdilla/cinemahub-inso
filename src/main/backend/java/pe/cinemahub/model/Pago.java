package pe.cinemahub.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name="pago")
public class Pago {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long idPago;
    @OneToOne(optional=false) @JoinColumn(name="id_comprobante",nullable=false,unique=true) public Comprobante comprobante;
    @Column(nullable=false) public String metodo;
    @Column(nullable=false,precision=10,scale=2) public BigDecimal monto;
    @Column(nullable=false) public String estado="PENDIENTE";
    public LocalDateTime fechaPago;
    public String referenciaExterna;
}

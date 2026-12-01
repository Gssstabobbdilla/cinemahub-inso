package pe.cinemahub.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name="comprobante",uniqueConstraints=@UniqueConstraint(columnNames={"tipo","serie","numero"}))
public class Comprobante {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long idComprobante;
    @ManyToOne @JoinColumn(name="id_cliente") public Cliente cliente;
    @Column(nullable=false) public String tipo;
    @Column(nullable=false) public String serie;
    @Column(nullable=false) public String numero;
    @Column(nullable=false) public String canal;
    @Column(length=11) public String ruc;
    @Column(length=200) public String razonSocial;
    @Column(nullable=false) public LocalDateTime fechaEmision=LocalDateTime.now();
    @Column(nullable=false,precision=10,scale=2) public BigDecimal subtotal;
    @Column(nullable=false,precision=10,scale=2) public BigDecimal descuento=BigDecimal.ZERO;
    @Column(nullable=false,precision=10,scale=2) public BigDecimal montoTotal;
    @Column(nullable=false) public String estado="EMITIDO";
}

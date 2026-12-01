package pe.cinemahub.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name="entrada",uniqueConstraints={@UniqueConstraint(columnNames={"id_funcion","id_asiento"}),@UniqueConstraint(columnNames="codigo_qr")})
public class Entrada {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long idEntrada;
    @ManyToOne(optional=false) @JoinColumn(name="id_comprobante",nullable=false) public Comprobante comprobante;
    @ManyToOne(optional=false) @JoinColumn(name="id_funcion",nullable=false) public Funcion funcion;
    @ManyToOne(optional=false) @JoinColumn(name="id_asiento",nullable=false) public Asiento asiento;
    @Column(nullable=false,unique=true) public String codigoQr;
    @Column(nullable=false) public String tarifa;
    @Column(nullable=false,precision=10,scale=2) public BigDecimal precio;
    @Column(nullable=false) public String estado="EMITIDA";
    public LocalDateTime fechaEmision=LocalDateTime.now();
    public LocalDateTime fechaIngreso;
}

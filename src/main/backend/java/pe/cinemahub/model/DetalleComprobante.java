package pe.cinemahub.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="detalle_comprobante")
public class DetalleComprobante {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long idDetalle;
    @ManyToOne(optional=false) @JoinColumn(name="id_comprobante",nullable=false) public Comprobante comprobante;
    @ManyToOne(optional=false) @JoinColumn(name="id_producto",nullable=false) public Producto producto;
    @Column(nullable=false) public Integer cantidad;
    @Column(nullable=false,precision=10,scale=2) public BigDecimal precioUnitario;
    @Column(nullable=false,precision=10,scale=2) public BigDecimal subtotal;
}

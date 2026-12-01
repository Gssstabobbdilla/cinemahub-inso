package pe.cinemahub.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="pedido_dulceria")
public class PedidoDulceria {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long idPedido;
    @ManyToOne @JoinColumn(name="id_cliente") public Cliente cliente;
    @OneToOne @JoinColumn(name="id_comprobante",unique=true) public Comprobante comprobante;
    @Column(nullable=false) public String estado="CARRITO";
    public LocalDateTime fechaCreacion=LocalDateTime.now();
    public LocalDateTime fechaEntrega;
    @Column(length=500) public String observacion;
    @Version public Long version;
}

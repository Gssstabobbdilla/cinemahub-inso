package pe.cinemahub.model;
import jakarta.persistence.*;
@Entity @Table(name="cliente", uniqueConstraints=@UniqueConstraint(columnNames={"tipo_documento","numero_documento"}))
public class Cliente {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long idCliente;
    @OneToOne(optional=false) @JoinColumn(name="id_usuario",nullable=false,unique=true) public Usuario usuario;
    @Column(name="tipo_documento",nullable=false,length=30) public String tipoDocumento;
    @Column(name="numero_documento",nullable=false,length=40) public String numeroDocumento;
    @Column(nullable=false,length=30) public String telefono;
    @Column(nullable=false,length=60) public String nacionalidad;
}

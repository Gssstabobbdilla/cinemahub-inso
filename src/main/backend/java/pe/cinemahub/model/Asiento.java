package pe.cinemahub.model;
import jakarta.persistence.*;
@Entity @Table(name="asiento",uniqueConstraints=@UniqueConstraint(columnNames={"id_sala","fila","numero"}))
public class Asiento {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long idAsiento;
    @ManyToOne(optional=false) @JoinColumn(name="id_sala",nullable=false) public Sala sala;
    @Column(nullable=false,length=8) public String fila;
    @Column(nullable=false) public Integer numero;
    @Column(nullable=false,length=30) public String tipo="GENERAL";
}

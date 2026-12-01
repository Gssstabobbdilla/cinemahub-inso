package pe.cinemahub.model;
import jakarta.persistence.*;
@Entity @Table(name="sala")
public class Sala {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long idSala;
    @Column(nullable=false) public String nombre;
    @Column(nullable=false) public Integer capacidad;
    @Column(nullable=false) public String formatoSoportado;
    @Column(nullable=false) public String estado="ACTIVA";
}

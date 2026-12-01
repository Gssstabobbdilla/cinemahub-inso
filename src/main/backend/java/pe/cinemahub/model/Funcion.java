package pe.cinemahub.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name="funcion")
public class Funcion {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long idFuncion;
    @ManyToOne(optional=false) @JoinColumn(name="id_pelicula",nullable=false) public Pelicula pelicula;
    @ManyToOne(optional=false) @JoinColumn(name="id_sala",nullable=false) public Sala sala;
    @Column(nullable=false) public LocalDateTime inicio;
    @Column(nullable=false) public String formato;
    @Column(nullable=false,precision=10,scale=2) public BigDecimal tarifaBase;
    @Column(nullable=false) public String estado="PROGRAMADA";
}

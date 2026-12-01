package pe.cinemahub.model;
import jakarta.persistence.*;
@Entity @Table(name="pelicula")
public class Pelicula {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long idPelicula;
    @Column(nullable=false) public String titulo;
    @Column(length=5000) public String sinopsis;
    public Integer duracion;
    public String clasificacion;
    public String genero;
    public String poster;
    @Column(nullable=false) public String estado="ACTIVA";
}

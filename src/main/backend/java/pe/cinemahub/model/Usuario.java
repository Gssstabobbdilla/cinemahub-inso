package pe.cinemahub.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDateTime;

@Entity @Table(name="usuario")
public class Usuario {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long idUsuario;
    @Column(nullable=false, unique=true, length=180) public String correo;
    @JsonIgnore @Column(nullable=false) public String hashContrasena;
    @Column(nullable=false, length=80) public String nombre;
    @Column(nullable=false, length=100) public String apellido;
    @Column(nullable=false, length=30) public String rol="CLIENTE";
    @Column(nullable=false, length=20) public String estado="ACTIVO";
    @JsonIgnore @Column(length=100) public String tokenRecuperacion;
    @JsonIgnore public LocalDateTime venceTokenRecuperacion;
    public LocalDateTime creadoEn=LocalDateTime.now();
}

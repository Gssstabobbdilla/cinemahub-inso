package pe.cinemahub.dto;
import jakarta.validation.constraints.NotBlank;
public record PeliculaSolicitud(@NotBlank String titulo,String sinopsis,Integer duracion,String clasificacion,String genero,String poster) {}

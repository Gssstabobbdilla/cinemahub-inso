package pe.cinemahub.dto;
import jakarta.validation.constraints.*;
public record SalaSolicitud(@NotBlank String nombre,@Positive int capacidad,@NotBlank String formatoSoportado) {}

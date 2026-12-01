package pe.cinemahub.dto;
import jakarta.validation.constraints.*;
public record AsientoSolicitud(@NotBlank String fila,@Positive int numero,@NotBlank String tipo) {}

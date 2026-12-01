package pe.cinemahub.dto;
import jakarta.validation.constraints.*;
public record RegistroClienteTaquillaSolicitud(
    @Email @NotBlank String correo,
    @NotBlank String nombre,
    @NotBlank String apellido,
    @NotBlank String tipoDocumento,
    @NotBlank String numeroDocumento,
    @NotBlank String telefono,
    @NotBlank String nacionalidad
) {}

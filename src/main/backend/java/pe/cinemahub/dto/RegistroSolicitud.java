package pe.cinemahub.dto;
import jakarta.validation.constraints.*;
public record RegistroSolicitud(@Email @NotBlank String correo,@NotBlank @Size(min=8) String contrasena,@NotBlank String nombre,@NotBlank String apellido,@NotBlank String tipoDocumento,@NotBlank String numeroDocumento,@NotBlank String telefono,@NotBlank String nacionalidad) {}

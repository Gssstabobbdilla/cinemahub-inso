package pe.cinemahub.dto;
import jakarta.validation.constraints.NotBlank;
public record InicioSesionSolicitud(@NotBlank String correo,@NotBlank String contrasena) {}

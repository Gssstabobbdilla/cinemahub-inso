package pe.cinemahub.dto;
import jakarta.validation.constraints.*;
public record UsuarioPersonalSolicitud(@Email @NotBlank String correo,@NotBlank @Size(min=8) String contrasena,@NotBlank String nombre,@NotBlank String apellido,@NotBlank @Pattern(regexp="TAQUILLERO|ADMINISTRADOR|DULCERO") String rol) {}

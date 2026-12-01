package pe.cinemahub.dto;
import jakarta.validation.constraints.*;
public record RestablecerContrasenaSolicitud(@NotBlank String token, @NotBlank @Size(min=8) String nuevaContrasena) {}

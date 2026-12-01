package pe.cinemahub.dto;
import jakarta.validation.constraints.*;
public record RecuperarContrasenaSolicitud(@Email @NotBlank String correo) {}

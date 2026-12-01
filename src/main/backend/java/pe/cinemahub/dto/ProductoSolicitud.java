package pe.cinemahub.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record ProductoSolicitud(@NotBlank String nombre,@NotBlank String categoria,@NotNull @Positive BigDecimal precio,@PositiveOrZero int stock) {}

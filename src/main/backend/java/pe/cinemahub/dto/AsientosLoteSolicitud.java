package pe.cinemahub.dto;
import jakarta.validation.constraints.*;
import java.util.List;
public record AsientosLoteSolicitud(
    @NotEmpty List<@NotBlank String> filas,
    @Min(1) @Max(50) int asientosPorFila,
    @NotBlank String tipo
) {}

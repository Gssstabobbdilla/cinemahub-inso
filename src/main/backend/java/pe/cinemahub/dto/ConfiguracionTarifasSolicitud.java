package pe.cinemahub.dto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
public record ConfiguracionTarifasSolicitud(@NotNull @Size(min=4,max=4) List<@Valid TarifaSolicitud> tarifas) {}

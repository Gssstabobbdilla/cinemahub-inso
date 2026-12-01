package pe.cinemahub.dto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
public record ActualizarCarritoDulceriaSolicitud(@NotEmpty List<@Valid ItemPedidoSolicitud> items) {}

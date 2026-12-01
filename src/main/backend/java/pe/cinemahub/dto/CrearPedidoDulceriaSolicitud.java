package pe.cinemahub.dto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
public record CrearPedidoDulceriaSolicitud(@NotNull Long idCliente,@NotEmpty List<@Valid ItemPedidoSolicitud> items) {}

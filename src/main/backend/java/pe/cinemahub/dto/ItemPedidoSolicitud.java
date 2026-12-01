package pe.cinemahub.dto;
import jakarta.validation.constraints.*;
public record ItemPedidoSolicitud(@NotNull Long idProducto,@Positive int cantidad) {}

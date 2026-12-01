package pe.cinemahub.dto;
import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import java.util.List;
public record CompraEntradasSolicitud(
    @NotNull Long idCliente,
    @NotNull Long idFuncion,
    @NotEmpty List<@Valid EntradaCompraSolicitud> entradas,
    @NotBlank String metodoPago,
    @NotBlank String tokenReserva,
    String tipoComprobante,
    String ruc,
    String razonSocial
) {}

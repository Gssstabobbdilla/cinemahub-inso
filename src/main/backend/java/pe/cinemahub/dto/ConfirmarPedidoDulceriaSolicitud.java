package pe.cinemahub.dto;
import jakarta.validation.constraints.NotBlank;
public record ConfirmarPedidoDulceriaSolicitud(
    @NotBlank String metodoPago,
    String tipoComprobante,
    String ruc,
    String razonSocial
) {}

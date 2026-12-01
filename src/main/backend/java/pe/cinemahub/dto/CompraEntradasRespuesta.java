package pe.cinemahub.dto;
import java.math.BigDecimal;
import java.util.List;
public record CompraEntradasRespuesta(
    Long idComprobante,
    String tipoComprobante,
    String serie,
    String numero,
    BigDecimal subtotal,
    BigDecimal descuento,
    BigDecimal montoTotal,
    PagoVentaRespuesta pago,
    List<EntradaEmitidaRespuesta> entradas,
    String ruc,
    String razonSocial
) {}

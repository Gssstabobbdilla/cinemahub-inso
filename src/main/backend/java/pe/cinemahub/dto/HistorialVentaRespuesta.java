package pe.cinemahub.dto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
public record HistorialVentaRespuesta(Long idComprobante,String tipoComprobante,String serie,String numero,String canal,LocalDateTime fechaEmision,BigDecimal subtotal,BigDecimal descuento,BigDecimal montoTotal,String estado,PagoVentaRespuesta pago,List<HistorialEntradaRespuesta> entradas,List<HistorialProductoRespuesta> productos,HistorialPedidoRespuesta pedidoDulceria) {}

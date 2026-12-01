package pe.cinemahub.dto;
import java.math.BigDecimal;
public record HistorialProductoRespuesta(Long idProducto,String nombre,int cantidad,BigDecimal precioUnitario,BigDecimal subtotal) {}

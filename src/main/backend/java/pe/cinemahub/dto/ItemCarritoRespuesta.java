package pe.cinemahub.dto;
import java.math.BigDecimal;
public record ItemCarritoRespuesta(Long idProducto,String nombre,int cantidad,BigDecimal precioUnitario,BigDecimal subtotal,int stockActual) {}

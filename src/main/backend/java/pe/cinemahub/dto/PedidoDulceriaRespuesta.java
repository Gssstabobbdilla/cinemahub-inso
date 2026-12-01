package pe.cinemahub.dto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
public record PedidoDulceriaRespuesta(Long idPedido,String estado,BigDecimal total,LocalDateTime fechaCreacion,Long idComprobante,List<ItemCarritoRespuesta> items) {}

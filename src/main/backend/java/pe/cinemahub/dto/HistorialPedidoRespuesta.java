package pe.cinemahub.dto;
import java.time.LocalDateTime;
public record HistorialPedidoRespuesta(Long idPedido,String estado,LocalDateTime fechaEntrega) {}

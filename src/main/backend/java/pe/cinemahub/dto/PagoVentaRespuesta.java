package pe.cinemahub.dto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public record PagoVentaRespuesta(Long idPago,String metodo,String estado,BigDecimal monto,LocalDateTime fechaPago,String referenciaExterna) {}

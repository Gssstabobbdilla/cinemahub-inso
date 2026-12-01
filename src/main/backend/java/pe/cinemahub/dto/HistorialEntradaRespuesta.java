package pe.cinemahub.dto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public record HistorialEntradaRespuesta(Long idEntrada,String codigoQr,Long idFuncion,String pelicula,LocalDateTime fechaFuncion,String sala,String fila,Integer numero,String categoriaTarifa,BigDecimal precio,String estado) {}

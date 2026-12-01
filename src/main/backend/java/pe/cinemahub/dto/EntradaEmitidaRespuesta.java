package pe.cinemahub.dto;
import java.math.BigDecimal;
public record EntradaEmitidaRespuesta(Long idEntrada,String codigoQr,Long idAsiento,String fila,Integer numero,String categoriaTarifa,BigDecimal precio) {}

package pe.cinemahub.dto;
import java.math.BigDecimal;
public record TarifaRespuesta(Long idTarifa,Long idFuncion,String categoria,BigDecimal precio) {}

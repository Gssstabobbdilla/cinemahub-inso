package pe.cinemahub.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record TarifaSolicitud(@NotBlank @Pattern(regexp="NINO|ADULTO|ADULTO_MAYOR|CONADIS") String categoria,@NotNull @Positive BigDecimal precio) {}

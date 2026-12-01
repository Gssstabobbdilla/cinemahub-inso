package pe.cinemahub.dto;
import jakarta.validation.constraints.*;
public record EntradaCompraSolicitud(@NotNull Long idAsiento,@NotBlank @Pattern(regexp="NINO|ADULTO|ADULTO_MAYOR|CONADIS") String categoriaTarifa) {}

package pe.cinemahub.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
public record FuncionSolicitud(@NotNull Long idPelicula,@NotNull Long idSala,@NotNull @Future LocalDateTime inicio,@NotBlank String formato) {}

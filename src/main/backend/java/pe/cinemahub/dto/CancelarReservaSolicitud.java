package pe.cinemahub.dto;
import jakarta.validation.constraints.NotBlank;
public record CancelarReservaSolicitud(@NotBlank String tokenReserva) {}

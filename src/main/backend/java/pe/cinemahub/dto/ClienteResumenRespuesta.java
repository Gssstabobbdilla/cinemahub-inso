package pe.cinemahub.dto;
public record ClienteResumenRespuesta(
    Long idCliente,
    Long idUsuario,
    String correo,
    String nombre,
    String apellido,
    String tipoDocumento,
    String numeroDocumento,
    String telefono,
    String nacionalidad
) {}

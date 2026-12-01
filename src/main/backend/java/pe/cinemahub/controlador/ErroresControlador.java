package pe.cinemahub.controlador;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestControllerAdvice
public class ErroresControlador {
    @ExceptionHandler(IllegalArgumentException.class) ResponseEntity<?> solicitudInvalida(IllegalArgumentException e){return ResponseEntity.badRequest().body(Map.of("error",e.getMessage()));}
    @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<?> validacion(MethodArgumentNotValidException e){return ResponseEntity.badRequest().body(Map.of("error","Solicitud inválida","detalles",e.getBindingResult().getFieldErrors().stream().map(x->x.getField()+": "+x.getDefaultMessage()).toList()));}
    @ExceptionHandler(org.springframework.security.core.AuthenticationException.class) ResponseEntity<?> noAutorizado(Exception e){return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error","Credenciales incorrectas o cuenta inactiva"));}
    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class) ResponseEntity<?> accesoDenegado(Exception e){return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error",e.getMessage()));}
    @ExceptionHandler({org.springframework.dao.OptimisticLockingFailureException.class,org.springframework.dao.DataIntegrityViolationException.class}) ResponseEntity<?> conflicto(Exception e){return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error","El registro cambió o entra en conflicto con otra operación; actualiza los datos y vuelve a intentar"));}
    @ExceptionHandler(pe.cinemahub.servicio.StockInsuficienteException.class) ResponseEntity<?> stockInsuficiente(pe.cinemahub.servicio.StockInsuficienteException e){return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error",e.getMessage(),"idProducto",e.idProducto,"producto",e.producto,"cantidadSolicitada",e.cantidadSolicitada,"cantidadDisponible",e.cantidadDisponible));}
}

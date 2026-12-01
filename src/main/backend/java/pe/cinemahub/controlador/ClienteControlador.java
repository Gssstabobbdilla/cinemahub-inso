package pe.cinemahub.controlador;
import pe.cinemahub.dto.ClienteResumenRespuesta;
import pe.cinemahub.dto.RegistroClienteTaquillaSolicitud;
import pe.cinemahub.model.Cliente;
import pe.cinemahub.repositorio.*;
import pe.cinemahub.servicio.AutenticacionServicio;
import pe.cinemahub.servicio.HistorialServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/clientes")
public class ClienteControlador {
    private final ClienteRepositorio clientes;private final HistorialServicio historial;private final AutenticacionServicio autenticacion;
    public ClienteControlador(ClienteRepositorio c,HistorialServicio h,AutenticacionServicio a){clientes=c;historial=h;autenticacion=a;}
    @GetMapping("/buscar")
    @PreAuthorize("hasAnyRole('TAQUILLERO','DULCERO','ADMINISTRADOR')")
    public List<ClienteResumenRespuesta> buscar(@RequestParam String q){
        String termino = q == null ? "" : q.trim();
        if (termino.isEmpty()) throw new IllegalArgumentException("Ingresa un documento, nombre, apellido o correo para buscar");
        return clientes.findByNumeroDocumentoContainingIgnoreCaseOrUsuarioNombreContainingIgnoreCaseOrUsuarioApellidoContainingIgnoreCaseOrUsuarioCorreoContainingIgnoreCase(
                termino, termino, termino, termino)
            .stream().map(this::aResumen).toList();
    }
    @PostMapping("/taquilla")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('TAQUILLERO','ADMINISTRADOR')")
    public ClienteResumenRespuesta registrarEnTaquilla(@Valid @RequestBody RegistroClienteTaquillaSolicitud r){
        return aResumen(autenticacion.registrarDesdeTaquilla(r));
    }
    @GetMapping("/{id}/historial") public Object historial(@PathVariable Long id,Authentication auth){var c=clientes.findById(id).orElseThrow(()->new IllegalArgumentException("Cliente no encontrado"));if(!c.usuario.correo.equalsIgnoreCase(auth.getName())&&auth.getAuthorities().stream().noneMatch(a->a.getAuthority().equals("ROLE_ADMINISTRADOR")))throw new AccessDeniedException("No puede consultar el historial de otro cliente");return historial.consultar(id);}
    private ClienteResumenRespuesta aResumen(Cliente c){
        return new ClienteResumenRespuesta(c.idCliente,c.usuario.idUsuario,c.usuario.correo,c.usuario.nombre,c.usuario.apellido,c.tipoDocumento,c.numeroDocumento,c.telefono,c.nacionalidad);
    }
}

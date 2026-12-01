package pe.cinemahub.controlador;
import pe.cinemahub.repositorio.*;
import pe.cinemahub.servicio.HistorialServicio;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/clientes")
public class ClienteControlador {
    private final ClienteRepositorio clientes;private final HistorialServicio historial;
    public ClienteControlador(ClienteRepositorio c,HistorialServicio h){clientes=c;historial=h;}
    @GetMapping("/{id}/historial") public Object historial(@PathVariable Long id,Authentication auth){var c=clientes.findById(id).orElseThrow(()->new IllegalArgumentException("Cliente no encontrado"));if(!c.usuario.correo.equalsIgnoreCase(auth.getName())&&auth.getAuthorities().stream().noneMatch(a->a.getAuthority().equals("ROLE_ADMINISTRADOR")))throw new AccessDeniedException("No puede consultar el historial de otro cliente");return historial.consultar(id);}
}

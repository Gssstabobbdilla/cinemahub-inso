package pe.cinemahub.controlador;
import pe.cinemahub.dto.*;
import pe.cinemahub.servicio.VentaServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import org.springframework.security.core.Authentication;
@RestController @RequestMapping("/api/ventas")
public class VentaControlador {
    private final VentaServicio ventas;public VentaControlador(VentaServicio v){ventas=v;}
    @PostMapping("/entradas") @ResponseStatus(HttpStatus.CREATED) public CompraEntradasRespuesta comprarEntradas(@Valid @RequestBody CompraEntradasSolicitud r,Authentication auth){return ventas.comprarEntradas(r,auth.getName());}
    @PostMapping("/dulceria/pedidos") @ResponseStatus(HttpStatus.CREATED) public PedidoDulceriaRespuesta crearCarrito(@Valid @RequestBody CrearPedidoDulceriaSolicitud r,Authentication auth){return ventas.crearCarrito(r,auth.getName());}
    @GetMapping("/dulceria/pedidos/{idPedido}") public PedidoDulceriaRespuesta consultarCarrito(@PathVariable Long idPedido,Authentication auth){return ventas.consultarCarrito(idPedido,auth.getName());}
    @PutMapping("/dulceria/pedidos/{idPedido}/items") public PedidoDulceriaRespuesta actualizarCarrito(@PathVariable Long idPedido,@Valid @RequestBody ActualizarCarritoDulceriaSolicitud r,Authentication auth){return ventas.actualizarCarrito(idPedido,r,auth.getName());}
    @PostMapping("/dulceria/pedidos/{idPedido}/confirmar") @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> confirmarCarrito(@PathVariable Long idPedido,@Valid @RequestBody ConfirmarPedidoDulceriaSolicitud r,Authentication auth){return ventas.confirmarCarrito(idPedido,r,auth.getName());}
    @DeleteMapping("/dulceria/pedidos/{idPedido}") public PedidoDulceriaRespuesta cancelarCarrito(@PathVariable Long idPedido,Authentication auth){return ventas.cancelarCarrito(idPedido,auth.getName());}
    @PostMapping("/funciones/{idFuncion}/reservas") public Map<String,Object> reservar(@PathVariable Long idFuncion,@RequestBody java.util.List<Long> idsAsientos){return ventas.reservarAsientos(idFuncion,idsAsientos);}
    @PostMapping("/funciones/{idFuncion}/reservas/cancelar") public Map<String,Object> cancelarReserva(@PathVariable Long idFuncion,@Valid @RequestBody CancelarReservaSolicitud r){return ventas.cancelarReserva(idFuncion,r.tokenReserva());}
}

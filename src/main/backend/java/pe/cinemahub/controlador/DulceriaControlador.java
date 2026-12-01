package pe.cinemahub.controlador;
import pe.cinemahub.repositorio.*;
import pe.cinemahub.model.PedidoDulceria;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.Map;
@RestController @RequestMapping("/api/dulceria") @PreAuthorize("hasAnyRole('DULCERO','ADMINISTRADOR')")
public class DulceriaControlador {
    private final PedidoDulceriaRepositorio pedidos;private final DetalleComprobanteRepositorio detalles;
    public DulceriaControlador(PedidoDulceriaRepositorio p,DetalleComprobanteRepositorio d){pedidos=p;detalles=d;}
    @GetMapping("/pedidos") public Object pendientes(@RequestParam(required=false,defaultValue="PENDIENTE") String estado){return pedidos.findByEstado(estado).stream().map(p->Map.of("pedido",p,"productos",detalles.findByComprobanteIdComprobante(p.comprobante.idComprobante))).toList();}
    @PatchMapping("/pedidos/{id}/preparar") public PedidoDulceria preparar(@PathVariable Long id){var p=pedidos.findById(id).orElseThrow(()->new IllegalArgumentException("Pedido no encontrado"));if(!"PENDIENTE".equals(p.estado))throw new IllegalArgumentException("El pedido no está pendiente");p.estado="EN_PREPARACION";return pedidos.save(p);}
    @PatchMapping("/pedidos/{id}/entregar") public PedidoDulceria entregar(@PathVariable Long id){var p=pedidos.findById(id).orElseThrow(()->new IllegalArgumentException("Pedido no encontrado"));if(!"PENDIENTE".equals(p.estado)&&!"EN_PREPARACION".equals(p.estado))throw new IllegalArgumentException("El pedido no puede entregarse");p.estado="ENTREGADO";p.fechaEntrega=LocalDateTime.now();return pedidos.save(p);}
    @PatchMapping("/pedidos/{id}/falta-stock") public PedidoDulceria reportarFaltaStock(@PathVariable Long id,@RequestBody(required=false) Map<String,String> cuerpo){
        var p=pedidos.findById(id).orElseThrow(()->new IllegalArgumentException("Pedido no encontrado"));
        if(!"PENDIENTE".equals(p.estado)&&!"EN_PREPARACION".equals(p.estado)){
            throw new IllegalArgumentException("Solo se puede reportar falta de stock en pedidos pendientes o en preparación");
        }
        String motivo=(cuerpo!=null&&cuerpo.get("motivo")!=null&&!cuerpo.get("motivo").isBlank())
            ? cuerpo.get("motivo").trim() : "Falta de stock reportada por dulcería";
        p.estado="FALTA_STOCK";
        p.observacion=motivo;
        return pedidos.save(p);
    }
}

package pe.cinemahub.controlador;
import pe.cinemahub.repositorio.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.Map;
@RestController @RequestMapping("/api/reportes") @PreAuthorize("hasRole('ADMINISTRADOR')")
public class ReportesControlador {
    private final ComprobanteRepositorio comprobantes;private final ProductoRepositorio productos;
    public ReportesControlador(ComprobanteRepositorio c,ProductoRepositorio p){comprobantes=c;productos=p;}
    @GetMapping public Map<String,Object> resumen(){var emitidos=comprobantes.findAll().stream().filter(c->"EMITIDO".equals(c.estado)).toList();var ventas=emitidos.stream().map(c->c.montoTotal).reduce(BigDecimal.ZERO,BigDecimal::add);var inventario=productos.findAll().stream().map(p->Map.of("idProducto",p.idProducto,"nombre",p.nombre,"stock",p.stock,"precio",p.precio,"estado",p.estado)).toList();return Map.of("cantidadComprobantes",emitidos.size(),"montoVentas",ventas,"inventario",inventario);}
}

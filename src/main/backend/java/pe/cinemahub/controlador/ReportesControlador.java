package pe.cinemahub.controlador;
import pe.cinemahub.model.Comprobante;
import pe.cinemahub.repositorio.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController @RequestMapping("/api/reportes") @PreAuthorize("hasRole('ADMINISTRADOR')")
public class ReportesControlador {
    private final ComprobanteRepositorio comprobantes;private final ProductoRepositorio productos;
    public ReportesControlador(ComprobanteRepositorio c,ProductoRepositorio p){comprobantes=c;productos=p;}

    @GetMapping
    public Map<String,Object> resumen(
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required=false) String canal,
            @RequestParam(required=false) String tipoComprobante){
        var emitidos=filtrarEmitidos(desde,hasta,canal,tipoComprobante);
        var ventas=emitidos.stream().map(c->c.montoTotal).reduce(BigDecimal.ZERO,BigDecimal::add);
        var inventario=productos.findAll().stream().map(p->Map.of("idProducto",p.idProducto,"nombre",p.nombre,"stock",p.stock,"precio",p.precio,"estado",p.estado)).toList();
        return Map.of("cantidadComprobantes",emitidos.size(),"montoVentas",ventas,"inventario",inventario);
    }

    @GetMapping("/exportar")
    public ResponseEntity<byte[]> exportarCsv(
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required=false) String canal,
            @RequestParam(required=false) String tipoComprobante){
        var emitidos=filtrarEmitidos(desde,hasta,canal,tipoComprobante);
        StringBuilder csv=new StringBuilder("idComprobante,tipo,serie,numero,canal,fechaEmision,subtotal,descuento,montoTotal,ruc,razonSocial\n");
        for(Comprobante c:emitidos){
            csv.append(c.idComprobante).append(',')
               .append(escaparCsv(c.tipo)).append(',')
               .append(escaparCsv(c.serie)).append(',')
               .append(escaparCsv(c.numero)).append(',')
               .append(escaparCsv(c.canal)).append(',')
               .append(c.fechaEmision).append(',')
               .append(c.subtotal).append(',')
               .append(c.descuento).append(',')
               .append(c.montoTotal).append(',')
               .append(escaparCsv(c.ruc)).append(',')
               .append(escaparCsv(c.razonSocial)).append('\n');
        }
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\"reporte-ventas.csv\"")
            .contentType(new MediaType("text","csv",StandardCharsets.UTF_8))
            .body(csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    private List<Comprobante> filtrarEmitidos(LocalDate desde,LocalDate hasta,String canal,String tipoComprobante){
        return comprobantes.findAll().stream()
            .filter(c->"EMITIDO".equals(c.estado))
            .filter(c->desde==null||!c.fechaEmision.isBefore(desde.atStartOfDay()))
            .filter(c->hasta==null||!c.fechaEmision.isAfter(hasta.atTime(LocalTime.MAX)))
            .filter(c->canal==null||canal.isBlank()||canal.trim().equalsIgnoreCase(c.canal))
            .filter(c->tipoComprobante==null||tipoComprobante.isBlank()||tipoComprobante.trim().equalsIgnoreCase(c.tipo))
            .toList();
    }

    private String escaparCsv(String valor){
        if(valor==null)return "";
        if(valor.contains(",")||valor.contains("\"")||valor.contains("\n")){
            return "\""+valor.replace("\"","\"\"")+"\"";
        }
        return valor;
    }
}

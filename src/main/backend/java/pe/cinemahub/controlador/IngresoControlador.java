package pe.cinemahub.controlador;
import pe.cinemahub.repositorio.EntradaRepositorio;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api/ingresos")
public class IngresoControlador {
    private final EntradaRepositorio entradas;public IngresoControlador(EntradaRepositorio e){entradas=e;}
    @PostMapping("/validar/{codigoQr}") @PreAuthorize("hasAnyRole('TAQUILLERO','ADMINISTRADOR')")
    public Map<String,Object> validar(@PathVariable String codigoQr){var e=entradas.findByCodigoQr(codigoQr).orElseThrow(()->new IllegalArgumentException("Código QR inválido"));if(!"EMITIDA".equals(e.estado))throw new IllegalArgumentException("Entrada ya utilizada o anulada");e.estado="UTILIZADA";entradas.save(e);return Map.of("valida",true,"entrada",e);}
}

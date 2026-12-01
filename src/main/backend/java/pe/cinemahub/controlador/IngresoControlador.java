package pe.cinemahub.controlador;
import pe.cinemahub.model.Entrada;
import pe.cinemahub.repositorio.EntradaRepositorio;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.Map;
@RestController @RequestMapping("/api/ingresos")
public class IngresoControlador {
    private static final int MINUTOS_ANTICIPACION_INGRESO = 60;
    private static final int DURACION_POR_DEFECTO = 120;
    private final EntradaRepositorio entradas;
    public IngresoControlador(EntradaRepositorio e){entradas=e;}

    @PostMapping("/validar/{codigoQr}") @PreAuthorize("hasAnyRole('TAQUILLERO','ADMINISTRADOR')")
    public Map<String,Object> validar(@PathVariable String codigoQr,@RequestParam(required=false) Long idFuncion){
        Entrada e=entradas.findByCodigoQr(codigoQr).orElseThrow(()->new IllegalArgumentException("Código QR inválido"));
        if(!"EMITIDA".equals(e.estado))throw new IllegalArgumentException("Entrada ya utilizada o anulada");
        if(idFuncion!=null&&!idFuncion.equals(e.funcion.idFuncion)){
            throw new IllegalArgumentException("La entrada no corresponde a la función seleccionada");
        }
        if(!"PROGRAMADA".equals(e.funcion.estado)){
            throw new IllegalArgumentException("La función no está vigente");
        }
        LocalDateTime ahora=LocalDateTime.now();
        int duracion=(e.funcion.pelicula!=null&&e.funcion.pelicula.duracion!=null&&e.funcion.pelicula.duracion>0)
            ? e.funcion.pelicula.duracion : DURACION_POR_DEFECTO;
        if(ahora.isBefore(e.funcion.inicio.minusMinutes(MINUTOS_ANTICIPACION_INGRESO))){
            throw new IllegalArgumentException("Aún no inicia el horario de ingreso para esta función");
        }
        if(ahora.isAfter(e.funcion.inicio.plusMinutes(duracion))){
            throw new IllegalArgumentException("El horario de la función ya finalizó");
        }
        e.estado="UTILIZADA";
        e.fechaIngreso=ahora;
        entradas.save(e);
        return Map.of("valida",true,"fechaIngreso",e.fechaIngreso,"entrada",e);
    }
}

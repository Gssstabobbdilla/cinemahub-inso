package pe.cinemahub.controlador;
import pe.cinemahub.model.*;
import pe.cinemahub.repositorio.*;
import pe.cinemahub.servicio.VentaServicio;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
@RestController @RequestMapping("/api")
public class CatalogoControlador {
    private final PeliculaRepositorio peliculas;private final FuncionRepositorio funciones;private final ProductoRepositorio productos;private final SalaRepositorio salas;private final AsientoRepositorio asientos;private final VentaServicio ventas;private final TarifaRepositorio tarifas;
    public CatalogoControlador(PeliculaRepositorio p,FuncionRepositorio f,ProductoRepositorio pr,SalaRepositorio s,AsientoRepositorio a,VentaServicio v,TarifaRepositorio t){peliculas=p;funciones=f;productos=pr;salas=s;asientos=a;ventas=v;tarifas=t;}
    @GetMapping("/peliculas") public List<Pelicula> peliculas(){return peliculas.findByEstado("ACTIVA");}
    @GetMapping("/funciones") public List<Funcion> funciones(){return funciones.findByEstadoAndInicioAfter("PROGRAMADA",LocalDateTime.now());}
    @GetMapping("/funciones/{id}/tarifas") public List<pe.cinemahub.dto.TarifaRespuesta> tarifasFuncion(@PathVariable Long id){funciones.findById(id).orElseThrow(()->new IllegalArgumentException("Función no encontrada"));return tarifas.findByFuncionIdFuncionAndActivaTrueOrderByCategoriaAsc(id).stream().map(t->new pe.cinemahub.dto.TarifaRespuesta(t.idTarifa,id,t.categoria,t.precio)).toList();}
    @GetMapping("/funciones/{id}/asientos") public List<pe.cinemahub.dto.AsientoDisponibleRespuesta> asientosDisponibles(@PathVariable Long id){return ventas.consultarDisponibilidad(id);}
    @GetMapping("/productos") public List<Producto> productos(){return productos.findByEstado("ACTIVO");}
    @GetMapping("/salas") public List<Sala> salas(){return salas.findAll();}
    @GetMapping("/salas/{id}/asientos") public List<Asiento> asientosSala(@PathVariable Long id){return asientos.findBySalaIdSala(id);}
}

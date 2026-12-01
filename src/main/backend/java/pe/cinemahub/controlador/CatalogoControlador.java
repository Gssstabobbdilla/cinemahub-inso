package pe.cinemahub.controlador;
import pe.cinemahub.model.*;
import pe.cinemahub.repositorio.*;
import pe.cinemahub.servicio.VentaServicio;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@RestController @RequestMapping("/api")
public class CatalogoControlador {
    private final PeliculaRepositorio peliculas;private final FuncionRepositorio funciones;private final ProductoRepositorio productos;private final SalaRepositorio salas;private final AsientoRepositorio asientos;private final VentaServicio ventas;private final TarifaRepositorio tarifas;
    public CatalogoControlador(PeliculaRepositorio p,FuncionRepositorio f,ProductoRepositorio pr,SalaRepositorio s,AsientoRepositorio a,VentaServicio v,TarifaRepositorio t){peliculas=p;funciones=f;productos=pr;salas=s;asientos=a;ventas=v;tarifas=t;}
    @GetMapping("/peliculas") public List<Pelicula> peliculas(
            @RequestParam(required=false) String titulo,
            @RequestParam(required=false) String genero,
            @RequestParam(required=false) String clasificacion){
        return peliculas.findByEstado("ACTIVA").stream()
            .filter(p->contieneTexto(p.titulo,titulo))
            .filter(p->contieneTexto(p.genero,genero))
            .filter(p->coincideExacto(p.clasificacion,clasificacion))
            .toList();
    }
    @GetMapping("/funciones") public List<Funcion> funciones(
            @RequestParam(required=false) Long idPelicula,
            @RequestParam(required=false) Long idSala,
            @RequestParam(required=false) String formato,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(required=false) String titulo,
            @RequestParam(required=false) String genero,
            @RequestParam(required=false) String clasificacion){
        return funciones.findByEstadoAndInicioAfter("PROGRAMADA",LocalDateTime.now()).stream()
            .filter(f->idPelicula==null||(f.pelicula!=null&&idPelicula.equals(f.pelicula.idPelicula)))
            .filter(f->idSala==null||(f.sala!=null&&idSala.equals(f.sala.idSala)))
            .filter(f->coincideExacto(f.formato,formato))
            .filter(f->fecha==null||f.inicio.toLocalDate().equals(fecha))
            .filter(f->f.pelicula!=null&&contieneTexto(f.pelicula.titulo,titulo))
            .filter(f->f.pelicula!=null&&contieneTexto(f.pelicula.genero,genero))
            .filter(f->f.pelicula!=null&&coincideExacto(f.pelicula.clasificacion,clasificacion))
            .toList();
    }
    private boolean contieneTexto(String valor,String filtro){
        if(filtro==null||filtro.isBlank())return true;
        return valor!=null&&valor.toLowerCase(Locale.ROOT).contains(filtro.trim().toLowerCase(Locale.ROOT));
    }
    private boolean coincideExacto(String valor,String filtro){
        if(filtro==null||filtro.isBlank())return true;
        return valor!=null&&valor.trim().equalsIgnoreCase(filtro.trim());
    }
    @GetMapping("/funciones/{id}/tarifas") public List<pe.cinemahub.dto.TarifaRespuesta> tarifasFuncion(@PathVariable Long id){funciones.findById(id).orElseThrow(()->new IllegalArgumentException("Función no encontrada"));return tarifas.findByFuncionIdFuncionAndActivaTrueOrderByCategoriaAsc(id).stream().map(t->new pe.cinemahub.dto.TarifaRespuesta(t.idTarifa,id,t.categoria,t.precio)).toList();}
    @GetMapping("/funciones/{id}/asientos") public List<pe.cinemahub.dto.AsientoDisponibleRespuesta> asientosDisponibles(@PathVariable Long id){return ventas.consultarDisponibilidad(id);}
    @GetMapping("/productos") public List<Producto> productos(){return productos.findByEstado("ACTIVO");}
    @GetMapping("/salas") public List<Sala> salas(){return salas.findAll();}
    @GetMapping("/salas/{id}/asientos") public List<Asiento> asientosSala(@PathVariable Long id){return asientos.findBySalaIdSala(id);}
}

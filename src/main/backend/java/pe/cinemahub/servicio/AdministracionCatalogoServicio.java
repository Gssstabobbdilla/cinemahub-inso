package pe.cinemahub.servicio;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.cinemahub.dto.PeliculaSolicitud;
import pe.cinemahub.dto.ProductoSolicitud;
import pe.cinemahub.model.Pelicula;
import pe.cinemahub.model.Producto;
import pe.cinemahub.repositorio.FuncionRepositorio;
import pe.cinemahub.repositorio.PeliculaRepositorio;
import pe.cinemahub.repositorio.ProductoRepositorio;

import java.time.LocalDateTime;

/**
 * Servicio para la gestión administrativa del catálogo de películas y productos.
 */
@Service
public class AdministracionCatalogoServicio {
    private final PeliculaRepositorio peliculas;
    private final ProductoRepositorio productos;
    private final FuncionRepositorio funciones;

    public AdministracionCatalogoServicio(PeliculaRepositorio peliculas, ProductoRepositorio productos, FuncionRepositorio funciones) {
        this.peliculas = peliculas;
        this.productos = productos;
        this.funciones = funciones;
    }

    @Transactional
    public Pelicula crearPelicula(PeliculaSolicitud r) {
        String titulo = r.titulo().trim();
        if (peliculas.existsByTituloIgnoreCase(titulo)) {
            throw new IllegalArgumentException("Ya existe una película registrada con ese título");
        }
        Pelicula p = new Pelicula();
        aplicarDatosPelicula(p, r, titulo);
        return peliculas.save(p);
    }

    @Transactional
    public Pelicula modificarPelicula(Long idPelicula, PeliculaSolicitud r) {
        Pelicula p = peliculas.findById(idPelicula)
            .orElseThrow(() -> new IllegalArgumentException("Película no encontrada"));
        String titulo = r.titulo().trim();
        if (peliculas.existsByTituloIgnoreCaseAndIdPeliculaNot(titulo, idPelicula)) {
            throw new IllegalArgumentException("Ya existe una película registrada con ese título");
        }
        aplicarDatosPelicula(p, r, titulo);
        return peliculas.save(p);
    }

    @Transactional
    public Pelicula desactivarPelicula(Long idPelicula) {
        Pelicula p = peliculas.findById(idPelicula)
            .orElseThrow(() -> new IllegalArgumentException("Película no encontrada"));
        if (funciones.existsByPeliculaIdPeliculaAndEstadoAndInicioAfter(idPelicula, "PROGRAMADA", LocalDateTime.now())) {
            throw new IllegalArgumentException("No se puede desactivar la película porque tiene funciones programadas vigentes");
        }
        p.estado = "INACTIVA";
        return peliculas.save(p);
    }

    @Transactional
    public Producto crearProducto(ProductoSolicitud r) {
        String nombre = r.nombre().trim();
        if (productos.existsByNombreIgnoreCase(nombre)) {
            throw new IllegalArgumentException("Ya existe un producto registrado con ese nombre");
        }
        Producto p = new Producto();
        aplicarDatosProducto(p, r, nombre);
        return productos.save(p);
    }

    @Transactional
    public Producto modificarProducto(Long idProducto, ProductoSolicitud r) {
        Producto p = productos.findById(idProducto)
            .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
        String nombre = r.nombre().trim();
        if (productos.existsByNombreIgnoreCaseAndIdProductoNot(nombre, idProducto)) {
            throw new IllegalArgumentException("Ya existe un producto registrado con ese nombre");
        }
        aplicarDatosProducto(p, r, nombre);
        return productos.save(p);
    }

    @Transactional
    public Producto desactivarProducto(Long idProducto) {
        Producto p = productos.findById(idProducto)
            .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
        p.estado = "INACTIVO";
        return productos.save(p);
    }

    private void aplicarDatosPelicula(Pelicula p, PeliculaSolicitud r, String titulo) {
        p.titulo = titulo;
        p.sinopsis = r.sinopsis();
        p.duracion = r.duracion();
        p.clasificacion = r.clasificacion();
        p.genero = r.genero();
        p.poster = r.poster();
    }

    private void aplicarDatosProducto(Producto p, ProductoSolicitud r, String nombre) {
        p.nombre = nombre;
        p.categoria = r.categoria().trim();
        p.precio = r.precio();
        p.stock = r.stock();
    }
}

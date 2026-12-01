package pe.cinemahub.servicio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.cinemahub.dto.PeliculaSolicitud;
import pe.cinemahub.dto.ProductoSolicitud;
import pe.cinemahub.model.Pelicula;
import pe.cinemahub.model.Producto;
import pe.cinemahub.repositorio.FuncionRepositorio;
import pe.cinemahub.repositorio.PeliculaRepositorio;
import pe.cinemahub.repositorio.ProductoRepositorio;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdministracionCatalogoServicioTest {

    @Mock private PeliculaRepositorio peliculas;
    @Mock private ProductoRepositorio productos;
    @Mock private FuncionRepositorio funciones;
    private AdministracionCatalogoServicio servicio;

    @BeforeEach
    void setUp() {
        servicio = new AdministracionCatalogoServicio(peliculas, productos, funciones);
    }

    @Test
    void crearPeliculaRechazaDuplicadoYGuardaNueva() {
        var req = new PeliculaSolicitud("  Duna 2  ", "Sci-fi", 166, "M14", "Ciencia Ficción", "poster.jpg");
        when(peliculas.existsByTituloIgnoreCase("Duna 2")).thenReturn(false);
        when(peliculas.save(any(Pelicula.class))).thenAnswer(inv -> inv.getArgument(0));

        Pelicula creada = servicio.crearPelicula(req);
        assertEquals("Duna 2", creada.titulo);
        assertEquals("ACTIVA", creada.estado);

        when(peliculas.existsByTituloIgnoreCase("Duna 2")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> servicio.crearPelicula(req));
    }

    @Test
    void modificarPeliculaActualizaOValidaDuplicado() {
        Pelicula existente = new Pelicula();
        existente.idPelicula = 1L;
        existente.titulo = "Duna";
        when(peliculas.findById(1L)).thenReturn(Optional.of(existente));
        when(peliculas.existsByTituloIgnoreCaseAndIdPeliculaNot("Duna: Parte 2", 1L)).thenReturn(false);
        when(peliculas.save(any(Pelicula.class))).thenAnswer(inv -> inv.getArgument(0));

        Pelicula actualizada = servicio.modificarPelicula(1L,
            new PeliculaSolicitud("Duna: Parte 2", "Nueva", 166, "M14", "Sci-Fi", "p2.jpg"));
        assertEquals("Duna: Parte 2", actualizada.titulo);

        when(peliculas.existsByTituloIgnoreCaseAndIdPeliculaNot("Otra", 1L)).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () ->
            servicio.modificarPelicula(1L, new PeliculaSolicitud("Otra", null, 100, null, null, null)));
    }

    @Test
    void desactivarPeliculaRespetaRN16() {
        Pelicula p = new Pelicula();
        p.idPelicula = 5L;
        p.estado = "ACTIVA";
        when(peliculas.findById(5L)).thenReturn(Optional.of(p));

        when(funciones.existsByPeliculaIdPeliculaAndEstadoAndInicioAfter(eq(5L), eq("PROGRAMADA"), any(LocalDateTime.class)))
            .thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> servicio.desactivarPelicula(5L));
        assertEquals("ACTIVA", p.estado);

        when(funciones.existsByPeliculaIdPeliculaAndEstadoAndInicioAfter(eq(5L), eq("PROGRAMADA"), any(LocalDateTime.class)))
            .thenReturn(false);
        when(peliculas.save(any(Pelicula.class))).thenAnswer(inv -> inv.getArgument(0));
        Pelicula desactivada = servicio.desactivarPelicula(5L);
        assertEquals("INACTIVA", desactivada.estado);
    }

    @Test
    void crearModificarYDesactivarProducto() {
        var req = new ProductoSolicitud(" Cancha Grande ", " Snacks ", new BigDecimal("18.50"), 20);
        when(productos.existsByNombreIgnoreCase("Cancha Grande")).thenReturn(false);
        when(productos.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto creado = servicio.crearProducto(req);
        assertEquals("Cancha Grande", creado.nombre);
        assertEquals("Snacks", creado.categoria);
        assertEquals("ACTIVO", creado.estado);

        when(productos.existsByNombreIgnoreCase("Cancha Grande")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> servicio.crearProducto(req));

        creado.idProducto = 10L;
        when(productos.findById(10L)).thenReturn(Optional.of(creado));
        when(productos.existsByNombreIgnoreCaseAndIdProductoNot("Cancha Dulce", 10L)).thenReturn(false);
        Producto mod = servicio.modificarProducto(10L, new ProductoSolicitud("Cancha Dulce", "Snacks", new BigDecimal("20.00"), 15));
        assertEquals("Cancha Dulce", mod.nombre);
        assertEquals(15, mod.stock);

        Producto inactivo = servicio.desactivarProducto(10L);
        assertEquals("INACTIVO", inactivo.estado);
    }
}

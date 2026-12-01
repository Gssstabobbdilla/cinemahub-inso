package pe.cinemahub.controlador;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.cinemahub.configuracion.SeguridadConfiguracion;
import pe.cinemahub.model.Funcion;
import pe.cinemahub.model.Pelicula;
import pe.cinemahub.model.Sala;
import pe.cinemahub.repositorio.*;
import pe.cinemahub.servicio.VentaServicio;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CatalogoControlador.class)
@Import({SeguridadConfiguracion.class, ErroresControlador.class})
class CatalogoControladorTest {

    @Autowired private MockMvc mvc;
    @MockitoBean private PeliculaRepositorio peliculas;
    @MockitoBean private FuncionRepositorio funciones;
    @MockitoBean private ProductoRepositorio productos;
    @MockitoBean private SalaRepositorio salas;
    @MockitoBean private AsientoRepositorio asientos;
    @MockitoBean private VentaServicio ventas;
    @MockitoBean private TarifaRepositorio tarifas;

    @Test
    void filtrarPeliculasYFuncionesPorParametros() throws Exception {
        Pelicula p1 = new Pelicula();
        p1.idPelicula = 1L;
        p1.titulo = "Duna 2";
        p1.genero = "Ciencia ficción";
        p1.clasificacion = "+14";

        Pelicula p2 = new Pelicula();
        p2.idPelicula = 2L;
        p2.titulo = "Toy Story";
        p2.genero = "Animación";
        p2.clasificacion = "APT";

        when(peliculas.findByEstado("ACTIVA")).thenReturn(List.of(p1, p2));

        mvc.perform(get("/api/peliculas").param("titulo", "duna").param("clasificacion", "+14"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].titulo").value("Duna 2"));

        Sala s1 = new Sala();
        s1.idSala = 1L;
        Funcion f1 = new Funcion();
        f1.idFuncion = 10L;
        f1.pelicula = p1;
        f1.sala = s1;
        f1.formato = "3D";
        f1.tarifaBase = new BigDecimal("16.00");
        f1.inicio = LocalDateTime.now().plusDays(1).withHour(18).withMinute(0);

        Funcion f2 = new Funcion();
        f2.idFuncion = 11L;
        f2.pelicula = p2;
        f2.sala = s1;
        f2.formato = "2D";
        f2.tarifaBase = new BigDecimal("16.00");
        f2.inicio = LocalDateTime.now().plusDays(2).withHour(16).withMinute(0);

        when(funciones.findByEstadoAndInicioAfter(eq("PROGRAMADA"), any(LocalDateTime.class)))
            .thenReturn(List.of(f1, f2));

        String fechaF1 = f1.inicio.toLocalDate().toString();
        mvc.perform(get("/api/funciones")
                .param("formato", "3D")
                .param("fecha", fechaF1)
                .param("genero", "ciencia"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].idFuncion").value(10));
    }
}

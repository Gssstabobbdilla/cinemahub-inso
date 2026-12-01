package pe.cinemahub.servicio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.cinemahub.dto.AsientosLoteSolicitud;
import pe.cinemahub.dto.FuncionSolicitud;
import pe.cinemahub.model.*;
import pe.cinemahub.repositorio.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdministracionFuncionServicioTest {

    @Mock private PeliculaRepositorio peliculas;
    @Mock private SalaRepositorio salas;
    @Mock private AsientoRepositorio asientos;
    @Mock private FuncionRepositorio funciones;
    @Mock private FuncionAsientoRepositorio funcionAsientos;
    @Mock private TarifaRepositorio tarifas;
    private AdministracionFuncionServicio servicio;

    @BeforeEach
    void setUp() {
        servicio = new AdministracionFuncionServicio(peliculas, salas, asientos, funciones, funcionAsientos, tarifas);
    }

    @Test
    void programarFuncionRespetaMargen30MinutosRN17() {
        Pelicula p = new Pelicula();
        p.idPelicula = 1L;
        p.duracion = 120;
        p.estado = "ACTIVA";

        Sala s = new Sala();
        s.idSala = 1L;
        s.capacidad = 50;
        s.formatoSoportado = "2D, 3D";
        s.estado = "ACTIVA";

        Funcion existente = new Funcion();
        existente.idFuncion = 99L;
        existente.pelicula = p;
        existente.sala = s;
        existente.inicio = LocalDateTime.of(2026, 12, 10, 14, 0);
        existente.estado = "PROGRAMADA";

        when(peliculas.findById(1L)).thenReturn(Optional.of(p));
        when(salas.findById(1L)).thenReturn(Optional.of(s));
        when(funciones.findBySalaIdSalaAndEstado(1L, "PROGRAMADA")).thenReturn(List.of(existente));

        // Termina 16:00 + 30 min = 16:30 -> 16:29 debe fallar
        assertThrows(IllegalArgumentException.class, () ->
            servicio.programarFuncion(new FuncionSolicitud(1L, 1L, LocalDateTime.of(2026, 12, 10, 16, 29), "2D")));

        // Nueva que empieza 12:00 con 120 min + 30 min = 14:30 -> choca con 14:00
        assertThrows(IllegalArgumentException.class, () ->
            servicio.programarFuncion(new FuncionSolicitud(1L, 1L, LocalDateTime.of(2026, 12, 10, 12, 0), "2D")));

        // 16:30 exacto debe permitirse
        when(funciones.save(any(Funcion.class))).thenAnswer(inv -> {
            Funcion f = inv.getArgument(0);
            f.idFuncion = 100L;
            return f;
        });
        when(asientos.findBySalaIdSala(1L)).thenReturn(List.of(new Asiento()));
        Funcion creada = servicio.programarFuncion(new FuncionSolicitud(1L, 1L, LocalDateTime.of(2026, 12, 10, 16, 30), "3D"));
        assertEquals(100L, creada.idFuncion);
        verify(tarifas).saveAll(anyList());
        verify(funcionAsientos).saveAll(anyList());
    }

    @Test
    void crearAsientosEnLoteValidaCapacidadYGeneraMasivamente() {
        Sala s = new Sala();
        s.idSala = 2L;
        s.capacidad = 10;
        when(salas.findById(2L)).thenReturn(Optional.of(s));
        when(asientos.findBySalaIdSala(2L)).thenReturn(List.of());
        when(asientos.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        List<Asiento> creados = servicio.crearAsientosEnLote(2L, new AsientosLoteSolicitud(List.of("A", "B"), 4, "GENERAL"));
        assertEquals(8, creados.size());
        assertEquals("A", creados.get(0).fila);
        assertEquals(1, creados.get(0).numero);

        assertThrows(IllegalArgumentException.class, () ->
            servicio.crearAsientosEnLote(2L, new AsientosLoteSolicitud(List.of("A", "B", "C"), 4, "GENERAL")));
    }
}

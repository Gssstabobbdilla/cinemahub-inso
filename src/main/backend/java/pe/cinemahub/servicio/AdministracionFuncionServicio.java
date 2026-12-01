package pe.cinemahub.servicio;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.cinemahub.dto.AsientosLoteSolicitud;
import pe.cinemahub.dto.FuncionSolicitud;
import pe.cinemahub.model.*;
import pe.cinemahub.repositorio.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Servicio para la programación de funciones (RN-17) y generación de asientos en lote.
 */
@Service
public class AdministracionFuncionServicio {
    private static final int MARGEN_LIMPIEZA_MINUTOS = 30;
    private static final int DURACION_POR_DEFECTO_MINUTOS = 120;

    private final PeliculaRepositorio peliculas;
    private final SalaRepositorio salas;
    private final AsientoRepositorio asientos;
    private final FuncionRepositorio funciones;
    private final FuncionAsientoRepositorio funcionAsientos;
    private final TarifaRepositorio tarifas;

    public AdministracionFuncionServicio(
            PeliculaRepositorio peliculas,
            SalaRepositorio salas,
            AsientoRepositorio asientos,
            FuncionRepositorio funciones,
            FuncionAsientoRepositorio funcionAsientos,
            TarifaRepositorio tarifas) {
        this.peliculas = peliculas;
        this.salas = salas;
        this.asientos = asientos;
        this.funciones = funciones;
        this.funcionAsientos = funcionAsientos;
        this.tarifas = tarifas;
    }

    @Transactional
    public Funcion programarFuncion(FuncionSolicitud r) {
        Pelicula p = peliculas.findById(r.idPelicula())
            .orElseThrow(() -> new IllegalArgumentException("Película no encontrada"));
        if (!"ACTIVA".equals(p.estado)) {
            throw new IllegalArgumentException("La película no está activa");
        }
        Sala s = salas.findById(r.idSala())
            .orElseThrow(() -> new IllegalArgumentException("Sala no encontrada"));
        if (!"ACTIVA".equals(s.estado)) {
            throw new IllegalArgumentException("La sala no está activa");
        }
        String formato = r.formato().trim();
        if (s.formatoSoportado != null && !s.formatoSoportado.isBlank()) {
            boolean soporta = Arrays.stream(s.formatoSoportado.split(","))
                .map(String::trim)
                .anyMatch(f -> f.equalsIgnoreCase(formato));
            if (!soporta) {
                throw new IllegalArgumentException("La sala no soporta el formato " + formato);
            }
        }

        validarCrucesHorario(s.idSala, r.inicio(), duracionEfectiva(p));

        Funcion f = new Funcion();
        f.pelicula = p;
        f.sala = s;
        f.inicio = r.inicio();
        f.formato = formato;
        f.tarifaBase = TarifasPredeterminadas.PRECIOS.get("ADULTO");
        f = funciones.save(f);

        List<Tarifa> nuevasTarifas = new ArrayList<>();
        for (var precio : TarifasPredeterminadas.PRECIOS.entrySet()) {
            Tarifa tarifa = new Tarifa();
            tarifa.funcion = f;
            tarifa.categoria = precio.getKey();
            tarifa.precio = precio.getValue();
            nuevasTarifas.add(tarifa);
        }
        tarifas.saveAll(nuevasTarifas);

        List<Asiento> butacas = asientos.findBySalaIdSala(s.idSala);
        List<FuncionAsiento> nuevasButacas = new ArrayList<>(butacas.size());
        for (Asiento a : butacas) {
            FuncionAsiento fa = new FuncionAsiento();
            fa.funcion = f;
            fa.asiento = a;
            nuevasButacas.add(fa);
        }
        funcionAsientos.saveAll(nuevasButacas);
        return f;
    }

    @Transactional
    public List<Asiento> crearAsientosEnLote(Long idSala, AsientosLoteSolicitud r) {
        Sala s = salas.findById(idSala)
            .orElseThrow(() -> new IllegalArgumentException("Sala no encontrada"));
        List<Asiento> existentes = asientos.findBySalaIdSala(idSala);
        int cantidadNueva = r.filas().size() * r.asientosPorFila();
        if (existentes.size() + cantidadNueva > s.capacidad) {
            throw new IllegalArgumentException("La cantidad de asientos supera la capacidad de la sala (" + s.capacidad + ")");
        }

        List<Asiento> lote = new ArrayList<>(cantidadNueva);
        String tipo = r.tipo().trim();
        for (String filaRaw : r.filas()) {
            String fila = filaRaw.trim().toUpperCase();
            for (int num = 1; num <= r.asientosPorFila(); num++) {
                final int numeroAsiento = num;
                boolean yaExiste = existentes.stream()
                    .anyMatch(a -> a.fila.equalsIgnoreCase(fila) && a.numero == numeroAsiento);
                if (yaExiste) {
                    throw new IllegalArgumentException("Ya existe el asiento " + fila + num + " en la sala");
                }
                Asiento a = new Asiento();
                a.sala = s;
                a.fila = fila;
                a.numero = num;
                a.tipo = tipo;
                lote.add(a);
            }
        }
        return asientos.saveAll(lote);
    }

    private void validarCrucesHorario(Long idSala, LocalDateTime inicioNueva, int duracionNuevaMin) {
        LocalDateTime finNuevaConMargen = inicioNueva.plusMinutes((long) duracionNuevaMin + MARGEN_LIMPIEZA_MINUTOS);
        List<Funcion> programadas = funciones.findBySalaIdSalaAndEstado(idSala, "PROGRAMADA");
        for (Funcion existente : programadas) {
            LocalDateTime inicioExistente = existente.inicio;
            LocalDateTime finExistenteConMargen = inicioExistente.plusMinutes((long) duracionEfectiva(existente.pelicula) + MARGEN_LIMPIEZA_MINUTOS);
            if (inicioNueva.isBefore(finExistenteConMargen) && finNuevaConMargen.isAfter(inicioExistente)) {
                throw new IllegalArgumentException(
                    "La función se cruza con otra función programada en la sala (se requieren 30 minutos entre funciones)");
            }
        }
    }

    private int duracionEfectiva(Pelicula p) {
        return (p != null && p.duracion != null && p.duracion > 0) ? p.duracion : DURACION_POR_DEFECTO_MINUTOS;
    }
}

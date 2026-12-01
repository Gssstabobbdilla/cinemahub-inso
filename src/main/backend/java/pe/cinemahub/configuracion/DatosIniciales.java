package pe.cinemahub.configuracion;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import pe.cinemahub.model.Asiento;
import pe.cinemahub.model.Funcion;
import pe.cinemahub.model.FuncionAsiento;
import pe.cinemahub.model.Pelicula;
import pe.cinemahub.model.Producto;
import pe.cinemahub.model.Sala;
import pe.cinemahub.model.TarifasPredeterminadas;
import pe.cinemahub.repositorio.AsientoRepositorio;
import pe.cinemahub.repositorio.FuncionAsientoRepositorio;
import pe.cinemahub.repositorio.FuncionRepositorio;
import pe.cinemahub.repositorio.PeliculaRepositorio;
import pe.cinemahub.repositorio.ProductoRepositorio;
import pe.cinemahub.repositorio.SalaRepositorio;

/** Carga catálogos de muestra una sola vez y conserva los datos existentes. */
@Component
@Order(1)
public class DatosIniciales implements CommandLineRunner {
    private final PeliculaRepositorio peliculas;
    private final SalaRepositorio salas;
    private final AsientoRepositorio asientos;
    private final FuncionRepositorio funciones;
    private final FuncionAsientoRepositorio funcionesAsientos;
    private final ProductoRepositorio productos;

    public DatosIniciales(PeliculaRepositorio peliculas, SalaRepositorio salas, AsientoRepositorio asientos,
            FuncionRepositorio funciones, FuncionAsientoRepositorio funcionesAsientos,
            ProductoRepositorio productos) {
        this.peliculas = peliculas;
        this.salas = salas;
        this.asientos = asientos;
        this.funciones = funciones;
        this.funcionesAsientos = funcionesAsientos;
        this.productos = productos;
    }

    @Override
    @Transactional
    public void run(String... args) {
        crearPeliculasSiFaltan();
        crearSalasYAsientosSiFaltan();
        crearProductosSiFaltan();
        crearFuncionesSiFaltan();
    }

    private void crearPeliculasSiFaltan() {
        if (peliculas.count() > 0) return;
        peliculas.saveAll(List.of(
                pelicula("Protocolo Sombra", "Acción", 128, "+14", "Un agente secreto corre contra el tiempo para detener una conspiración.", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQszw3csCyTVHhgx_RCzszQZCyd-F_Sq4pGrTDaXrczcg&s"),
                pelicula("Ecos de Marte", "Ciencia ficción", 116, "+12", "Una misión en Marte descubre una señal que nadie esperaba recibir.", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTkhJvDd60nmrY4rv65iprRT7haUWgts7KKjxwLQuh3fQ&s"),
                pelicula("La última función", "Suspenso", 104, "+16", "En un antiguo cine, cada función revela una nueva pista.", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcT_Np-A0Gn9c0XuwxXUf5AnU6Xmvp_CZt-w9NIyxsg2iQ&s=10")));
    }

    private Pelicula pelicula(String titulo, String genero, int duracion, String clasificacion, String sinopsis, String poster) {
        var pelicula = new Pelicula();
        pelicula.titulo = titulo;
        pelicula.genero = genero;
        pelicula.duracion = duracion;
        pelicula.clasificacion = clasificacion;
        pelicula.sinopsis = sinopsis;
        pelicula.poster = poster;
        return pelicula;
    }

    private void crearSalasYAsientosSiFaltan() {
        if (salas.count() == 0) {
            var salaUno = sala("Sala 1", "2D");
            var salaDos = sala("Sala 2", "2D");
            salas.saveAll(List.of(salaUno, salaDos));
        }
        for (var sala : salas.findAll()) {
            if (!asientos.findBySalaIdSala(sala.idSala).isEmpty()) continue;
            var butacas = new java.util.ArrayList<Asiento>();
            for (char fila = 'A'; fila <= 'E'; fila++) {
                for (int numero = 1; numero <= 10; numero++) {
                    var asiento = new Asiento();
                    asiento.sala = sala;
                    asiento.fila = String.valueOf(fila);
                    asiento.numero = numero;
                    asiento.tipo = fila == 'A' ? "PREFERENCIAL" : "GENERAL";
                    butacas.add(asiento);
                }
            }
            asientos.saveAll(butacas);
            sala.capacidad = butacas.size();
            salas.save(sala);
        }
    }

    private Sala sala(String nombre, String formato) {
        var sala = new Sala();
        sala.nombre = nombre;
        sala.capacidad = 50;
        sala.formatoSoportado = formato;
        return sala;
    }

    private void crearProductosSiFaltan() {
        if (productos.count() > 0) return;
        productos.saveAll(List.of(
                producto("Popcorn Salado Grande", "Popcorn", "20.00", 65),
                producto("Hot Dog Especial CinemaHub", "Snacks", "16.00", 30),
                producto("Combo Dúo Clásico", "Combos", "36.50", 45),
                producto("Nachos con queso", "Snacks", "18.00", 25)));
    }

    private Producto producto(String nombre, String categoria, String precio, int stock) {
        var producto = new Producto();
        producto.nombre = nombre;
        producto.categoria = categoria;
        producto.precio = new BigDecimal(precio);
        producto.stock = stock;
        return producto;
    }

    private void crearFuncionesSiFaltan() {
        if (funciones.count() > 0) return;
        var cartelera = peliculas.findByEstado("ACTIVA");
        var salasDisponibles = salas.findAll();
        if (cartelera.isEmpty() || salasDisponibles.isEmpty()) return;

        var fechaBase = LocalDate.now().plusDays(1);
        for (int i = 0; i < cartelera.size(); i++) {
            for (int dia = 0; dia < 2; dia++) {
                var funcion = new Funcion();
                funcion.pelicula = cartelera.get(i);
                funcion.sala = salasDisponibles.get((i + dia) % salasDisponibles.size());
                funcion.inicio = LocalDateTime.of(fechaBase.plusDays(dia), LocalTime.of(14 + (i * 3), 0));
                funcion.formato = "2D";
                funcion.tarifaBase = TarifasPredeterminadas.PRECIOS.get("ADULTO");
                var funcionGuardada = funciones.save(funcion);

                var mapa = asientos.findBySalaIdSala(funcionGuardada.sala.idSala).stream().map(asiento -> {
                    var disponibilidad = new FuncionAsiento();
                    disponibilidad.funcion = funcionGuardada;
                    disponibilidad.asiento = asiento;
                    return disponibilidad;
                }).toList();
                funcionesAsientos.saveAll(mapa);
            }
        }
    }
}

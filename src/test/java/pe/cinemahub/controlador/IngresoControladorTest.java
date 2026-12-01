package pe.cinemahub.controlador;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.cinemahub.configuracion.SeguridadConfiguracion;
import pe.cinemahub.model.*;
import pe.cinemahub.repositorio.EntradaRepositorio;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(IngresoControlador.class)
@Import({SeguridadConfiguracion.class, ErroresControlador.class})
class IngresoControladorTest {

    @Autowired private MockMvc mvc;
    @MockitoBean private EntradaRepositorio entradas;

    @Test
    @WithMockUser(roles = "TAQUILLERO")
    void validarEntradaVerificaFuncionHorarioYGuardaFechaIngreso() throws Exception {
        Entrada entrada = crearEntrada(10L, LocalDateTime.now().plusMinutes(15));
        when(entradas.findByCodigoQr("qr-ok")).thenReturn(Optional.of(entrada));
        when(entradas.save(any(Entrada.class))).thenAnswer(inv -> inv.getArgument(0));

        // Función incorrecta
        mvc.perform(post("/api/ingresos/validar/qr-ok").param("idFuncion", "99"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("La entrada no corresponde a la función seleccionada"));

        // Función correcta y en horario
        mvc.perform(post("/api/ingresos/validar/qr-ok").param("idFuncion", "10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.valida").value(true))
            .andExpect(jsonPath("$.fechaIngreso").exists())
            .andExpect(jsonPath("$.entrada.estado").value("UTILIZADA"));
    }

    @Test
    @WithMockUser(roles = "TAQUILLERO")
    void validarEntradaRechazaFueraDeHorario() throws Exception {
        Entrada muyTemprano = crearEntrada(10L, LocalDateTime.now().plusHours(3));
        when(entradas.findByCodigoQr("qr-temprano")).thenReturn(Optional.of(muyTemprano));
        mvc.perform(post("/api/ingresos/validar/qr-temprano"))
            .andExpect(status().isBadRequest());

        Entrada finalizada = crearEntrada(10L, LocalDateTime.now().minusHours(3));
        when(entradas.findByCodigoQr("qr-fin")).thenReturn(Optional.of(finalizada));
        mvc.perform(post("/api/ingresos/validar/qr-fin"))
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    void clienteNoPuedeValidarEntradas() throws Exception {
        mvc.perform(post("/api/ingresos/validar/qr-ok"))
            .andExpect(status().isForbidden());
    }

    private Entrada crearEntrada(Long idFuncion, LocalDateTime inicio) {
        Pelicula p = new Pelicula();
        p.duracion = 120;
        Funcion f = new Funcion();
        f.idFuncion = idFuncion;
        f.pelicula = p;
        f.inicio = inicio;
        f.estado = "PROGRAMADA";

        Asiento a = new Asiento();
        a.idAsiento = 1L;
        a.fila = "A";
        a.numero = 1;

        Entrada e = new Entrada();
        e.idEntrada = 1L;
        e.funcion = f;
        e.asiento = a;
        e.codigoQr = "qr-ok";
        e.tarifa = "ADULTO";
        e.precio = new BigDecimal("16.00");
        e.estado = "EMITIDA";
        return e;
    }
}

package pe.cinemahub.controlador;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.cinemahub.configuracion.SeguridadConfiguracion;
import pe.cinemahub.model.Cliente;
import pe.cinemahub.model.Usuario;
import pe.cinemahub.repositorio.ClienteRepositorio;
import pe.cinemahub.servicio.AutenticacionServicio;
import pe.cinemahub.servicio.HistorialServicio;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClienteControlador.class)
@Import({SeguridadConfiguracion.class, ErroresControlador.class})
class ClienteControladorTest {

    @Autowired private MockMvc mvc;
    @MockitoBean private ClienteRepositorio clientes;
    @MockitoBean private HistorialServicio historial;
    @MockitoBean private AutenticacionServicio autenticacion;

    @Test
    @WithMockUser(roles = "TAQUILLERO")
    void taquilleroPuedeBuscarYRegistrarCliente() throws Exception {
        Usuario u = new Usuario();
        u.idUsuario = 10L;
        u.correo = "ana@ejemplo.com";
        u.nombre = "Ana";
        u.apellido = "Pérez";

        Cliente c = new Cliente();
        c.idCliente = 5L;
        c.usuario = u;
        c.tipoDocumento = "DNI";
        c.numeroDocumento = "12345678";
        c.telefono = "999111222";
        c.nacionalidad = "Peruana";

        when(clientes.findByNumeroDocumentoContainingIgnoreCaseOrUsuarioNombreContainingIgnoreCaseOrUsuarioApellidoContainingIgnoreCaseOrUsuarioCorreoContainingIgnoreCase(
            "12345678", "12345678", "12345678", "12345678")).thenReturn(List.of(c));
        when(autenticacion.registrarDesdeTaquilla(any())).thenReturn(c);

        mvc.perform(get("/api/clientes/buscar").param("q", "12345678"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].idCliente").value(5));

        mvc.perform(post("/api/clientes/taquilla")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"ana@ejemplo.com\",\"nombre\":\"Ana\",\"apellido\":\"Pérez\",\"tipoDocumento\":\"DNI\",\"numeroDocumento\":\"12345678\",\"telefono\":\"999111222\",\"nacionalidad\":\"Peruana\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.numeroDocumento").value("12345678"));
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    void clienteNoPuedeBuscarNiRegistrarEnTaquilla() throws Exception {
        mvc.perform(get("/api/clientes/buscar").param("q", "12345678"))
            .andExpect(status().isForbidden());

        mvc.perform(post("/api/clientes/taquilla")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"ana@ejemplo.com\",\"nombre\":\"Ana\",\"apellido\":\"Pérez\",\"tipoDocumento\":\"DNI\",\"numeroDocumento\":\"12345678\",\"telefono\":\"999111222\",\"nacionalidad\":\"Peruana\"}"))
            .andExpect(status().isForbidden());
    }
}

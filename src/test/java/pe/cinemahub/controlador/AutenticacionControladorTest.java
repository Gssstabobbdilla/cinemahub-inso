package pe.cinemahub.controlador;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.cinemahub.configuracion.SeguridadConfiguracion;
import pe.cinemahub.model.Usuario;
import pe.cinemahub.repositorio.ClienteRepositorio;
import pe.cinemahub.repositorio.UsuarioRepositorio;
import pe.cinemahub.servicio.AutenticacionServicio;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AutenticacionControlador.class)
@Import({SeguridadConfiguracion.class, ErroresControlador.class})
class AutenticacionControladorTest {

    @Autowired private MockMvc mvc;
    @MockitoBean private AutenticacionServicio servicio;
    @MockitoBean private AuthenticationManager autenticador;
    @MockitoBean private SecurityContextRepository contexto;
    @MockitoBean private UsuarioRepositorio usuarios;
    @MockitoBean private ClienteRepositorio clientes;

    @Test
    void recuperarContrasenaPermiteAccesoPublicoYDevuelveTokenSiExiste() throws Exception {
        Usuario u = new Usuario();
        u.tokenRecuperacion = "tok-123";
        u.venceTokenRecuperacion = LocalDateTime.now().plusMinutes(15);
        when(servicio.solicitarRecuperacion("ana@cinemahub.pe")).thenReturn(Optional.of(u));

        mvc.perform(post("/api/autenticacion/recuperar-contrasena")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"ana@cinemahub.pe\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.tokenRecuperacion").value("tok-123"))
            .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    void recuperarContrasenaValidaFormatoDeCorreo() throws Exception {
        mvc.perform(post("/api/autenticacion/recuperar-contrasena")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"no-es-correo\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Solicitud inválida"));
    }

    @Test
    void restablecerContrasenaValidaLongitudMinimaYToken() throws Exception {
        mvc.perform(post("/api/autenticacion/restablecer-contrasena")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"tok-123\",\"nuevaContrasena\":\"corta\"}"))
            .andExpect(status().isBadRequest());

        doThrow(new IllegalArgumentException("Token de recuperación inválido"))
            .when(servicio).restablecerContrasena("malo", "NuevaClave123");

        mvc.perform(post("/api/autenticacion/restablecer-contrasena")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"malo\",\"nuevaContrasena\":\"NuevaClave123\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Token de recuperación inválido"));

        mvc.perform(post("/api/autenticacion/restablecer-contrasena")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"tok-123\",\"nuevaContrasena\":\"NuevaClave123\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.mensaje").value("Contraseña actualizada correctamente"));
    }
}

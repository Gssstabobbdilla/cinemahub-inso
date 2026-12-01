package pe.cinemahub.servicio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import pe.cinemahub.model.Usuario;
import pe.cinemahub.repositorio.ClienteRepositorio;
import pe.cinemahub.repositorio.UsuarioRepositorio;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AutenticacionServicioTest {

    @Mock private UsuarioRepositorio usuarios;
    @Mock private ClienteRepositorio clientes;
    private PasswordEncoder encoder;
    private AutenticacionServicio servicio;

    @BeforeEach
    void setUp() {
        encoder = new BCryptPasswordEncoder();
        servicio = new AutenticacionServicio(usuarios, clientes, encoder);
    }

    @Test
    void solicitarRecuperacionGeneraTokenParaUsuarioActivo() {
        Usuario u = new Usuario();
        u.correo = "ana@cinemahub.pe";
        u.estado = "ACTIVO";
        when(usuarios.findByCorreo("ana@cinemahub.pe")).thenReturn(Optional.of(u));
        when(usuarios.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<Usuario> resultado = servicio.solicitarRecuperacion("  ANA@cinemahub.pe ");

        assertTrue(resultado.isPresent());
        assertNotNull(resultado.get().tokenRecuperacion);
        assertNotNull(resultado.get().venceTokenRecuperacion);
        assertTrue(resultado.get().venceTokenRecuperacion.isAfter(LocalDateTime.now()));
    }

    @Test
    void solicitarRecuperacionNoGeneraTokenParaCuentaInactivaONoExistente() {
        Usuario inactivo = new Usuario();
        inactivo.correo = "inactivo@cinemahub.pe";
        inactivo.estado = "INACTIVO";
        when(usuarios.findByCorreo("inactivo@cinemahub.pe")).thenReturn(Optional.of(inactivo));
        when(usuarios.findByCorreo("nadie@cinemahub.pe")).thenReturn(Optional.empty());

        assertTrue(servicio.solicitarRecuperacion("inactivo@cinemahub.pe").isEmpty());
        assertTrue(servicio.solicitarRecuperacion("nadie@cinemahub.pe").isEmpty());
        verify(usuarios, never()).save(any());
    }

    @Test
    void restablecerContrasenaActualizaHashYLimpiaToken() {
        Usuario u = new Usuario();
        u.estado = "ACTIVO";
        u.hashContrasena = encoder.encode("ClaveAnterior1");
        u.tokenRecuperacion = "token-valido";
        u.venceTokenRecuperacion = LocalDateTime.now().plusMinutes(10);
        when(usuarios.findByTokenRecuperacion("token-valido")).thenReturn(Optional.of(u));
        when(usuarios.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        servicio.restablecerContrasena("token-valido", "NuevaClave123");

        assertTrue(encoder.matches("NuevaClave123", u.hashContrasena));
        assertNull(u.tokenRecuperacion);
        assertNull(u.venceTokenRecuperacion);
        verify(usuarios).save(u);
    }

    @Test
    void restablecerContrasenaRechazaTokenInvalidoExpiradoOInactivo() {
        when(usuarios.findByTokenRecuperacion("inexistente")).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> servicio.restablecerContrasena("inexistente", "NuevaClave123"));

        Usuario expirado = new Usuario();
        expirado.estado = "ACTIVO";
        expirado.tokenRecuperacion = "expirado";
        expirado.venceTokenRecuperacion = LocalDateTime.now().minusMinutes(1);
        when(usuarios.findByTokenRecuperacion("expirado")).thenReturn(Optional.of(expirado));
        assertThrows(IllegalArgumentException.class, () -> servicio.restablecerContrasena("expirado", "NuevaClave123"));

        Usuario inactivo = new Usuario();
        inactivo.estado = "INACTIVO";
        inactivo.tokenRecuperacion = "inactivo";
        inactivo.venceTokenRecuperacion = LocalDateTime.now().plusMinutes(10);
        when(usuarios.findByTokenRecuperacion("inactivo")).thenReturn(Optional.of(inactivo));
        assertThrows(IllegalArgumentException.class, () -> servicio.restablecerContrasena("inactivo", "NuevaClave123"));
    }
}

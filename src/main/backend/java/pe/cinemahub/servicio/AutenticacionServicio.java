package pe.cinemahub.servicio;
import pe.cinemahub.dto.RegistroClienteTaquillaSolicitud;
import pe.cinemahub.dto.RegistroSolicitud;
import pe.cinemahub.model.*;
import pe.cinemahub.repositorio.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class AutenticacionServicio {
    private final UsuarioRepositorio usuarios; private final ClienteRepositorio clientes; private final PasswordEncoder encoder;
    public AutenticacionServicio(UsuarioRepositorio u,ClienteRepositorio c,PasswordEncoder e){usuarios=u;clientes=c;encoder=e;}
    @Transactional public Cliente registrar(RegistroSolicitud r){
        return crearCliente(r.correo(), r.contrasena(), r.nombre(), r.apellido(), r.tipoDocumento(), r.numeroDocumento(), r.telefono(), r.nacionalidad());
    }
    @Transactional public Cliente registrarDesdeTaquilla(RegistroClienteTaquillaSolicitud r){
        String claveTemporal = UUID.randomUUID().toString();
        return crearCliente(r.correo(), claveTemporal, r.nombre(), r.apellido(), r.tipoDocumento(), r.numeroDocumento(), r.telefono(), r.nacionalidad());
    }
    private Cliente crearCliente(String correo, String contrasena, String nombre, String apellido, String tipoDocumento, String numeroDocumento, String telefono, String nacionalidad){
        String correoNormalizado = correo.trim().toLowerCase();
        if(usuarios.findByCorreo(correoNormalizado).isPresent()) throw new IllegalArgumentException("El correo ya está registrado");
        if(clientes.findByTipoDocumentoAndNumeroDocumento(tipoDocumento.trim(), numeroDocumento.trim()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un cliente registrado con ese documento");
        }
        Usuario u=new Usuario();u.correo=correoNormalizado;u.hashContrasena=encoder.encode(contrasena);u.nombre=nombre.trim();u.apellido=apellido.trim();
        u=usuarios.save(u);
        Cliente c=new Cliente();c.usuario=u;c.tipoDocumento=tipoDocumento.trim();c.numeroDocumento=numeroDocumento.trim();c.telefono=telefono.trim();c.nacionalidad=nacionalidad.trim();
        return clientes.save(c);
    }
    @Transactional public Optional<Usuario> solicitarRecuperacion(String correo){
        return usuarios.findByCorreo(correo.trim().toLowerCase())
            .filter(u -> "ACTIVO".equals(u.estado))
            .map(u -> {
                u.tokenRecuperacion = UUID.randomUUID().toString();
                u.venceTokenRecuperacion = LocalDateTime.now().plusMinutes(15);
                return usuarios.save(u);
            });
    }
    @Transactional public void restablecerContrasena(String token, String nuevaContrasena){
        Usuario u = usuarios.findByTokenRecuperacion(token)
            .orElseThrow(() -> new IllegalArgumentException("Token de recuperación inválido"));
        if (!"ACTIVO".equals(u.estado)) {
            throw new IllegalArgumentException("La cuenta está inactiva");
        }
        if (u.venceTokenRecuperacion == null || u.venceTokenRecuperacion.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("El token de recuperación ha expirado");
        }
        u.hashContrasena = encoder.encode(nuevaContrasena);
        u.tokenRecuperacion = null;
        u.venceTokenRecuperacion = null;
        usuarios.save(u);
    }
}

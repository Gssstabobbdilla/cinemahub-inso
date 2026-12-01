package pe.cinemahub.servicio;
import pe.cinemahub.dto.RegistroSolicitud;
import pe.cinemahub.model.*;
import pe.cinemahub.repositorio.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class AutenticacionServicio {
    private final UsuarioRepositorio usuarios; private final ClienteRepositorio clientes; private final PasswordEncoder encoder;
    public AutenticacionServicio(UsuarioRepositorio u,ClienteRepositorio c,PasswordEncoder e){usuarios=u;clientes=c;encoder=e;}
    @Transactional public Cliente registrar(RegistroSolicitud r){
        if(usuarios.findByCorreo(r.correo()).isPresent()) throw new IllegalArgumentException("El correo ya está registrado");
        Usuario u=new Usuario();u.correo=r.correo().toLowerCase();u.hashContrasena=encoder.encode(r.contrasena());u.nombre=r.nombre();u.apellido=r.apellido();
        u=usuarios.save(u);Cliente c=new Cliente();c.usuario=u;c.tipoDocumento=r.tipoDocumento();c.numeroDocumento=r.numeroDocumento();c.telefono=r.telefono();c.nacionalidad=r.nacionalidad();return clientes.save(c);
    }
}

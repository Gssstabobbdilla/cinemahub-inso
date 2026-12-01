package pe.cinemahub.seguridad;
import pe.cinemahub.repositorio.UsuarioRepositorio;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
@Service
public class UsuarioDetallesServicio implements UserDetailsService {
    private final UsuarioRepositorio usuarios;
    public UsuarioDetallesServicio(UsuarioRepositorio usuarios){this.usuarios=usuarios;}
    @Override public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        var u=usuarios.findByCorreo(correo).orElseThrow(()->new UsernameNotFoundException("Usuario no encontrado"));
        return User.withUsername(u.correo).password(u.hashContrasena).roles(u.rol).disabled(!"ACTIVO".equals(u.estado)).build();
    }
}

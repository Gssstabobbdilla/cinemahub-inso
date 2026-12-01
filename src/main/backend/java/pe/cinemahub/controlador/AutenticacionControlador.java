package pe.cinemahub.controlador;
import pe.cinemahub.dto.*;
import pe.cinemahub.servicio.AutenticacionServicio;
import pe.cinemahub.repositorio.*;
import jakarta.servlet.http.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
@RestController @RequestMapping("/api/autenticacion")
public class AutenticacionControlador {
    private final AutenticacionServicio servicio; private final AuthenticationManager autenticador; private final SecurityContextRepository contexto;private final UsuarioRepositorio usuarios;private final ClienteRepositorio clientes;
    public AutenticacionControlador(AutenticacionServicio s,AuthenticationManager a,SecurityContextRepository c,UsuarioRepositorio u,ClienteRepositorio cl){servicio=s;autenticador=a;contexto=c;usuarios=u;clientes=cl;}
    @PostMapping("/registro") public ResponseEntity<?> registrar(@Valid @RequestBody RegistroSolicitud r){var c=servicio.registrar(r);return ResponseEntity.status(201).body(Map.of("idCliente",c.idCliente,"idUsuario",c.usuario.idUsuario,"correo",c.usuario.correo,"nombre",c.usuario.nombre,"apellido",c.usuario.apellido));}
    @PostMapping("/inicio-sesion") public Map<String,String> iniciar(@Valid @RequestBody InicioSesionSolicitud r,HttpServletRequest req,HttpServletResponse res){
        var auth=autenticador.authenticate(new UsernamePasswordAuthenticationToken(r.correo(),r.contrasena()));
        var ctx=SecurityContextHolder.createEmptyContext();ctx.setAuthentication(auth);SecurityContextHolder.setContext(ctx);contexto.saveContext(ctx,req,res);
        return Map.of("mensaje","Sesión iniciada","correo",auth.getName(),"rol",auth.getAuthorities().iterator().next().getAuthority());
    }
    @PostMapping("/cerrar-sesion") public Map<String,String> cerrar(HttpServletRequest req){SecurityContextHolder.clearContext();if(req.getSession(false)!=null)req.getSession(false).invalidate();return Map.of("mensaje","Sesión cerrada");}
    @PostMapping("/recuperar-contrasena") public Map<String,Object> recuperarContrasena(@Valid @RequestBody RecuperarContrasenaSolicitud r){
        var resp=new java.util.LinkedHashMap<String,Object>();
        resp.put("mensaje","Si el correo está registrado y activo, se generó un token de recuperación");
        servicio.solicitarRecuperacion(r.correo()).ifPresent(u->{
            resp.put("tokenRecuperacion",u.tokenRecuperacion);
            resp.put("venceEn",u.venceTokenRecuperacion);
        });
        return resp;
    }
    @PostMapping("/restablecer-contrasena") public Map<String,String> restablecerContrasena(@Valid @RequestBody RestablecerContrasenaSolicitud r){
        servicio.restablecerContrasena(r.token(),r.nuevaContrasena());
        return Map.of("mensaje","Contraseña actualizada correctamente");
    }
    @GetMapping("/yo") @PreAuthorize("isAuthenticated()") public Object yo(Authentication auth){var u=usuarios.findByCorreo(auth.getName()).orElseThrow(()->new IllegalArgumentException("Usuario no encontrado"));var perfil=new java.util.LinkedHashMap<String,Object>();perfil.put("idUsuario",u.idUsuario);perfil.put("correo",u.correo);perfil.put("nombre",u.nombre);perfil.put("apellido",u.apellido);perfil.put("rol",u.rol);clientes.findByUsuarioIdUsuario(u.idUsuario).ifPresent(c->perfil.put("idCliente",c.idCliente));return perfil;}
}

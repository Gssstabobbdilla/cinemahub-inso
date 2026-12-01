package pe.cinemahub.controlador;
import pe.cinemahub.dto.*;
import pe.cinemahub.model.*;
import pe.cinemahub.repositorio.*;
import pe.cinemahub.servicio.AdministracionCatalogoServicio;
import org.springframework.security.crypto.password.PasswordEncoder;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@RestController @RequestMapping("/api/administracion") @PreAuthorize("hasRole('ADMINISTRADOR')")
public class AdministracionControlador {
    private final PeliculaRepositorio peliculas;private final SalaRepositorio salas;private final AsientoRepositorio asientos;private final ProductoRepositorio productos;private final FuncionRepositorio funciones;private final FuncionAsientoRepositorio funcionAsientos;private final UsuarioRepositorio usuarios;private final PasswordEncoder encoder;private final TarifaRepositorio tarifas;private final AdministracionCatalogoServicio catalogoAdmin;
    public AdministracionControlador(PeliculaRepositorio p,SalaRepositorio s,AsientoRepositorio a,ProductoRepositorio pr,FuncionRepositorio f,FuncionAsientoRepositorio fa,UsuarioRepositorio u,PasswordEncoder e,TarifaRepositorio t,AdministracionCatalogoServicio ca){peliculas=p;salas=s;asientos=a;productos=pr;funciones=f;funcionAsientos=fa;usuarios=u;encoder=e;tarifas=t;catalogoAdmin=ca;}
    @PostMapping("/usuarios-personal") @ResponseStatus(HttpStatus.CREATED) public Object crearUsuarioPersonal(@Valid @RequestBody UsuarioPersonalSolicitud r){if(usuarios.findByCorreo(r.correo()).isPresent())throw new IllegalArgumentException("El correo ya está registrado");var u=new Usuario();u.correo=r.correo().toLowerCase();u.hashContrasena=encoder.encode(r.contrasena());u.nombre=r.nombre();u.apellido=r.apellido();u.rol=r.rol();u=usuarios.save(u);return java.util.Map.of("idUsuario",u.idUsuario,"correo",u.correo,"rol",u.rol);}
    @PostMapping("/peliculas") @ResponseStatus(HttpStatus.CREATED) public Pelicula crearPelicula(@Valid @RequestBody PeliculaSolicitud r){return catalogoAdmin.crearPelicula(r);}
    @PutMapping("/peliculas/{idPelicula}") public Pelicula modificarPelicula(@PathVariable Long idPelicula,@Valid @RequestBody PeliculaSolicitud r){return catalogoAdmin.modificarPelicula(idPelicula,r);}
    @DeleteMapping("/peliculas/{idPelicula}") public Pelicula desactivarPelicula(@PathVariable Long idPelicula){return catalogoAdmin.desactivarPelicula(idPelicula);}
    @PostMapping("/salas") @ResponseStatus(HttpStatus.CREATED) public Sala crearSala(@Valid @RequestBody SalaSolicitud r){var s=new Sala();s.nombre=r.nombre();s.capacidad=r.capacidad();s.formatoSoportado=r.formatoSoportado();return salas.save(s);}
    @PostMapping("/salas/{idSala}/asientos") @ResponseStatus(HttpStatus.CREATED) public Asiento crearAsiento(@PathVariable Long idSala,@Valid @RequestBody AsientoSolicitud r){var s=salas.findById(idSala).orElseThrow(()->new IllegalArgumentException("Sala no encontrada"));var a=new Asiento();a.sala=s;a.fila=r.fila();a.numero=r.numero();a.tipo=r.tipo();return asientos.save(a);}
    @PostMapping("/productos") @ResponseStatus(HttpStatus.CREATED) public Producto crearProducto(@Valid @RequestBody ProductoSolicitud r){return catalogoAdmin.crearProducto(r);}
    @PutMapping("/productos/{idProducto}") public Producto modificarProducto(@PathVariable Long idProducto,@Valid @RequestBody ProductoSolicitud r){return catalogoAdmin.modificarProducto(idProducto,r);}
    @DeleteMapping("/productos/{idProducto}") public Producto desactivarProducto(@PathVariable Long idProducto){return catalogoAdmin.desactivarProducto(idProducto);}
    @PostMapping("/funciones") @ResponseStatus(HttpStatus.CREATED) @Transactional public Funcion crearFuncion(@Valid @RequestBody FuncionSolicitud r){
        var p=peliculas.findById(r.idPelicula()).orElseThrow(()->new IllegalArgumentException("Película no encontrada"));var s=salas.findById(r.idSala()).orElseThrow(()->new IllegalArgumentException("Sala no encontrada"));
        var f=new Funcion();f.pelicula=p;f.sala=s;f.inicio=r.inicio();f.formato=r.formato();f.tarifaBase=TarifasPredeterminadas.PRECIOS.get("ADULTO");f=funciones.save(f);
        for(var precio:TarifasPredeterminadas.PRECIOS.entrySet()){var tarifa=new Tarifa();tarifa.funcion=f;tarifa.categoria=precio.getKey();tarifa.precio=precio.getValue();tarifas.save(tarifa);}
        List<Asiento> butacas=asientos.findBySalaIdSala(s.idSala);for(var a:butacas){var fa=new FuncionAsiento();fa.funcion=f;fa.asiento=a;funcionAsientos.save(fa);}return f;
    }
    @PutMapping("/funciones/{idFuncion}/tarifas") @Transactional public List<TarifaRespuesta> configurarTarifas(@PathVariable Long idFuncion,@Valid @RequestBody ConfiguracionTarifasSolicitud r){
        var f=funciones.findById(idFuncion).orElseThrow(()->new IllegalArgumentException("Función no encontrada"));var categorias=r.tarifas().stream().map(TarifaSolicitud::categoria).collect(java.util.stream.Collectors.toSet());
        var requeridas=java.util.Set.of("NINO","ADULTO","ADULTO_MAYOR","CONADIS");if(categorias.size()!=4||!categorias.equals(requeridas))throw new IllegalArgumentException("Configura exactamente una tarifa para NINO, ADULTO, ADULTO_MAYOR y CONADIS");
        var respuesta=new java.util.ArrayList<TarifaRespuesta>();for(var entrada:r.tarifas()){var t=tarifas.findByFuncionIdFuncionAndCategoria(idFuncion,entrada.categoria()).orElseGet(Tarifa::new);t.funcion=f;t.categoria=entrada.categoria();t.precio=entrada.precio();t.activa=true;t=tarifas.save(t);respuesta.add(new TarifaRespuesta(t.idTarifa,idFuncion,t.categoria,t.precio));if("ADULTO".equals(t.categoria))f.tarifaBase=t.precio;}
        funciones.save(f);return respuesta;
    }
}

package pe.cinemahub.servicio;
import pe.cinemahub.dto.*;
import pe.cinemahub.model.*;
import pe.cinemahub.repositorio.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
@Service
public class VentaServicio {
    private final ClienteRepositorio clientes;private final FuncionRepositorio funciones;private final FuncionAsientoRepositorio butacas;
    private final ComprobanteRepositorio comprobantes;private final PagoRepositorio pagos;private final EntradaRepositorio entradas;
    private final ProductoRepositorio productos;private final DetalleComprobanteRepositorio detalles;private final PedidoDulceriaRepositorio pedidos;private final DetallePedidoDulceriaRepositorio detallesPedido;private final TarifaRepositorio tarifas;
    public VentaServicio(ClienteRepositorio c,FuncionRepositorio f,FuncionAsientoRepositorio b,ComprobanteRepositorio co,PagoRepositorio p,EntradaRepositorio e,ProductoRepositorio pr,DetalleComprobanteRepositorio d,PedidoDulceriaRepositorio pe,DetallePedidoDulceriaRepositorio dp,TarifaRepositorio t){clientes=c;funciones=f;butacas=b;comprobantes=co;pagos=p;entradas=e;productos=pr;detalles=d;pedidos=pe;detallesPedido=dp;tarifas=t;}
    @Transactional public CompraEntradasRespuesta comprarEntradas(CompraEntradasSolicitud r,Authentication auth){
        Cliente cliente=clientes.findById(r.idCliente()).orElseThrow(()->new IllegalArgumentException("Cliente no encontrado"));
        boolean esPersonal=tieneRol(auth,"ROLE_TAQUILLERO","ROLE_ADMINISTRADOR");
        validarPropietarioOPersonal(cliente,auth,esPersonal);
        Funcion funcion=funciones.findById(r.idFuncion()).orElseThrow(()->new IllegalArgumentException("Función no encontrada"));
        if(!"PROGRAMADA".equals(funcion.estado)||funcion.inicio.isBefore(LocalDateTime.now()))throw new IllegalArgumentException("La función no está disponible");
        if(r.tokenReserva()==null||r.tokenReserva().isBlank())throw new IllegalArgumentException("Debe reservar las butacas antes de comprar");
        var idsAsientos=r.entradas().stream().map(EntradaCompraSolicitud::idAsiento).toList();if(new HashSet<>(idsAsientos).size()!=idsAsientos.size())throw new IllegalArgumentException("Hay asientos repetidos en la compra");
        List<FuncionAsiento> seleccionados=new ArrayList<>();List<Tarifa> tarifasSeleccionadas=new ArrayList<>();BigDecimal total=BigDecimal.ZERO;
        LocalDateTime ahora=LocalDateTime.now();
        for(var entrada:r.entradas()){
            Long id=entrada.idAsiento();
            FuncionAsiento fa=butacas.findByFuncionIdFuncionAndAsientoIdAsiento(funcion.idFuncion,id).orElseThrow(()->new IllegalArgumentException("Asiento no asignado a esta función: "+id));
            boolean reservaValida="RESERVADO".equals(fa.estado)&&r.tokenReserva().equals(fa.tokenReserva)&&fa.venceReserva!=null&&fa.venceReserva.isAfter(ahora);
            if(!reservaValida)throw new IllegalArgumentException("La reserva del asiento "+id+" venció o no pertenece a esta compra");
            Tarifa tarifa=tarifas.findByFuncionIdFuncionAndCategoriaAndActivaTrue(funcion.idFuncion,entrada.categoriaTarifa()).orElseThrow(()->new IllegalArgumentException("La tarifa "+entrada.categoriaTarifa()+" no está configurada para esta función"));
            seleccionados.add(fa);tarifasSeleccionadas.add(tarifa);total=total.add(tarifa.precio);
        }
        String canal=esPersonal?"TAQUILLA":"WEB";
        Comprobante c=nuevoComprobante(cliente,r.tipoComprobante(),r.ruc(),r.razonSocial(),canal,total);
        Pago pago=nuevoPago(c,r.metodoPago(),total);
        List<Entrada> emitidas=new ArrayList<>();
        for(int i=0;i<seleccionados.size();i++){FuncionAsiento fa=seleccionados.get(i);Tarifa tarifa=tarifasSeleccionadas.get(i);fa.estado="VENDIDO";fa.venceReserva=null;fa.tokenReserva=null;butacas.save(fa);Entrada e=new Entrada();e.comprobante=c;e.funcion=funcion;e.asiento=fa.asiento;e.tarifa=tarifa.categoria;e.precio=tarifa.precio;e.codigoQr=UUID.randomUUID().toString();emitidas.add(entradas.save(e));}
        var pagoRespuesta=new PagoVentaRespuesta(pago.idPago,pago.metodo,pago.estado,pago.monto,pago.fechaPago,pago.referenciaExterna);var entradasRespuesta=emitidas.stream().map(e->new EntradaEmitidaRespuesta(e.idEntrada,e.codigoQr,e.asiento.idAsiento,e.asiento.fila,e.asiento.numero,e.tarifa,e.precio)).toList();
        return new CompraEntradasRespuesta(c.idComprobante,c.tipo,c.serie,c.numero,c.subtotal,c.descuento,c.montoTotal,pagoRespuesta,entradasRespuesta,c.ruc,c.razonSocial);
    }
    @Transactional public PedidoDulceriaRespuesta crearCarrito(CrearPedidoDulceriaSolicitud r,Authentication auth){
        Cliente cliente=clientes.findById(r.idCliente()).orElseThrow(()->new IllegalArgumentException("Cliente no encontrado"));
        validarPropietarioOPersonal(cliente,auth,tieneRol(auth,"ROLE_TAQUILLERO","ROLE_DULCERO","ROLE_ADMINISTRADOR"));
        PedidoDulceria pedido=new PedidoDulceria();pedido.cliente=cliente;pedido.estado="CARRITO";pedido=pedidos.save(pedido);guardarItems(pedido,r.items());return respuestaCarrito(pedido);
    }
    @Transactional(readOnly=true) public PedidoDulceriaRespuesta consultarCarrito(Long idPedido,Authentication auth){var pedido=obtenerPedido(idPedido);validarPropietarioOPersonal(pedido.cliente,auth,tieneRol(auth,"ROLE_TAQUILLERO","ROLE_DULCERO","ROLE_ADMINISTRADOR"));return respuestaCarrito(pedido);}
    @Transactional public PedidoDulceriaRespuesta actualizarCarrito(Long idPedido,ActualizarCarritoDulceriaSolicitud r,Authentication auth){
        var pedido=obtenerPedido(idPedido);validarPropietarioOPersonal(pedido.cliente,auth,tieneRol(auth,"ROLE_TAQUILLERO","ROLE_DULCERO","ROLE_ADMINISTRADOR"));exigirCarrito(pedido);detallesPedido.deleteByPedidoIdPedido(idPedido);guardarItems(pedido,r.items());return respuestaCarrito(pedido);
    }
    @Transactional public PedidoDulceriaRespuesta cancelarCarrito(Long idPedido,Authentication auth){var pedido=obtenerPedido(idPedido);validarPropietarioOPersonal(pedido.cliente,auth,tieneRol(auth,"ROLE_TAQUILLERO","ROLE_DULCERO","ROLE_ADMINISTRADOR"));exigirCarrito(pedido);pedido.estado="CANCELADO";pedidos.save(pedido);return respuestaCarrito(pedido);}
    @Transactional public Map<String,Object> confirmarCarrito(Long idPedido,ConfirmarPedidoDulceriaSolicitud r,Authentication auth){
        var pedido=obtenerPedido(idPedido);
        boolean esPersonal=tieneRol(auth,"ROLE_TAQUILLERO","ROLE_DULCERO","ROLE_ADMINISTRADOR");
        validarPropietarioOPersonal(pedido.cliente,auth,esPersonal);exigirCarrito(pedido);var lineas=detallesPedido.findByPedidoIdPedido(idPedido);if(lineas.isEmpty())throw new IllegalArgumentException("El carrito no tiene productos");
        for(var linea:lineas){var p=linea.producto;if(!"ACTIVO".equals(p.estado))throw new IllegalArgumentException("El producto "+p.nombre+" ya no está disponible");if(p.stock<linea.cantidad)throw new StockInsuficienteException(p.idProducto,p.nombre,linea.cantidad,p.stock);}
        BigDecimal total=lineas.stream().map(l->l.subtotal).reduce(BigDecimal.ZERO,BigDecimal::add);
        String canal=esPersonal?"TAQUILLA":"WEB";
        Comprobante c=nuevoComprobante(pedido.cliente,r.tipoComprobante(),r.ruc(),r.razonSocial(),canal,total);
        Pago pago=nuevoPago(c,r.metodoPago(),total);
        for(var linea:lineas){var p=linea.producto;p.stock-=linea.cantidad;productos.save(p);DetalleComprobante detalle=new DetalleComprobante();detalle.comprobante=c;detalle.producto=p;detalle.cantidad=linea.cantidad;detalle.precioUnitario=linea.precioUnitario;detalle.subtotal=linea.subtotal;detalles.save(detalle);}
        pedido.comprobante=c;pedido.estado="PENDIENTE";pedidos.save(pedido);
        var comprobanteResp=new LinkedHashMap<String,Object>();
        comprobanteResp.put("idComprobante",c.idComprobante);comprobanteResp.put("tipo",c.tipo);comprobanteResp.put("serie",c.serie);comprobanteResp.put("numero",c.numero);comprobanteResp.put("canal",c.canal);
        if(c.ruc!=null)comprobanteResp.put("ruc",c.ruc);
        if(c.razonSocial!=null)comprobanteResp.put("razonSocial",c.razonSocial);
        return Map.of("pedido",respuestaCarrito(pedido),"comprobante",comprobanteResp,"pago",Map.of("estado",pago.estado,"metodo",pago.metodo,"referencia",pago.referenciaExterna));
    }
    private void guardarItems(PedidoDulceria pedido,List<ItemPedidoSolicitud> items){
        Map<Long,Integer> cantidades=new LinkedHashMap<>();for(var item:items)cantidades.merge(item.idProducto(),item.cantidad(),Integer::sum);
        for(var entry:cantidades.entrySet()){var p=productos.findById(entry.getKey()).orElseThrow(()->new IllegalArgumentException("Producto no encontrado: "+entry.getKey()));if(!"ACTIVO".equals(p.estado))throw new IllegalArgumentException("El producto "+p.nombre+" ya no está disponible");var linea=new DetallePedidoDulceria();linea.pedido=pedido;linea.producto=p;linea.cantidad=entry.getValue();linea.precioUnitario=p.precio;linea.subtotal=p.precio.multiply(BigDecimal.valueOf(linea.cantidad));detallesPedido.save(linea);}
    }
    private PedidoDulceriaRespuesta respuestaCarrito(PedidoDulceria pedido){var lineas=detallesPedido.findByPedidoIdPedido(pedido.idPedido);var items=lineas.stream().map(l->new pe.cinemahub.dto.ItemCarritoRespuesta(l.producto.idProducto,l.producto.nombre,l.cantidad,l.precioUnitario,l.subtotal,l.producto.stock)).toList();var total=lineas.stream().map(l->l.subtotal).reduce(BigDecimal.ZERO,BigDecimal::add);return new PedidoDulceriaRespuesta(pedido.idPedido,pedido.estado,total,pedido.fechaCreacion,pedido.comprobante==null?null:pedido.comprobante.idComprobante,items);}
    private PedidoDulceria obtenerPedido(Long idPedido){return pedidos.findById(idPedido).orElseThrow(()->new IllegalArgumentException("Pedido no encontrado"));}
    private void exigirCarrito(PedidoDulceria pedido){if(!"CARRITO".equals(pedido.estado))throw new IllegalArgumentException("El pedido ya no se puede modificar porque su estado es "+pedido.estado);}
    @Transactional public Map<String,Object> reservarAsientos(Long idFuncion,List<Long> idsAsientos){
        Funcion funcion=funciones.findById(idFuncion).orElseThrow(()->new IllegalArgumentException("Función no encontrada"));
        LocalDateTime ahora=LocalDateTime.now();
        if(!"PROGRAMADA".equals(funcion.estado)||!funcion.inicio.isAfter(ahora))throw new IllegalArgumentException("Solo se pueden reservar butacas para funciones futuras programadas");
        if(idsAsientos==null||idsAsientos.isEmpty())throw new IllegalArgumentException("Selecciona al menos una butaca");
        if(new HashSet<>(idsAsientos).size()!=idsAsientos.size())throw new IllegalArgumentException("Hay asientos repetidos");
        List<FuncionAsiento> reservados=new ArrayList<>();String token=UUID.randomUUID().toString();
        for(Long id:idsAsientos){var fa=butacas.findByFuncionIdFuncionAndAsientoIdAsiento(idFuncion,id).orElseThrow(()->new IllegalArgumentException("Asiento no disponible para esta función"));if(!"DISPONIBLE".equals(fa.estado)&&!("RESERVADO".equals(fa.estado)&&fa.venceReserva!=null&&fa.venceReserva.isBefore(ahora)))throw new IllegalArgumentException("El asiento "+id+" ya está ocupado");fa.estado="RESERVADO";fa.venceReserva=ahora.plusMinutes(15);fa.tokenReserva=token;reservados.add(butacas.save(fa));}
        return Map.of("estado","RESERVADO","tokenReserva",token,"venceReserva",ahora.plusMinutes(15),"asientos",reservados.stream().map(a->a.asiento.idAsiento).toList());
    }
    @Transactional public Map<String,Object> cancelarReserva(Long idFuncion,String token){
        if(token==null||token.isBlank())throw new IllegalArgumentException("Token de reserva requerido");
        funciones.findById(idFuncion).orElseThrow(()->new IllegalArgumentException("Función no encontrada"));
        List<FuncionAsiento> reservados=butacas.findByFuncionIdFuncionAndTokenReserva(idFuncion,token);
        int liberados=0;for(var fa:reservados){if("RESERVADO".equals(fa.estado)){liberar(fa);butacas.save(fa);liberados++;}}
        return Map.of("estado","CANCELADA","butacasLiberadas",liberados);
    }
    @Transactional(readOnly=true) public List<pe.cinemahub.dto.AsientoDisponibleRespuesta> consultarDisponibilidad(Long idFuncion){
        funciones.findById(idFuncion).orElseThrow(()->new IllegalArgumentException("Función no encontrada"));LocalDateTime ahora=LocalDateTime.now();
        return butacas.findByFuncionIdFuncion(idFuncion).stream().filter(a->"DISPONIBLE".equals(a.estado)||("RESERVADO".equals(a.estado)&&a.venceReserva!=null&&!a.venceReserva.isAfter(ahora))).map(a->new pe.cinemahub.dto.AsientoDisponibleRespuesta(a.asiento.idAsiento,a.asiento.fila,a.asiento.numero,a.asiento.tipo,"DISPONIBLE")).toList();
    }
    @Scheduled(fixedDelay=30000) @Transactional public void liberarReservasVencidas(){
        var vencidas=butacas.findByEstadoAndVenceReservaBefore("RESERVADO",LocalDateTime.now());for(var fa:vencidas){liberar(fa);butacas.save(fa);}
    }
    private void liberar(FuncionAsiento fa){fa.estado="DISPONIBLE";fa.venceReserva=null;fa.tokenReserva=null;}
    private Comprobante nuevoComprobante(Cliente cliente,String tipoComprobante,String ruc,String razonSocial,String canal,BigDecimal total){
        String tipo=(tipoComprobante==null||tipoComprobante.isBlank())?"BOLETA":tipoComprobante.trim().toUpperCase(Locale.ROOT);
        if(!"BOLETA".equals(tipo)&&!"FACTURA".equals(tipo)){
            throw new IllegalArgumentException("Tipo de comprobante inválido: "+tipo);
        }
        Comprobante c=new Comprobante();
        c.cliente=cliente;
        c.tipo=tipo;
        if("FACTURA".equals(tipo)){
            if(ruc==null||!ruc.trim().matches("\\d{11}"))throw new IllegalArgumentException("El RUC debe tener 11 dígitos para emitir Factura");
            if(razonSocial==null||razonSocial.isBlank())throw new IllegalArgumentException("La razón social es obligatoria para emitir Factura");
            c.serie="F001";
            c.ruc=ruc.trim();
            c.razonSocial=razonSocial.trim();
        } else {
            c.serie="B001";
        }
        c.numero=UUID.randomUUID().toString();c.canal=canal;c.subtotal=total;c.descuento=BigDecimal.ZERO;c.montoTotal=total;c=comprobantes.save(c);c.numero=String.format(Locale.ROOT,"%010d",c.idComprobante);return comprobantes.save(c);
    }
    private Pago nuevoPago(Comprobante c,String metodo,BigDecimal total){Pago p=new Pago();p.comprobante=c;p.metodo=metodo;p.monto=total;p.estado="APROBADO";p.fechaPago=LocalDateTime.now();p.referenciaExterna="SIM-"+UUID.randomUUID();return pagos.save(p);}
    private void validarPropietarioOPersonal(Cliente cliente,Authentication auth,boolean esPersonal){
        if(esPersonal)return;
        if(auth==null||!cliente.usuario.correo.equalsIgnoreCase(auth.getName())){
            throw new AccessDeniedException("El cliente no corresponde a la sesión iniciada");
        }
    }
    private boolean tieneRol(Authentication auth,String... roles){
        if(auth==null)return false;
        Set<String> permitidos=Set.of(roles);
        return auth.getAuthorities().stream().anyMatch(a->permitidos.contains(a.getAuthority()));
    }
}

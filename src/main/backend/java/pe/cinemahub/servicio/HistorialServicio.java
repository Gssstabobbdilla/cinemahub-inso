package pe.cinemahub.servicio;
import pe.cinemahub.dto.*;
import pe.cinemahub.model.Comprobante;
import pe.cinemahub.repositorio.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
public class HistorialServicio {
    private final ComprobanteRepositorio comprobantes;private final EntradaRepositorio entradas;private final DetalleComprobanteRepositorio detalles;private final PagoRepositorio pagos;private final PedidoDulceriaRepositorio pedidos;
    public HistorialServicio(ComprobanteRepositorio c,EntradaRepositorio e,DetalleComprobanteRepositorio d,PagoRepositorio p,PedidoDulceriaRepositorio pe){comprobantes=c;entradas=e;detalles=d;pagos=p;pedidos=pe;}
    @Transactional(readOnly=true) public List<HistorialVentaRespuesta> consultar(Long idCliente){return comprobantes.findByClienteIdClienteOrderByFechaEmisionDesc(idCliente).stream().map(this::mapear).toList();}
    private HistorialVentaRespuesta mapear(Comprobante c){
        var listaEntradas=entradas.findByComprobanteIdComprobante(c.idComprobante).stream().map(e->new HistorialEntradaRespuesta(e.idEntrada,e.codigoQr,e.funcion.idFuncion,e.funcion.pelicula.titulo,e.funcion.inicio,e.funcion.sala.nombre,e.asiento.fila,e.asiento.numero,e.tarifa,e.precio,e.estado)).toList();
        var listaProductos=detalles.findByComprobanteIdComprobante(c.idComprobante).stream().map(d->new HistorialProductoRespuesta(d.producto.idProducto,d.producto.nombre,d.cantidad,d.precioUnitario,d.subtotal)).toList();
        var pago=pagos.findByComprobanteIdComprobante(c.idComprobante).map(p->new PagoVentaRespuesta(p.idPago,p.metodo,p.estado,p.monto,p.fechaPago,p.referenciaExterna)).orElse(null);
        var pedido=pedidos.findByComprobanteIdComprobante(c.idComprobante).map(p->new HistorialPedidoRespuesta(p.idPedido,p.estado,p.fechaEntrega)).orElse(null);
        return new HistorialVentaRespuesta(c.idComprobante,c.tipo,c.serie,c.numero,c.canal,c.fechaEmision,c.subtotal,c.descuento,c.montoTotal,c.estado,pago,listaEntradas,listaProductos,pedido);
    }
}

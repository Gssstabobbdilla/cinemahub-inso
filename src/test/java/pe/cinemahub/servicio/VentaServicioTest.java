package pe.cinemahub.servicio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import pe.cinemahub.dto.*;
import pe.cinemahub.model.*;
import pe.cinemahub.repositorio.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VentaServicioTest {

    @Mock private ClienteRepositorio clientes;
    @Mock private FuncionRepositorio funciones;
    @Mock private FuncionAsientoRepositorio butacas;
    @Mock private ComprobanteRepositorio comprobantes;
    @Mock private PagoRepositorio pagos;
    @Mock private EntradaRepositorio entradas;
    @Mock private ProductoRepositorio productos;
    @Mock private DetalleComprobanteRepositorio detalles;
    @Mock private PedidoDulceriaRepositorio pedidos;
    @Mock private DetallePedidoDulceriaRepositorio detallesPedido;
    @Mock private TarifaRepositorio tarifas;

    private VentaServicio servicio;

    @BeforeEach
    void setUp() {
        servicio = new VentaServicio(clientes, funciones, butacas, comprobantes, pagos, entradas, productos, detalles, pedidos, detallesPedido, tarifas);
    }

    @Test
    void taquilleroPuedeVenderEntradasConFacturaParaOtroCliente() {
        Cliente cliente = clienteConCorreo("cliente@cinemahub.pe");
        Funcion funcion = funcionActiva();
        FuncionAsiento fa = asientoReservado(funcion, 12L, "tok-1");
        Tarifa tarifa = tarifaAdulto(funcion);

        when(clientes.findById(1L)).thenReturn(Optional.of(cliente));
        when(funciones.findById(3L)).thenReturn(Optional.of(funcion));
        when(butacas.findByFuncionIdFuncionAndAsientoIdAsiento(3L, 12L)).thenReturn(Optional.of(fa));
        when(tarifas.findByFuncionIdFuncionAndCategoriaAndActivaTrue(3L, "ADULTO")).thenReturn(Optional.of(tarifa));
        when(comprobantes.save(any(Comprobante.class))).thenAnswer(inv -> {
            Comprobante c = inv.getArgument(0);
            if (c.idComprobante == null) c.idComprobante = 55L;
            return c;
        });
        when(pagos.save(any(Pago.class))).thenAnswer(inv -> inv.getArgument(0));
        when(butacas.save(any(FuncionAsiento.class))).thenAnswer(inv -> inv.getArgument(0));
        when(entradas.save(any(Entrada.class))).thenAnswer(inv -> inv.getArgument(0));

        Authentication taquillero = auth("taquillero@cinemahub.pe", "ROLE_TAQUILLERO");
        var req = new CompraEntradasSolicitud(1L, 3L, List.of(new EntradaCompraSolicitud(12L, "ADULTO")), "EFECTIVO", "tok-1", "FACTURA", "20123456789", "Empresa SAC");

        CompraEntradasRespuesta resp = servicio.comprarEntradas(req, taquillero);

        assertEquals("FACTURA", resp.tipoComprobante());
        assertEquals("F001", resp.serie());
        assertEquals("20123456789", resp.ruc());
        assertEquals("Empresa SAC", resp.razonSocial());
    }

    @Test
    void clienteNoPuedeComprarParaOtroYFacturaValidaRuc() {
        Cliente otroCliente = clienteConCorreo("otro@cinemahub.pe");
        when(clientes.findById(1L)).thenReturn(Optional.of(otroCliente));

        Authentication clienteAuth = auth("yo@cinemahub.pe", "ROLE_CLIENTE");
        var req = new CompraEntradasSolicitud(1L, 3L, List.of(new EntradaCompraSolicitud(12L, "ADULTO")), "TARJETA", "tok-1", "BOLETA", null, null);
        assertThrows(AccessDeniedException.class, () -> servicio.comprarEntradas(req, clienteAuth));

        // RUC inválido en Factura
        Cliente mismoCliente = clienteConCorreo("yo@cinemahub.pe");
        Funcion funcion = funcionActiva();
        FuncionAsiento fa = asientoReservado(funcion, 12L, "tok-1");
        Tarifa tarifa = tarifaAdulto(funcion);
        when(clientes.findById(2L)).thenReturn(Optional.of(mismoCliente));
        when(funciones.findById(3L)).thenReturn(Optional.of(funcion));
        when(butacas.findByFuncionIdFuncionAndAsientoIdAsiento(3L, 12L)).thenReturn(Optional.of(fa));
        when(tarifas.findByFuncionIdFuncionAndCategoriaAndActivaTrue(3L, "ADULTO")).thenReturn(Optional.of(tarifa));

        var reqRucMalo = new CompraEntradasSolicitud(2L, 3L, List.of(new EntradaCompraSolicitud(12L, "ADULTO")), "TARJETA", "tok-1", "FACTURA", "123", "Empresa SAC");
        assertThrows(IllegalArgumentException.class, () -> servicio.comprarEntradas(reqRucMalo, clienteAuth));
    }

    @Test
    void dulceroPuedeConfirmarCarritoPresencialParaCliente() {
        Cliente cliente = clienteConCorreo("cliente@cinemahub.pe");
        PedidoDulceria pedido = new PedidoDulceria();
        pedido.idPedido = 8L;
        pedido.cliente = cliente;
        pedido.estado = "CARRITO";

        Producto prod = new Producto();
        prod.idProducto = 4L;
        prod.nombre = "Combo 1";
        prod.precio = new BigDecimal("25.00");
        prod.stock = 10;
        prod.estado = "ACTIVO";

        DetallePedidoDulceria linea = new DetallePedidoDulceria();
        linea.pedido = pedido;
        linea.producto = prod;
        linea.cantidad = 2;
        linea.precioUnitario = prod.precio;
        linea.subtotal = new BigDecimal("50.00");

        when(pedidos.findById(8L)).thenReturn(Optional.of(pedido));
        when(detallesPedido.findByPedidoIdPedido(8L)).thenReturn(List.of(linea));
        when(comprobantes.save(any(Comprobante.class))).thenAnswer(inv -> {
            Comprobante c = inv.getArgument(0);
            if (c.idComprobante == null) c.idComprobante = 77L;
            return c;
        });
        when(pagos.save(any(Pago.class))).thenAnswer(inv -> inv.getArgument(0));
        when(productos.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));
        when(detalles.save(any(DetalleComprobante.class))).thenAnswer(inv -> inv.getArgument(0));
        when(pedidos.save(any(PedidoDulceria.class))).thenAnswer(inv -> inv.getArgument(0));

        Authentication dulcero = auth("dulcero@cinemahub.pe", "ROLE_DULCERO");
        Map<String, Object> res = servicio.confirmarCarrito(8L,
            new ConfirmarPedidoDulceriaSolicitud("EFECTIVO", "BOLETA", null, null), dulcero);

        assertEquals(8, prod.stock);
        assertEquals("PENDIENTE", pedido.estado);
        @SuppressWarnings("unchecked")
        Map<String, Object> comp = (Map<String, Object>) res.get("comprobante");
        assertEquals("TAQUILLA", comp.get("canal"));
        assertEquals("BOLETA", comp.get("tipo"));
    }

    private Authentication auth(String correo, String rol) {
        return new UsernamePasswordAuthenticationToken(correo, "x", List.of(new SimpleGrantedAuthority(rol)));
    }

    private Cliente clienteConCorreo(String correo) {
        Usuario u = new Usuario();
        u.correo = correo;
        Cliente c = new Cliente();
        c.idCliente = 1L;
        c.usuario = u;
        return c;
    }

    private Funcion funcionActiva() {
        Funcion f = new Funcion();
        f.idFuncion = 3L;
        f.estado = "PROGRAMADA";
        f.inicio = LocalDateTime.now().plusHours(4);
        return f;
    }

    private FuncionAsiento asientoReservado(Funcion f, Long idAsiento, String token) {
        Asiento a = new Asiento();
        a.idAsiento = idAsiento;
        a.fila = "A";
        a.numero = 1;
        FuncionAsiento fa = new FuncionAsiento();
        fa.funcion = f;
        fa.asiento = a;
        fa.estado = "RESERVADO";
        fa.tokenReserva = token;
        fa.venceReserva = LocalDateTime.now().plusMinutes(10);
        return fa;
    }

    private Tarifa tarifaAdulto(Funcion f) {
        Tarifa t = new Tarifa();
        t.funcion = f;
        t.categoria = "ADULTO";
        t.precio = new BigDecimal("16.00");
        t.activa = true;
        return t;
    }
}

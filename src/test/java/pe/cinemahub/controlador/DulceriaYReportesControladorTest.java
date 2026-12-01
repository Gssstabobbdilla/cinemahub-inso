package pe.cinemahub.controlador;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.cinemahub.configuracion.SeguridadConfiguracion;
import pe.cinemahub.model.Comprobante;
import pe.cinemahub.model.PedidoDulceria;
import pe.cinemahub.model.Producto;
import pe.cinemahub.repositorio.ComprobanteRepositorio;
import pe.cinemahub.repositorio.DetalleComprobanteRepositorio;
import pe.cinemahub.repositorio.PedidoDulceriaRepositorio;
import pe.cinemahub.repositorio.ProductoRepositorio;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({DulceriaControlador.class, ReportesControlador.class})
@Import({SeguridadConfiguracion.class, ErroresControlador.class})
class DulceriaYReportesControladorTest {

    @Autowired private MockMvc mvc;
    @MockitoBean private PedidoDulceriaRepositorio pedidos;
    @MockitoBean private DetalleComprobanteRepositorio detalles;
    @MockitoBean private ComprobanteRepositorio comprobantes;
    @MockitoBean private ProductoRepositorio productos;

    @Test
    @WithMockUser(roles = "DULCERO")
    void dulceroPuedeReportarFaltaDeStock() throws Exception {
        PedidoDulceria pedido = new PedidoDulceria();
        pedido.idPedido = 4L;
        pedido.estado = "PENDIENTE";
        when(pedidos.findById(4L)).thenReturn(Optional.of(pedido));
        when(pedidos.save(any(PedidoDulceria.class))).thenAnswer(inv -> inv.getArgument(0));

        mvc.perform(patch("/api/dulceria/pedidos/4/falta-stock")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"motivo\":\"Sin stock de canchita\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estado").value("FALTA_STOCK"))
            .andExpect(jsonPath("$.observacion").value("Sin stock de canchita"));
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void reportesSoportaFiltrosYExportacionCsv() throws Exception {
        Comprobante c1 = new Comprobante();
        c1.idComprobante = 1L;
        c1.tipo = "FACTURA";
        c1.serie = "F001";
        c1.numero = "0000000001";
        c1.canal = "TAQUILLA";
        c1.fechaEmision = LocalDateTime.of(2026, 12, 1, 10, 0);
        c1.subtotal = new BigDecimal("50.00");
        c1.descuento = BigDecimal.ZERO;
        c1.montoTotal = new BigDecimal("50.00");
        c1.ruc = "20123456789";
        c1.razonSocial = "Empresa SAC";

        Comprobante c2 = new Comprobante();
        c2.idComprobante = 2L;
        c2.tipo = "BOLETA";
        c2.serie = "B001";
        c2.numero = "0000000002";
        c2.canal = "WEB";
        c2.fechaEmision = LocalDateTime.of(2026, 12, 1, 11, 0);
        c2.subtotal = new BigDecimal("16.00");
        c2.descuento = BigDecimal.ZERO;
        c2.montoTotal = new BigDecimal("16.00");

        Producto prod = new Producto();
        prod.idProducto = 1L;
        prod.nombre = "Cancha";
        prod.stock = 10;
        prod.precio = new BigDecimal("12.00");
        when(comprobantes.findAll()).thenReturn(List.of(c1, c2));
        when(productos.findAll()).thenReturn(List.of(prod));

        mvc.perform(get("/api/reportes")
                .param("canal", "TAQUILLA")
                .param("tipoComprobante", "FACTURA")
                .param("desde", "2026-12-01")
                .param("hasta", "2026-12-01"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.cantidadComprobantes").value(1))
            .andExpect(jsonPath("$.montoVentas").value(50.00));

        mvc.perform(get("/api/reportes/exportar").param("canal", "TAQUILLA"))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Disposition", containsString("reporte-ventas.csv")))
            .andExpect(content().contentTypeCompatibleWith("text/csv"))
            .andExpect(content().string(containsString("20123456789,Empresa SAC")));
    }
}

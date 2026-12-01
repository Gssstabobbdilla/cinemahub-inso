package pe.cinemahub.controlador;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.cinemahub.configuracion.SeguridadConfiguracion;
import pe.cinemahub.model.Pelicula;
import pe.cinemahub.model.Producto;
import pe.cinemahub.repositorio.*;
import pe.cinemahub.servicio.AdministracionCatalogoServicio;
import pe.cinemahub.servicio.AdministracionFuncionServicio;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdministracionControlador.class)
@Import({SeguridadConfiguracion.class, ErroresControlador.class})
class AdministracionCatalogoControladorTest {

    @Autowired private MockMvc mvc;
    @MockitoBean private PeliculaRepositorio peliculas;
    @MockitoBean private SalaRepositorio salas;
    @MockitoBean private AsientoRepositorio asientos;
    @MockitoBean private ProductoRepositorio productos;
    @MockitoBean private FuncionRepositorio funciones;
    @MockitoBean private FuncionAsientoRepositorio funcionAsientos;
    @MockitoBean private UsuarioRepositorio usuarios;
    @MockitoBean private PasswordEncoder encoder;
    @MockitoBean private TarifaRepositorio tarifas;
    @MockitoBean private AdministracionCatalogoServicio catalogoAdmin;
    @MockitoBean private AdministracionFuncionServicio funcionAdmin;

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void adminPuedeEditarYDesactivarPeliculaYProducto() throws Exception {
        Pelicula p = new Pelicula();
        p.idPelicula = 1L;
        p.titulo = "Matrix";
        p.estado = "INACTIVA";
        when(catalogoAdmin.modificarPelicula(eq(1L), any())).thenReturn(p);
        when(catalogoAdmin.desactivarPelicula(1L)).thenReturn(p);

        mvc.perform(put("/api/administracion/peliculas/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"titulo\":\"Matrix\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.titulo").value("Matrix"));

        mvc.perform(delete("/api/administracion/peliculas/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estado").value("INACTIVA"));

        Producto prod = new Producto();
        prod.idProducto = 2L;
        prod.nombre = "Gaseosa";
        prod.categoria = "Bebidas";
        prod.precio = new BigDecimal("8.00");
        prod.stock = 10;
        prod.estado = "INACTIVO";
        when(catalogoAdmin.modificarProducto(eq(2L), any())).thenReturn(prod);
        when(catalogoAdmin.desactivarProducto(2L)).thenReturn(prod);

        mvc.perform(put("/api/administracion/productos/2")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Gaseosa\",\"categoria\":\"Bebidas\",\"precio\":8.00,\"stock\":10}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nombre").value("Gaseosa"));

        mvc.perform(delete("/api/administracion/productos/2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estado").value("INACTIVO"));
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    void clienteNoPuedeModificarNiDesactivarCatalogo() throws Exception {
        mvc.perform(put("/api/administracion/peliculas/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"titulo\":\"Matrix\"}"))
            .andExpect(status().isForbidden());

        mvc.perform(delete("/api/administracion/productos/2"))
            .andExpect(status().isForbidden());
    }
}

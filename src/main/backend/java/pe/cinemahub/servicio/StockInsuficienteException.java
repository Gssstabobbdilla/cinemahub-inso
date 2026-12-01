package pe.cinemahub.servicio;
public class StockInsuficienteException extends RuntimeException {
    public final Long idProducto;
    public final String producto;
    public final int cantidadSolicitada;
    public final int cantidadDisponible;
    public StockInsuficienteException(Long idProducto,String producto,int solicitada,int disponible){super("Stock insuficiente para "+producto);this.idProducto=idProducto;this.producto=producto;this.cantidadSolicitada=solicitada;this.cantidadDisponible=disponible;}
}

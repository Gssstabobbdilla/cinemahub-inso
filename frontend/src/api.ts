export type Pelicula = {
  idPelicula: number
  titulo: string
  sinopsis?: string
  duracion?: number
  clasificacion?: string
  genero?: string
  poster?: string
  estado?: string
}

export type Funcion = {
  idFuncion: number
  pelicula: Pelicula
  sala: { idSala: number; nombre: string; formatoSoportado?: string }
  inicio: string
  formato: string
  tarifaBase: number
  estado: string
}

export type Butaca = {
  idAsiento: number
  fila: string
  numero: number
  tipo: string
  estado?: string
}

export type Tarifa = { idTarifa: number; idFuncion: number; categoria: string; precio: number }
export type Producto = { idProducto: number; nombre: string; categoria: string; precio: number; stock: number; estado: string }
export type Perfil = { idUsuario: number; idCliente?: number; correo: string; nombre: string; apellido: string; rol: string }
export type LineaEntrada = { idEntrada: number; codigoQr: string; idAsiento: number; fila: string; numero: number; categoriaTarifa: string; precio: number }
export type CompraEntrada = {
  idComprobante: number
  tipoComprobante: string
  serie: string
  numero: string
  subtotal: number
  descuento: number
  montoTotal: number
  pago: { idPago: number; metodo: string; estado: string; monto: number; fechaPago: string; referenciaExterna: string }
  entradas: LineaEntrada[]
}
export type HistorialVenta = {
  idComprobante: number
  tipoComprobante: string
  serie: string
  numero: string
  canal: string
  fechaEmision: string
  subtotal: number
  descuento: number
  montoTotal: number
  estado: string
  pago: { estado: string; metodo: string; monto: number; fechaPago: string } | null
  entradas: { idEntrada: number; codigoQr: string; pelicula: string; fechaFuncion: string; sala: string; fila: string; numero: number; categoriaTarifa: string; precio: number; estado: string }[]
  productos: { idProducto: number; nombre: string; cantidad: number; precioUnitario: number; subtotal: number }[]
  pedidoDulceria: { idPedido: number; estado: string; fechaEntrega: string | null } | null
}

const apiBase = import.meta.env.VITE_API_URL ?? ''

export async function solicitar<T>(ruta: string, opciones: RequestInit = {}): Promise<T> {
  const respuesta = await fetch(`${apiBase}${ruta}`, {
    ...opciones,
    credentials: 'include',
    headers: { ...(opciones.body ? { 'Content-Type': 'application/json' } : {}), ...opciones.headers },
  })
  if (!respuesta.ok) {
    let mensaje = `Error ${respuesta.status}`
    try {
      const error = await respuesta.json()
      mensaje = error.error ?? error.message ?? mensaje
      if (error.cantidadDisponible !== undefined) mensaje += `. Stock disponible: ${error.cantidadDisponible}`
    } catch { /* La respuesta de error puede no ser JSON. */ }
    throw new Error(mensaje)
  }
  if (respuesta.status === 204) return undefined as T
  return respuesta.json() as Promise<T>
}

export const api = {
  cartelera: () => solicitar<Pelicula[]>('/api/peliculas'),
  funciones: () => solicitar<Funcion[]>('/api/funciones'),
  asientosDisponibles: (id: number) => solicitar<Butaca[]>(`/api/funciones/${id}/asientos`),
  asientosSala: (id: number) => solicitar<Butaca[]>(`/api/salas/${id}/asientos`),
  tarifas: (id: number) => solicitar<Tarifa[]>(`/api/funciones/${id}/tarifas`),
  productos: () => solicitar<Producto[]>('/api/productos'),
  perfil: () => solicitar<Perfil>('/api/autenticacion/yo'),
  iniciarSesion: (correo: string, contrasena: string) => solicitar<{ correo: string; rol: string }>('/api/autenticacion/inicio-sesion', { method: 'POST', body: JSON.stringify({ correo, contrasena }) }),
  cerrarSesion: () => solicitar<{ mensaje: string }>('/api/autenticacion/cerrar-sesion', { method: 'POST' }),
  reservar: (idFuncion: number, ids: number[]) => solicitar<{ tokenReserva: string; venceReserva: string; asientos: number[] }>(`/api/ventas/funciones/${idFuncion}/reservas`, { method: 'POST', body: JSON.stringify(ids) }),
  cancelarReserva: (idFuncion: number, tokenReserva: string) => solicitar<{ butacasLiberadas: number }>(`/api/ventas/funciones/${idFuncion}/reservas/cancelar`, { method: 'POST', body: JSON.stringify({ tokenReserva }) }),
  crearCarrito: (idCliente: number, items: { idProducto: number; cantidad: number }[]) => solicitar<{ idPedido: number; estado: string }>(`/api/ventas/dulceria/pedidos`, { method: 'POST', body: JSON.stringify({ idCliente, items }) }),
  actualizarCarrito: (id: number, items: { idProducto: number; cantidad: number }[]) => solicitar<{ idPedido: number; estado: string }>(`/api/ventas/dulceria/pedidos/${id}/items`, { method: 'PUT', body: JSON.stringify({ items }) }),
  cancelarCarrito: (id: number) => solicitar<void>(`/api/ventas/dulceria/pedidos/${id}`, { method: 'DELETE' }),
  confirmarCarrito: (id: number, metodoPago: string) => solicitar<unknown>(`/api/ventas/dulceria/pedidos/${id}/confirmar`, { method: 'POST', body: JSON.stringify({ metodoPago }) }),
  comprarEntradas: (payload: unknown) => solicitar<CompraEntrada>('/api/ventas/entradas', { method: 'POST', body: JSON.stringify(payload) }),
  historial: (idCliente: number) => solicitar<HistorialVenta[]>(`/api/clientes/${idCliente}/historial`),
}

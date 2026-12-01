import { useEffect, useMemo, useState } from 'react'
import { QRCodeSVG } from 'qrcode.react'
import { api, solicitar, type Butaca, type CompraEntrada, type Funcion, type HistorialVenta, type Pelicula, type Perfil, type Producto, type Tarifa } from './api'

type Paso = 2 | 3 | 4 | 5 | 6
type Metodo = 'TARJETA' | 'YAPE' | 'PLIN'

const CATEGORIAS = [
  { clave: 'NINO', nombre: 'Niño', precio: 12 },
  { clave: 'ADULTO', nombre: 'Adulto', precio: 16 },
  { clave: 'ADULTO_MAYOR', nombre: 'Adulto mayor', precio: 14 },
  { clave: 'CONADIS', nombre: 'CONADIS', precio: 12 },
]

const PELICULAS_DEMO: Pelicula[] = [
  { idPelicula: -1, titulo: 'Protocolo Sombra', genero: 'Acción', duracion: 128, clasificacion: '+14', sinopsis: 'Un agente secreto corre contra el tiempo para desarticular una conspiración que amenaza la paz global.' },
  { idPelicula: -2, titulo: 'Ecos de Marte', genero: 'Ciencia ficción', duracion: 116, clasificacion: '+12', sinopsis: 'Una misión en el planeta rojo descubre una señal que nadie esperaba recibir.' },
  { idPelicula: -3, titulo: 'La última función', genero: 'Suspenso', duracion: 104, clasificacion: '+16', sinopsis: 'En un antiguo cine, cada función revela una nueva pieza de un misterio.' },
  { idPelicula: -4, titulo: 'Jardín de invierno', genero: 'Drama', duracion: 122, clasificacion: 'APT', sinopsis: 'Una familia vuelve a encontrarse mientras recupera la casa donde creció.' },
  { idPelicula: -5, titulo: 'Zona de impacto', genero: 'Aventura', duracion: 111, clasificacion: '+12', sinopsis: 'Un equipo debe cruzar la ciudad antes de que se cierre la última salida.' },
]

const PRODUCTOS_DEMO: Producto[] = [
  { idProducto: -1, nombre: 'Popcorn Salado Grande', categoria: 'Popcorn', precio: 20, stock: 65, estado: 'ACTIVO' },
  { idProducto: -2, nombre: 'Hot Dog Especial CinemaHub', categoria: 'Snacks', precio: 16, stock: 14, estado: 'ACTIVO' },
  { idProducto: -3, nombre: 'Combo Dúo Clásico', categoria: 'Combos', precio: 36.5, stock: 45, estado: 'ACTIVO' },
  { idProducto: -4, nombre: 'Nachos con queso', categoria: 'Snacks', precio: 18, stock: 27, estado: 'ACTIVO' },
]

const FUNCIONES_DEMO = (pelicula: Pelicula): Funcion[] => [
  { idFuncion: -100 - Math.abs(pelicula.idPelicula), pelicula, sala: { idSala: -1, nombre: 'Sala 3' }, inicio: new Date(Date.now() + 3_600_000).toISOString(), formato: '2D', tarifaBase: 16, estado: 'PROGRAMADA' },
  { idFuncion: -200 - Math.abs(pelicula.idPelicula), pelicula, sala: { idSala: -2, nombre: 'Sala 1' }, inicio: new Date(Date.now() + 5_400_000).toISOString(), formato: 'IMAX', tarifaBase: 16, estado: 'PROGRAMADA' },
  { idFuncion: -300 - Math.abs(pelicula.idPelicula), pelicula, sala: { idSala: -3, nombre: 'Sala 2' }, inicio: new Date(Date.now() + 25 * 3_600_000).toISOString(), formato: '3D', tarifaBase: 16, estado: 'PROGRAMADA' },
]

const BUTACAS_DEMO: Butaca[] = ['A', 'B', 'C', 'D', 'E', 'F'].flatMap((fila, f) => Array.from({ length: 10 }, (_, n) => ({
  idAsiento: f * 10 + n + 1,
  fila,
  numero: n + 1,
  tipo: f === 0 ? 'PREFERENCIAL' : 'GENERAL',
  estado: (f === 1 && (n === 3 || n === 4)) || (f === 3 && n === 7) ? 'OCUPADO' : 'DISPONIBLE',
})))

const dinero = (valor: number) => new Intl.NumberFormat('es-PE', { style: 'currency', currency: 'PEN' }).format(valor)
const fechaHora = (valor: string) => new Intl.DateTimeFormat('es-PE', { weekday: 'short', hour: '2-digit', minute: '2-digit' }).format(new Date(valor))
const hora = (valor: string) => new Intl.DateTimeFormat('es-PE', { hour: '2-digit', minute: '2-digit' }).format(new Date(valor))

function App() {
  const [peliculas, setPeliculas] = useState<Pelicula[]>(PELICULAS_DEMO)
  const [productos, setProductos] = useState<Producto[]>(PRODUCTOS_DEMO)
  const [perfil, setPerfil] = useState<Perfil | null>(null)
  const [modoDemo, setModoDemo] = useState(true)
  const [mensajeDemo, setMensajeDemo] = useState('Vista previa con datos de ejemplo')
  const [paso, setPaso] = useState<Paso | null>(null)
  const [pelicula, setPelicula] = useState<Pelicula | null>(null)
  const [funcion, setFuncion] = useState<Funcion | null>(null)
  const [funciones, setFunciones] = useState<Funcion[]>([])
  const [asientos, setAsientos] = useState<Butaca[]>([])
  const [seleccionados, setSeleccionados] = useState<number[]>([])
  const [categorias, setCategorias] = useState<Record<number, string>>({})
  const [tarifas, setTarifas] = useState<Tarifa[]>([])
  const [tokenReserva, setTokenReserva] = useState('')
  const [venceReserva, setVenceReserva] = useState<number | null>(null)
  const [segundos, setSegundos] = useState(0)
  const [cantidades, setCantidades] = useState<Record<number, number>>({})
  const [idPedido, setIdPedido] = useState<number | null>(null)
  const [metodo, setMetodo] = useState<Metodo>('YAPE')
  const [compra, setCompra] = useState<CompraEntrada | null>(null)
  const [alerta, setAlerta] = useState('')
  const [busqueda, setBusqueda] = useState('')
  const [genero, setGenero] = useState('Todos')
  const [vista, setVista] = useState<'inicio' | 'entradas'>('inicio')
  const [historial, setHistorial] = useState<HistorialVenta[]>([])
  const [cargando, setCargando] = useState(false)
  const [modalAcceso, setModalAcceso] = useState(false)
  const [modoRegistro, setModoRegistro] = useState(false)
  const [correo, setCorreo] = useState('')
  const [contrasena, setContrasena] = useState('')
  const [registro, setRegistro] = useState({ nombre: '', apellido: '', tipoDocumento: 'DNI', numeroDocumento: '', telefono: '', nacionalidad: 'Peruana' })
  const [errorAcceso, setErrorAcceso] = useState('')
  const [errorDulceria, setErrorDulceria] = useState('')
  const [errorPagoDulceria, setErrorPagoDulceria] = useState('')

  useEffect(() => {
    let activa = true
    Promise.allSettled([api.cartelera(), api.productos()]).then(async ([peliculasResult, productosResult]) => {
      if (!activa) return
      const hayBackend = peliculasResult.status === 'fulfilled' || productosResult.status === 'fulfilled'
      const peliculasReales = peliculasResult.status === 'fulfilled' ? peliculasResult.value : []
      const productosReales = productosResult.status === 'fulfilled' ? productosResult.value : []
      setPeliculas(peliculasResult.status === 'fulfilled' ? peliculasReales : PELICULAS_DEMO)
      setProductos(productosResult.status === 'fulfilled' ? productosReales : PRODUCTOS_DEMO)
      if (hayBackend) {
        setModoDemo(false)
        setMensajeDemo('Conectado al backend local')
        try { setPerfil(await api.perfil()) } catch { setPerfil(null) }
      } else {
        setModoDemo(true)
        setMensajeDemo('Vista previa con datos de ejemplo · inicia el backend para conectar la API')
      }
    })
    return () => { activa = false }
  }, [])

  useEffect(() => {
    if (!venceReserva || !paso || paso < 3 || paso > 5) return
    const actualizar = () => setSegundos(Math.max(0, Math.ceil((venceReserva - Date.now()) / 1000)))
    actualizar()
    const temporizador = window.setInterval(actualizar, 1000)
    return () => window.clearInterval(temporizador)
  }, [venceReserva, paso])

  const seleccionActual = useMemo(() => asientos.filter(a => seleccionados.includes(a.idAsiento)), [asientos, seleccionados])
  const totalEntradas = seleccionActual.reduce((suma, a) => suma + precioTarifa(categorias[a.idAsiento] ?? 'ADULTO'), 0)
  const totalDulceria = productos.reduce((suma, p) => suma + (cantidades[p.idProducto] ?? 0) * p.precio, 0)
  const total = totalEntradas + totalDulceria
  const peliculasFiltradas = peliculas.filter(p => (genero === 'Todos' || p.genero?.toLowerCase() === genero.toLowerCase()) && p.titulo.toLowerCase().includes(busqueda.toLowerCase()))
  const generos = ['Todos', ...Array.from(new Set(peliculas.map(p => p.genero).filter((g): g is string => Boolean(g))))]

  function precioTarifa(clave: string) {
    return tarifas.find(t => t.categoria === clave)?.precio ?? CATEGORIAS.find(t => t.clave === clave)?.precio ?? 16
  }

  async function abrirFunciones(p: Pelicula) {
    setPelicula(p)
    setFuncion(null)
    setAlerta('')
    setPaso(2)
    if (p.idPelicula < 0 || modoDemo) {
      setFunciones(FUNCIONES_DEMO(p))
      setTarifas([])
      return
    }
    setCargando(true)
    try {
      const todas = await api.funciones()
      const suyas = todas.filter(f => f.pelicula?.idPelicula === p.idPelicula)
      setFunciones(suyas.length ? suyas : FUNCIONES_DEMO(p))
      if (!suyas.length) setAlerta('No hay funciones publicadas para esta película; se muestran horarios de demostración.')
    } catch {
      setFunciones(FUNCIONES_DEMO(p))
      setAlerta('No se pudo consultar el backend. Se muestran horarios de demostración.')
    } finally { setCargando(false) }
  }

  async function elegirFuncion(f: Funcion) {
    setFuncion(f)
    setSeleccionados([])
    setCategorias({})
    setTokenReserva('')
    setVenceReserva(null)
    setIdPedido(null)
    setCantidades({})
    setCompra(null)
    if (f.idFuncion < 0 || modoDemo) {
      setAsientos(BUTACAS_DEMO)
      setTarifas([])
      setPaso(3)
      return
    }
    setCargando(true)
    try {
      const [disponibles, sala, tarifasFuncion] = await Promise.all([
        api.asientosDisponibles(f.idFuncion),
        api.asientosSala(f.sala.idSala),
        api.tarifas(f.idFuncion),
      ])
      const ids = new Set(disponibles.map(a => a.idAsiento))
      setAsientos(sala.map(a => ({ ...a, estado: ids.has(a.idAsiento) ? 'DISPONIBLE' : 'OCUPADO' })))
      setTarifas(tarifasFuncion)
      setPaso(3)
    } catch (error) {
      setAsientos(BUTACAS_DEMO)
      setTarifas([])
      setAlerta(`${error instanceof Error ? error.message : 'No se pudo cargar el mapa'}. Se muestra un mapa de ejemplo.`)
      setPaso(3)
    } finally { setCargando(false) }
  }

  function cambiarButaca(id: number) {
    const asiento = asientos.find(a => a.idAsiento === id)
    if (!asiento || asiento.estado !== 'DISPONIBLE') return
    setSeleccionados(actuales => {
      if (actuales.includes(id)) {
        setCategorias(previas => { const siguiente = { ...previas }; delete siguiente[id]; return siguiente })
        return actuales.filter(x => x !== id)
      }
      setCategorias(previas => ({ ...previas, [id]: 'ADULTO' }))
      return [...actuales, id]
    })
  }

  async function reservarYContinuar() {
    if (!funcion || seleccionados.length === 0) { setAlerta('Selecciona al menos una butaca para continuar.'); return }
    if (!esDemo && !perfil?.idCliente) { setModalAcceso(true); setAlerta('Inicia sesión para reservar tus butacas.'); return }
    setAlerta('')
    if (esDemo) {
      setTokenReserva(`DEMO-${crypto.randomUUID()}`)
      setVenceReserva(Date.now() + 15 * 60_000)
      setPaso(4)
      return
    }
    setCargando(true)
    try {
      if (tokenReserva) await api.cancelarReserva(funcion.idFuncion, tokenReserva).catch(() => undefined)
      const reserva = await api.reservar(funcion.idFuncion, seleccionados)
      setTokenReserva(reserva.tokenReserva)
      setVenceReserva(new Date(reserva.venceReserva).getTime())
      setPaso(4)
    } catch (error) { setAlerta(error instanceof Error ? error.message : 'No se pudo reservar. Actualiza la disponibilidad.') }
    finally { setCargando(false) }
  }

  async function continuarAPago() {
    const items = productos.filter(p => (cantidades[p.idProducto] ?? 0) > 0).map(p => ({ idProducto: p.idProducto, cantidad: cantidades[p.idProducto] }))
    setErrorDulceria('')
    if (!items.length) {
      if (idPedido && !esDemo) await api.cancelarCarrito(idPedido).catch(() => undefined)
      setIdPedido(null)
      setPaso(5)
      return
    }
    if (!esDemo && !perfil?.idCliente) { setModalAcceso(true); setErrorDulceria('Inicia sesión para guardar tu pedido.'); return }
    setCargando(true)
    try {
      if (esDemo) setIdPedido(-1)
      else if (idPedido) await api.actualizarCarrito(idPedido, items)
      else {
        const pedido = await api.crearCarrito(perfil!.idCliente!, items)
        setIdPedido(pedido.idPedido)
      }
      setPaso(5)
    } catch (error) { setErrorDulceria(error instanceof Error ? error.message : 'No se pudo guardar el carrito.') }
    finally { setCargando(false) }
  }

  async function omitirDulceria() {
    setCantidades({})
    setErrorDulceria('')
    if (idPedido && idPedido > 0 && !esDemo) await api.cancelarCarrito(idPedido).catch(() => undefined)
    setIdPedido(null)
    setPaso(5)
  }

  async function confirmarCompra() {
    if (!funcion || seleccionados.length === 0 || segundos === 0) { setAlerta('La reserva venció. Vuelve al mapa y reserva tus butacas nuevamente.'); setPaso(3); return }
    setAlerta('')
    setErrorPagoDulceria('')
    setCargando(true)
    try {
      if (esDemo) {
        const entradas = seleccionActual.map(a => ({ idEntrada: a.idAsiento, codigoQr: `DEMO-${crypto.randomUUID()}`, idAsiento: a.idAsiento, fila: a.fila, numero: a.numero, categoriaTarifa: categorias[a.idAsiento] ?? 'ADULTO', precio: precioTarifa(categorias[a.idAsiento] ?? 'ADULTO') }))
        setCompra({ idComprobante: 9001, tipoComprobante: 'BOLETA', serie: 'B001', numero: '0000009001', subtotal: totalEntradas, descuento: 0, montoTotal: totalEntradas, pago: { idPago: 1, metodo, estado: 'APROBADO (DEMO)', monto: totalEntradas, fechaPago: new Date().toISOString(), referenciaExterna: 'DEMO' }, entradas })
        setPaso(6)
        return
      }
      const venta = await api.comprarEntradas({
        idCliente: perfil!.idCliente,
        idFuncion: funcion.idFuncion,
        entradas: seleccionActual.map(a => ({ idAsiento: a.idAsiento, categoriaTarifa: categorias[a.idAsiento] ?? 'ADULTO' })),
        metodoPago: metodo,
        tokenReserva,
      })
      setCompra(venta)
      if (idPedido && idPedido > 0) {
        try { await api.confirmarCarrito(idPedido, metodo) }
        catch (error) { setErrorPagoDulceria(error instanceof Error ? error.message : 'Las entradas se confirmaron, pero no se confirmó el pedido de dulcería.') }
      }
      setPaso(6)
    } catch (error) { setAlerta(error instanceof Error ? error.message : 'No se pudo confirmar la compra.') }
    finally { setCargando(false) }
  }

  async function cerrarFlujo() {
    if (funcion && tokenReserva && funcion.idFuncion > 0) await api.cancelarReserva(funcion.idFuncion, tokenReserva).catch(() => undefined)
    if (idPedido && idPedido > 0 && paso !== 6) await api.cancelarCarrito(idPedido).catch(() => undefined)
    setPaso(null); setPelicula(null); setFuncion(null); setTokenReserva(''); setVenceReserva(null); setIdPedido(null); setAlerta('')
  }

  async function abrirHistorial() {
    setVista('entradas')
    if (!perfil?.idCliente) { setModalAcceso(true); return }
    try { setHistorial(await api.historial(perfil.idCliente)) }
    catch (error) { setAlerta(error instanceof Error ? error.message : 'No se pudo cargar el historial.') }
  }

  async function guardarAcceso(evento: React.FormEvent) {
    evento.preventDefault(); setErrorAcceso('')
    try {
      if (modoRegistro) {
        await solicitar('/api/autenticacion/registro', { method: 'POST', body: JSON.stringify({ correo, contrasena, ...registro }) })
      }
      await api.iniciarSesion(correo, contrasena)
      const nuevoPerfil = await api.perfil()
      setPerfil(nuevoPerfil)
      setModalAcceso(false)
      setContrasena('')
      if (vista === 'entradas' && nuevoPerfil.idCliente) setHistorial(await api.historial(nuevoPerfil.idCliente))
    } catch (error) { setErrorAcceso(error instanceof Error ? error.message : 'No se pudo iniciar sesión.') }
  }

  async function salir() {
    if (!modoDemo) await api.cerrarSesion().catch(() => undefined)
    setPerfil(null)
  }

  const esDemo = modoDemo || Boolean(funcion && funcion.idFuncion < 0)
  const posterClass = (index: number) => `poster-art poster-art-${index % 5}`

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand"><span className="brand-mark">C</span><span>Cinema<span>Hub</span></span></div>
        <div className="branch">CinemaHub · Trujillo</div>
        <label className="search-box"><span>⌕</span><input value={busqueda} onChange={e => setBusqueda(e.target.value)} placeholder="Buscar películas..." /></label>
        <nav className="main-nav">
          <button className={vista === 'inicio' ? 'active' : ''} onClick={() => setVista('inicio')}><span>⌂</span>Inicio</button>
          <button onClick={() => setVista('inicio')}><span>▦</span>Películas</button>
          <button className={vista === 'entradas' ? 'active' : ''} onClick={abrirHistorial}><span>▤</span>Mis Entradas</button>
          <button onClick={() => perfil ? setModalAcceso(true) : setModalAcceso(true)}><span>♙</span>Mi Perfil</button>
          <button onClick={() => setAlerta('La configuración de perfil estará disponible en el módulo de cuenta.')}><span>⚙</span>Configuración</button>
        </nav>
        <section className="genre-list">
          <div className="side-label">GÉNEROS</div>
          {generos.map(g => <button key={g} className={genero === g ? 'genre-active' : ''} onClick={() => { setGenero(g); setVista('inicio') }}>{g}</button>)}
        </section>
        <div className="sidebar-bottom">
          <div className="profile-card">
            <div className="avatar">{perfil?.nombre?.slice(0, 1).toUpperCase() ?? 'C'}</div>
            <div className="profile-label"><strong>{perfil ? `${perfil.nombre} ${perfil.apellido}` : 'cliente'}</strong><span>{perfil?.rol ?? (modoDemo ? 'Vista demo' : 'Inicia sesión')}</span></div>
            {perfil ? <button className="signout" onClick={salir}>Cerrar sesión</button> : <button className="signout" onClick={() => setModalAcceso(true)}>Iniciar sesión</button>}
          </div>
        </div>
      </aside>

      <main className="main-content">
        <div className="mobile-brand"><span className="brand-mark">C</span> Cinema<span>Hub</span></div>
        {mensajeDemo && <div className={`connection-note ${modoDemo ? 'demo-note' : ''}`}><span className="connection-dot" />{mensajeDemo}</div>}
        {alerta && !paso && <div className="toast-error">{alerta}<button onClick={() => setAlerta('')}>×</button></div>}

        {vista === 'inicio' ? (
          <>
            <section className="hero-banner">
              <div className="hero-backdrop" />
              <div className="hero-copy">
                <div className="movie-meta"><span className="star">★</span> 8.5 <i /> {peliculas[0]?.genero ?? 'Acción'}</div>
                <h1>{peliculas[0]?.titulo ?? 'CinemaHub'}</h1>
                <div className="hero-details"><span>◷ {peliculas[0]?.duracion ?? 128} min</span><span>▣ En Cartelera</span></div>
                <p>{peliculas[0]?.sinopsis ?? 'Vive la experiencia de cine en CinemaHub Trujillo.'}</p>
                <div className="hero-actions"><button className="primary-button" onClick={() => peliculas[0] && abrirFunciones(peliculas[0])}>Comprar entradas</button><button className="light-button" onClick={() => peliculas[0] && abrirFunciones(peliculas[0])}>Ver detalles</button></div>
              </div>
              <div className="hero-badge">ESTRENO<br /><strong>EXCLUSIVO</strong></div>
            </section>
            <div className="catalog-heading"><div><span className="eyebrow">HOY EN CINEMAHUB</span><h2>En Cartelera</h2></div><span className="catalog-count">{peliculasFiltradas.length} películas</span></div>
            {peliculasFiltradas.length ? <section className="movie-grid">
              {peliculasFiltradas.map((p, i) => <article className="movie-card" key={p.idPelicula}>
                <button className={`poster ${posterClass(i)}`} onClick={() => abrirFunciones(p)} aria-label={`Ver horarios de ${p.titulo}`}>
                  {p.poster ? <img src={p.poster} alt={`Afiche de ${p.titulo}`} /> : <div className="poster-illustration"><span>{['◈', '✦', '◉', '✿', '⬡'][i % 5]}</span><small>CINEMAHUB ORIGINAL</small></div>}
                  <span className="rating">★ {(8.5 + ((i * 7) % 6) / 10).toFixed(1)}</span>
                  <span className="poster-classification">{p.clasificacion ?? '+14'}</span>
                </button>
                <div className="movie-card-info"><div><h3>{p.titulo}</h3><p>{p.genero ?? 'Cine'} · {p.duracion ?? 110} min</p></div><button onClick={() => abrirFunciones(p)} aria-label={`Comprar ${p.titulo}`} className="round-buy">›</button></div>
              </article>)}
            </section> : <div className="empty-state"><span>▧</span><h3>No hay películas con esos filtros</h3><p>Prueba otra búsqueda o selecciona otro género.</p><button className="secondary-button" onClick={() => { setGenero('Todos'); setBusqueda('') }}>Limpiar filtros</button></div>}
            <section className="home-promo"><div><span className="eyebrow">TU EXPERIENCIA CINEMAHUB</span><h2>Una buena historia<br />se disfruta mejor en pantalla grande.</h2><p>Elige tu función, encuentra tus butacas y completa tu visita con tus productos favoritos.</p></div><button className="outline-button" onClick={() => peliculas[1] && abrirFunciones(peliculas[1])}>Explorar cartelera <span>→</span></button></section>
          </>
        ) : <Historial historial={historial} perfil={perfil} volver={() => setVista('inicio')} />}
      </main>

      {paso && <div className="modal-backdrop" onMouseDown={e => { if (e.target === e.currentTarget && paso !== 6) void cerrarFlujo() }}>
        <section className={`purchase-modal step-${paso}`} role="dialog" aria-modal="true" aria-label="Compra de entradas">
          <button className="modal-close" onClick={() => void cerrarFlujo()} aria-label="Cerrar">×</button>
          {(paso >= 3 && paso <= 5 && !esDemo) && <div className="reservation-timer">Reserva de 15 minutos · vence en {Math.floor(segundos / 60)}:{String(segundos % 60).padStart(2, '0')}</div>}
          <div className="modal-movie-title">{pelicula?.titulo}</div>
          <div className="modal-movie-subtitle">{pelicula?.genero} · {pelicula?.duracion} min {funcion ? `· ${funcion.sala.nombre}` : ''}</div>
          <div className="step-progress"><span className={paso >= 2 ? 'current' : ''}>Función</span><i /><span className={paso >= 3 ? 'current' : ''}>Butacas</span><i /><span className={paso >= 4 ? 'current' : ''}>Dulcería</span><i /><span className={paso >= 5 ? 'current' : ''}>Pago</span></div>

          {paso === 2 && <div className="step-content function-step">
            <h2>Selecciona el horario para tu función</h2>
            <p className="muted">Elige una función para continuar con tus butacas.</p>
            {alerta && <div className="inline-warning">{alerta}</div>}
            {cargando ? <div className="loading-state">Buscando funciones…</div> : <div className="function-grid">{funciones.map(f => <button className="function-card" key={f.idFuncion} onClick={() => void elegirFuncion(f)}>
              <span className="function-date">{fechaHora(f.inicio).split(',')[0]}</span><strong>{hora(f.inicio)}</strong><span>{f.formato} · {f.sala.nombre}</span><small>Desde {dinero(f.tarifaBase || 16)}</small>
            </button>)}</div>}
          </div>}

          {paso === 3 && <div className="step-content seat-step">
            <div className="step-title-row"><div><h2>Seleccionar butacas</h2><p className="muted">{funcion ? `${fechaHora(funcion.inicio)} · ${funcion.formato} · ${funcion.sala.nombre}` : 'Elige tus lugares'}</p></div><button className="text-button" onClick={() => setPaso(2)}>← Horarios</button></div>
            <div className="seat-legend"><span><i className="legend-seat free" />Disponible</span><span><i className="legend-seat chosen" />Seleccionada</span><span><i className="legend-seat occupied" />Ocupada</span><span><i className="legend-seat preferred" />Preferencial</span></div>
            <div className="screen-curve"><span>PANTALLA</span></div>
            <div className="seat-map">{Array.from(new Set(asientos.map(a => a.fila))).sort().map(fila => <div className="seat-row" key={fila}><span className="row-label">{fila}</span>{asientos.filter(a => a.fila === fila).sort((a, b) => a.numero - b.numero).map(a => {
              const ocupado = a.estado !== 'DISPONIBLE'
              const elegido = seleccionados.includes(a.idAsiento)
              return <button key={a.idAsiento} className={`seat ${ocupado ? 'occupied' : ''} ${elegido ? 'selected' : ''} ${a.tipo === 'PREFERENCIAL' ? 'preferential' : ''}`} disabled={ocupado} onClick={() => cambiarButaca(a.idAsiento)} title={`${fila}${a.numero} · ${ocupado ? 'Ocupada' : 'Disponible'}`}>{fila}{a.numero}</button>
            })}</div>)}</div>
            <div className="seat-category-list">{seleccionActual.map(a => <label className="seat-category" key={a.idAsiento}><span>Butaca {a.fila}{a.numero}</span><select value={categorias[a.idAsiento] ?? 'ADULTO'} onChange={e => setCategorias(c => ({ ...c, [a.idAsiento]: e.target.value }))}>{CATEGORIAS.map(cat => <option value={cat.clave} key={cat.clave}>{cat.nombre} · {dinero(precioTarifa(cat.clave))}</option>)}</select></label>)}</div>
            <div className="modal-footer"><div><span>{seleccionados.length} {seleccionados.length === 1 ? 'butaca' : 'butacas'}</span><strong>{dinero(totalEntradas)}</strong></div><button className="primary-button" disabled={cargando || !seleccionados.length} onClick={() => void reservarYContinuar()}>{cargando ? 'Reservando…' : 'Continuar a Dulcería'} <span>→</span></button></div>
          </div>}

          {paso === 4 && <div className="step-content sweets-step">
            <div className="step-title-row"><div><h2>Productos de Dulcería</h2><p className="muted">Agrega productos o continúa directamente al pago.</p></div><button className="text-button" onClick={() => setPaso(3)}>← Butacas</button></div>
            {errorDulceria && <div className="inline-warning">{errorDulceria}</div>}
            <div className="product-list">{productos.map(p => <div className="product-row" key={p.idProducto}><div className={`product-thumb product-thumb-${Math.abs(p.idProducto) % 4}`}><span>{p.categoria === 'Popcorn' ? '🍿' : p.categoria === 'Combos' ? '🥤' : '🌭'}</span></div><div className="product-copy"><strong>{p.nombre}</strong><span>{dinero(p.precio)} · Stock: {p.stock}</span></div><div className="quantity-control"><button disabled={!cantidades[p.idProducto]} onClick={() => setCantidades(c => ({ ...c, [p.idProducto]: Math.max(0, (c[p.idProducto] ?? 0) - 1) }))}>−</button><span>{cantidades[p.idProducto] ?? 0}</span><button disabled={(cantidades[p.idProducto] ?? 0) >= p.stock} onClick={() => setCantidades(c => ({ ...c, [p.idProducto]: (c[p.idProducto] ?? 0) + 1 }))}>+</button></div></div>)}</div>
            <div className="subtotal-row"><span>Productos de dulcería</span><strong>{dinero(totalDulceria)}</strong></div>
            <div className="modal-footer two-actions"><button className="dark-button" disabled={cargando} onClick={() => void omitirDulceria()}>Omitir dulcería</button><button className="primary-button" disabled={cargando} onClick={() => void continuarAPago()}>{cargando ? 'Guardando…' : `Continuar al Pago · ${dinero(total)}`}</button></div>
          </div>}

          {paso === 5 && <div className="step-content payment-step">
            <div className="step-title-row"><div><h2>Detalles de Pago</h2><p className="muted">Selecciona el medio de pago para continuar.</p></div><button className="text-button" onClick={() => setPaso(4)}>← Dulcería</button></div>
            {alerta && <div className="inline-warning">{alerta}</div>}
            {errorPagoDulceria && <div className="inline-warning">{errorPagoDulceria}</div>}
            <div className="payment-methods">{([{ id: 'TARJETA', title: 'Tarjeta', mark: '▰' }, { id: 'YAPE', title: 'Yape', mark: 'Y' }, { id: 'PLIN', title: 'Plin', mark: 'P' }] as const).map(m => <button key={m.id} className={metodo === m.id ? 'payment-choice chosen' : 'payment-choice'} onClick={() => setMetodo(m.id)}><span className={`payment-mark ${m.id.toLowerCase()}`}>{m.mark}</span>{m.title}</button>)}</div>
            {metodo === 'TARJETA' ? <div className="payment-fields"><label>Nombre del titular<input placeholder="Nombre como aparece en la tarjeta" /></label><label>Número de tarjeta<input inputMode="numeric" placeholder="0000 0000 0000 0000" maxLength={19} /></label><div className="field-pair"><label>Vencimiento<input placeholder="MM/AA" maxLength={5} /></label><label>CVV<input inputMode="numeric" placeholder="•••" maxLength={4} /></label></div></div> : <div className="payment-fields"><label>Celular asociado<input inputMode="numeric" placeholder="Ej. 9XX XXX XXX" maxLength={9} /></label><label>Código de operación<input placeholder="Código de operación (demo)" /></label></div>}
            <div className="simulation-note">Pago de demostración local. No se procesará ningún cargo.</div>
            <div className="order-summary"><h3>Resumen de compra</h3><div><span>{seleccionados.length} entradas</span><span>{dinero(totalEntradas)}</span></div>{totalDulceria > 0 && <div><span>Dulcería</span><span>{dinero(totalDulceria)}</span></div>}<div className="summary-total"><strong>Total</strong><strong>{dinero(total)}</strong></div></div>
            <div className="modal-footer two-actions"><button className="dark-button" onClick={() => void cerrarFlujo()}>Cancelar compra</button><button className="primary-button" disabled={cargando} onClick={() => void confirmarCompra()}>{cargando ? 'Confirmando…' : `Confirmar y Pagar · ${dinero(total)}`}</button></div>
          </div>}

          {paso === 6 && compra && <div className="step-content ticket-step">
            <div className="success-icon">✓</div><h2>¡Compra confirmada!</h2><p className="muted">Tu comprobante y código de acceso están listos.</p>
            <div className="ticket-receipt"><div className="ticket-summary"><strong>Comprobante: {compra.serie}-{compra.numero}</strong><span>Fecha: {new Intl.DateTimeFormat('es-PE', { dateStyle: 'long', timeStyle: 'short' }).format(new Date())}</span><span>{funcion?.sala.nombre} · {funcion?.formato}</span><span>Función: {funcion ? fechaHora(funcion.inicio) : ''}</span><span>Pago: {metodo} · {compra.pago.estado}</span><strong>Total: {dinero(compra.montoTotal)}</strong></div>
              <div className="ticket-list">{compra.entradas.map(e => <article className="ticket-item" key={e.idEntrada}><div className="ticket-text"><span className="ticket-kicker">ENTRADA DIGITAL</span><strong>Butaca {e.fila}{e.numero}</strong><span>{CATEGORIAS.find(c => c.clave === e.categoriaTarifa)?.nombre ?? e.categoriaTarifa} · {dinero(e.precio)}</span><code>{e.codigoQr}</code></div><div className="qr-frame"><QRCodeSVG value={e.codigoQr} size={142} bgColor="#ffffff" fgColor="#10101a" level="M" /><small>Presenta este código en puerta</small></div></article>)}</div>
              {errorPagoDulceria && <div className="inline-warning">Tus entradas están confirmadas. {errorPagoDulceria}</div>}
            </div>
            <div className="modal-footer two-actions"><button className="dark-button" onClick={() => { void cerrarFlujo(); setVista('inicio') }}>Volver al inicio</button><button className="primary-button" onClick={() => { void cerrarFlujo(); void abrirHistorial() }}>Ver mis entradas</button></div>
          </div>}
        </section>
      </div>}

      {modalAcceso && <div className="modal-backdrop access-backdrop" onMouseDown={e => { if (e.target === e.currentTarget) setModalAcceso(false) }}><form className="access-modal" onSubmit={guardarAcceso}>
        <button className="modal-close" type="button" onClick={() => setModalAcceso(false)}>×</button><div className="access-mark">C</div><h2>{modoRegistro ? 'Crea tu cuenta' : 'Bienvenido a CinemaHub'}</h2><p className="muted">{modoRegistro ? 'Regístrate para reservar y comprar tus entradas.' : 'Inicia sesión para continuar con tu compra.'}</p>
        {modoRegistro && <><div className="field-pair"><label>Nombre<input required value={registro.nombre} onChange={e => setRegistro({ ...registro, nombre: e.target.value })} /></label><label>Apellido<input required value={registro.apellido} onChange={e => setRegistro({ ...registro, apellido: e.target.value })} /></label></div><label>Tipo de documento<select value={registro.tipoDocumento} onChange={e => setRegistro({ ...registro, tipoDocumento: e.target.value })}><option>DNI</option><option>CE</option><option>Pasaporte</option></select></label><label>Número de documento<input required value={registro.numeroDocumento} onChange={e => setRegistro({ ...registro, numeroDocumento: e.target.value })} /></label><div className="field-pair"><label>Teléfono<input required value={registro.telefono} onChange={e => setRegistro({ ...registro, telefono: e.target.value })} /></label><label>Nacionalidad<input required value={registro.nacionalidad} onChange={e => setRegistro({ ...registro, nacionalidad: e.target.value })} /></label></div></>}
        <label>Correo electrónico<input type="email" required autoComplete="email" value={correo} onChange={e => setCorreo(e.target.value)} /></label><label>Contraseña<input type="password" minLength={8} required autoComplete={modoRegistro ? 'new-password' : 'current-password'} value={contrasena} onChange={e => setContrasena(e.target.value)} /></label>
        {errorAcceso && <div className="inline-warning">{errorAcceso}</div>}<button className="primary-button full-width" type="submit">{modoRegistro ? 'Crear cuenta e ingresar' : 'Iniciar sesión'}</button><button className="text-button full-width" type="button" onClick={() => { setModoRegistro(!modoRegistro); setErrorAcceso('') }}>{modoRegistro ? 'Ya tengo una cuenta' : 'Crear una cuenta'}</button>
      </form></div>}
    </div>
  )
}

function Historial({ historial, perfil, volver }: { historial: HistorialVenta[]; perfil: Perfil | null; volver: () => void }) {
  return <section className="history-page"><button className="text-button" onClick={volver}>← Volver a cartelera</button><span className="eyebrow">TU CUENTA</span><h1>Mis Entradas</h1><p className="muted">Hola {perfil?.nombre ?? 'cliente'}, aquí encontrarás tus compras y códigos de acceso.</p>
    {historial.length === 0 ? <div className="empty-state"><span>▤</span><h3>Aún no tienes compras</h3><p>Cuando compres entradas, aparecerán aquí.</p></div> : <div className="history-list">{historial.map(v => <article className="history-card" key={v.idComprobante}><header><div><span className="eyebrow">{v.tipoComprobante} · {v.serie}-{v.numero}</span><h2>{v.fechaEmision ? new Intl.DateTimeFormat('es-PE', { dateStyle: 'medium', timeStyle: 'short' }).format(new Date(v.fechaEmision)) : 'Compra CinemaHub'}</h2></div><strong>{dinero(v.montoTotal)}</strong></header>
      {v.entradas.map(e => <div className="history-line" key={e.idEntrada}><span>🎟 {e.pelicula} · {e.sala} · Butaca {e.fila}{e.numero}</span><code>{e.codigoQr}</code></div>)}
      {v.productos.map(p => <div className="history-line" key={`${v.idComprobante}-${p.idProducto}`}><span>🍿 {p.nombre} × {p.cantidad}</span><span>{dinero(p.subtotal)}</span></div>)}
      {v.pedidoDulceria && <div className="order-status">Pedido de dulcería: <strong>{v.pedidoDulceria.estado.replaceAll('_', ' ')}</strong></div>}
    </article>)}</div>}
  </section>
}

export default App

# CinemaHub API

Backend REST en Spring Boot 3.5 y Java 21, organizado por capas y con nombres de dominio en español. El modelo sigue las entidades y relaciones del diagrama ER; la interfaz web en Node podrá consumir `/api` y usar la cookie de sesión.

## Requisitos y ejecución

- JDK 21
- Maven 3.6.3 o posterior
- Docker Desktop (para PostgreSQL local)

```powershell
docker compose up -d
mvn spring-boot:run
```

La API queda en `http://localhost:8080`. La base usa el contenedor `cinemahub-postgres`; sus valores locales predeterminados están en `compose.yaml`. Para otro entorno, configura `DB_URL`, `DB_USER` y `DB_PASSWORD`. Hibernate mantiene el esquema actualizado con `ddl-auto: update`, apropiado para desarrollo; antes de producción debe sustituirse por migraciones versionadas y una estrategia de esquema validado.

Al iniciar el backend se cargan datos de muestra si sus catálogos están vacíos: películas, salas, 50 asientos por sala, funciones para los próximos dos días, productos y las cuatro tarifas por función. La carga es idempotente y no borra ni reemplaza catálogos existentes. Los datos de películas y productos son ejemplos editables, no un catálogo oficial.

Para crear el primer administrador, define `CINEMAHUB_ADMIN_CORREO` y `CINEMAHUB_ADMIN_CONTRASENA` antes de iniciar la API. Si ambos valores están vacíos, el backend no crea una cuenta privilegiada; si el correo ya existe, no se modifica esa cuenta.

## API implementada

| Módulo | Rutas principales |
| --- | --- |
| Autenticación | `POST /api/autenticacion/registro`, `POST /api/autenticacion/inicio-sesion`, `POST /api/autenticacion/cerrar-sesion`, `GET /api/autenticacion/yo` |
| Cartelera | `GET /api/peliculas`, `GET /api/funciones`, `GET /api/funciones/{id}/asientos`, `GET /api/funciones/{id}/tarifas` |
| Ventas y reservas | `POST /api/ventas/funciones/{idFuncion}/reservas`, `POST /api/ventas/funciones/{idFuncion}/reservas/cancelar`, `POST /api/ventas/entradas` |
| Dulcería | `GET /api/productos`; crear, ver, editar, confirmar y cancelar carrito bajo `/api/ventas/dulceria/pedidos`; cola y acciones `preparar`/`entregar` en `/api/dulceria/pedidos` (dulcero o administrador) |
| Control de ingreso | `POST /api/ingresos/validar/{codigoQr}` (taquillero o administrador) |
| Administración | Alta de películas, salas, asientos, productos, funciones, personal y configuración de tarifas bajo `/api/administracion` (administrador) |
| Historial y reportes | `GET /api/clientes/{id}/historial` (dueño o administrador), `GET /api/reportes` (administrador) |
| Salud | `GET /actuator/health` |

La sesión de inicio se mantiene con cookie HTTP; las llamadas desde Node deben enviar credenciales. El CORS local admite `localhost:3000` y `localhost:5173`.

## Frontend web

La interfaz de compra está en `frontend/` y usa React con Vite. En una terminal inicia primero PostgreSQL y el backend desde la raíz:

```powershell
docker compose up -d
./mvnw.cmd spring-boot:run
```

En otra terminal inicia el frontend:

```powershell
cd frontend
npm install
npm run dev
```

Abre `http://localhost:5173`. Vite reenvía `/api` y `/actuator` al backend local en `http://localhost:8080`. Si la API no está disponible, la cartelera presenta datos demostrativos; para reservar, comprar y consultar entradas se necesita que el backend esté activo. La confirmación del pago es simulada y no envía datos financieros a una pasarela.

Para generar la versión de producción del frontend, desde `frontend/` ejecuta `npm run build`; los archivos quedan en `frontend/dist/`.

Después de agregar el inicializador de datos, reinicia el backend para ejecutar la carga. Si no aparecen registros, confirma que la aplicación apunta a `jdbc:postgresql://localhost:5432/cinemahub` (o revisa las variables `DB_URL`, `DB_USER`, `DB_PASSWORD`) y consulta la base y el esquema `public` del contenedor `cinemahub-postgres`.

En dulcería, `POST /api/ventas/dulceria/pedidos` crea un carrito `CARRITO` sin descontar inventario. `PUT /api/ventas/dulceria/pedidos/{idPedido}/items` reemplaza sus cantidades; `POST /api/ventas/dulceria/pedidos/{idPedido}/confirmar` valida el stock actual y confirma la venta. Si el stock bajó, responde `409` con `idProducto`, `cantidadSolicitada` y `cantidadDisponible`; el carrito se conserva para ajustar cantidades. `DELETE /api/ventas/dulceria/pedidos/{idPedido}` cancela el carrito sin afectar el inventario. Al confirmar, el stock se descuenta en la misma transacción, se emite comprobante y el pedido pasa a `PENDIENTE` para preparación.

Las tarifas predeterminadas por función son: `NINO` S/ 12.00, `ADULTO` S/ 16.00, `ADULTO_MAYOR` S/ 14.00 y `CONADIS` S/ 12.00. Al crear una función se asignan las cuatro tarifas; el campo `tarifaBase` de `Funcion` queda en S/ 16.00 como precio base de adulto. El administrador puede sobrescribir las cuatro en `PUT /api/administracion/funciones/{idFuncion}/tarifas`.

`GET /api/clientes/{id}/historial` devuelve cada venta con comprobante, pago, entradas (incluido QR), productos y estado del pedido de dulcería cuando corresponda. La respuesta de `POST /api/ventas/entradas` también es un DTO con los datos del comprobante, pago y entradas emitidas.

Para comprar entradas, primero reserva las butacas. La respuesta incluye `tokenReserva` y `venceReserva`; envía ese token en `POST /api/ventas/entradas`. Para liberar las butacas antes del vencimiento, envía `{"tokenReserva":"..."}` a `POST /api/ventas/funciones/{idFuncion}/reservas/cancelar`. Las reservas vencidas se liberan automáticamente y la consulta de disponibilidad las muestra como `DISPONIBLE`.

## Ejemplos

Registro:

```json
{
  "correo": "cliente@ejemplo.com",
  "contrasena": "cambiar-esta-clave",
  "nombre": "Ana",
  "apellido": "Pérez",
  "tipoDocumento": "DNI",
  "numeroDocumento": "12345678",
  "telefono": "999123456",
  "nacionalidad": "Peruana"
}
```

Reserva de butacas (se vence en 15 minutos):

```json
[12, 13]
```

Compra de entradas:

```json
{
  "idCliente": 1,
  "idFuncion": 3,
  "entradas": [
    { "idAsiento": 12, "categoriaTarifa": "ADULTO" },
    { "idAsiento": 13, "categoriaTarifa": "NINO" }
  ],
  "metodoPago": "TARJETA",
  "tokenReserva": "token-devuelto-por-el-endpoint-de-reserva"
}
```

El importe de cada entrada se calcula desde la categoría elegida. No se aplican descuentos promocionales y el campo `descuento` del comprobante queda en cero. El endpoint de administración permite cambiar las cuatro tarifas por función, enviando una vez cada categoría con su nuevo precio.

## Supuestos añadidos al diagrama

- `rol`, fechas de creación y versión optimista se agregan para habilitar autorización, auditoría básica y reducir colisiones cuando dos compras intentan ocupar el mismo asiento o stock.
- La reserva temporal dura 15 minutos, siguiendo la nota del diagrama de secuencia. Un asiento queda `VENDIDO` después de completar la transacción.
- `tokenReserva` se agrega a `FuncionAsiento` y se devuelve al reservar. El diagrama no asocia la reserva a un cliente o sesión; el token permite que solo quien reservó la butaca complete la compra dentro de los 15 minutos.
- El estado `CARRITO` y la tabla `DetallePedidoDulceria` permiten guardar y ajustar el pedido antes de confirmarlo. El diagrama ER vincula pedido y comprobante, pero no define líneas de pedido previas al comprobante; se agregan para representar el carrito del diagrama de secuencia y mantener la trazabilidad de precios.
- El cobro está simulado: se genera un pago `APROBADO` con referencia `SIM-*`. El diagrama muestra una pasarela externa prevista, pero no identifica proveedor ni credenciales; no se debe usar este adaptador para cobrar dinero real.
- La generación de QR usa UUID como token no predecible; la validación cambia la entrada de `EMITIDA` a `UTILIZADA`.
- Los endpoints de administración crean catálogos y al crear una función generan sus filas `FuncionAsiento` a partir de los asientos existentes de la sala.
- El modelo guarda usuario y cliente en tablas separadas y persiste permisos de empleado en `usuario.rol`, coherente con el ER y con las subclases del diagrama UML.
- La entidad `Tarifa` guarda el importe por función y categoría; la compra conserva la categoría y el precio aplicado en cada `Entrada`. El número del comprobante se genera a partir del ID secuencial de la base para evitar números aleatorios repetidos.

Roles admitidos: `CLIENTE`, `TAQUILLERO`, `ADMINISTRADOR` y `DULCERO`. El registro público solo crea clientes; las cuentas de personal se deben provisionar por un proceso administrativo controlado antes de exponer el sistema.

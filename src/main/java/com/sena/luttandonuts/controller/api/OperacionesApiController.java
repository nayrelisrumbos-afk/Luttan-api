package com.sena.luttandonuts.controller.api;

import com.sena.luttandonuts.exception.OperacionException;
import com.sena.luttandonuts.model.*;
import com.sena.luttandonuts.repository.*;
import com.sena.luttandonuts.service.*;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OperacionesApiController {

	private final PedidoService pedidoService;
	private final ProductoService productoService;
	private final InventarioService inventarioService;
	private final CajaService cajaService;

	private final PedidoRepository pedidos;
	private final DetallePedidoRepository detallesPedido;
	private final ClienteRepository clientes;
	private final UsuarioRepository usuarios;
	private final RolRepository roles;
	private final GastoRepository gastos;
	private final CajaRepository cajas;
	private final CategoriaProductoRepository categorias;
	private final ProductoRepository productos;
	private final MensajeContactoRepository mensajes;
	private final PagoRepository pagos;
	private final DomicilioRepository domicilios;
	private final MesaRepository mesas;

	// =========================================================================
	// 1. CHECKOUT TIENDA Y VENTAS POS
	// =========================================================================

	@SuppressWarnings("unchecked")
	@PostMapping("/pedidos/checkout")
	public Map<String, Object> checkout(@RequestBody Map<String, Object> body, HttpSession session) {
		Map<Integer, Integer> carrito = (Map<Integer, Integer>) session.getAttribute("carrito");
		if (carrito == null || carrito.isEmpty()) {
			throw new OperacionException("Agrega productos al pedido antes de confirmar.");
		}
		List<PedidoService.ItemSolicitud> items = carrito.entrySet().stream()
				.map(e -> new PedidoService.ItemSolicitud(e.getKey(), e.getValue())).toList();

		PedidoTipoPedidoEnum tipo = parsearTipoPedido(texto(body.get("tipo_pedido")));
		PagoMetodoPagoEnum metodo = parsearMetodoPago(texto(body.get("metodo_pago")));
		Integer idMesa = enteroOpcional(body.get("idMesa"));

		Pedido pedido = pedidoService.registrarPedido(
				new PedidoService.SolicitudPedido(tipo, null, texto(body.get("nombre")), texto(body.get("telefono")),
						texto(body.get("direccion")), texto(body.get("referencia_direccion")), idMesa, metodo,
						obtenerUsuarioSesionOAdmin(session), "Pedido web cliente", items));

		carrito.clear();
		return Map.of("ok", true, "idPedido", pedido.getIdPedido(), "total", pedido.getTotal());
	}

	@GetMapping("/ventas")
	public Map<String, Object> listarVentas() {
		List<Pedido> todos = pedidos.findAllByOrderByFechaDesc();
		Map<Integer, Cliente> mapaClientes = clientes.findAll().stream()
				.collect(Collectors.toMap(Cliente::getIdCliente, c -> c, (a, b) -> a));
		Map<Integer, String> nombresProd = productos.findAll().stream()
				.collect(Collectors.toMap(Producto::getIdProducto, Producto::getNombre, (a, b) -> a));
		Map<Integer, Integer> numerosMesa = mesas.findAll().stream()
				.collect(Collectors.toMap(Mesa::getIdMesa, Mesa::getNumero, (a, b) -> a));
		Map<Integer, Pago> mapaPagos = pagos.findAll().stream()
				.collect(Collectors.toMap(Pago::getIdPedido, p -> p, (a, b) -> b));
		Map<Integer, Domicilio> mapaDomicilios = domicilios.findAll().stream()
				.collect(Collectors.toMap(Domicilio::getIdPedido, d -> d, (a, b) -> b));

		List<Integer> ids = todos.stream().map(Pedido::getIdPedido).toList();
		Map<Integer, List<DetallePedido>> mapaDetalles = ids.isEmpty() ? Map.of()
				: detallesPedido.findByIdPedidoIn(ids).stream()
						.collect(Collectors.groupingBy(DetallePedido::getIdPedido));

		LocalDate hoy = LocalDate.now();
		LocalDate inicioSemana = hoy.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
		LocalDate inicioMes = hoy.withDayOfMonth(1);

		BigDecimal totalDia = BigDecimal.ZERO;
		BigDecimal totalSemana = BigDecimal.ZERO;
		BigDecimal totalMes = BigDecimal.ZERO;
		List<Map<String, Object>> lista = new ArrayList<>();

		for (Pedido p : todos) {
			LocalDate f = p.getFecha().toLocalDate();
			boolean activo = p.getEstado() != PedidoEstadoEnum.CANCELADO;
			if (activo) {
				if (f.equals(hoy))
					totalDia = totalDia.add(p.getTotal());
				if (!f.isBefore(inicioSemana))
					totalSemana = totalSemana.add(p.getTotal());
				if (!f.isBefore(inicioMes))
					totalMes = totalMes.add(p.getTotal());
			}
			List<DetallePedido> dets = mapaDetalles.getOrDefault(p.getIdPedido(), List.of());
			int cantidadItems = dets.stream().mapToInt(DetallePedido::getCantidad).sum();
			Cliente cli = p.getIdCliente() != null ? mapaClientes.get(p.getIdCliente()) : null;
			Pago pago = mapaPagos.get(p.getIdPedido());
			Domicilio dom = mapaDomicilios.get(p.getIdPedido());

			List<Map<String, Object>> itemsDetalle = new ArrayList<>();
			for (DetallePedido dItem : dets) {
				Map<String, Object> itemMap = new LinkedHashMap<>();
				itemMap.put("idProducto", dItem.getIdProducto());
				itemMap.put("nombre", nombresProd.getOrDefault(dItem.getIdProducto(), "Producto"));
				itemMap.put("cantidad", dItem.getCantidad());
				itemMap.put("precio", dItem.getPrecio());
				itemMap.put("subtotal", dItem.getSubtotal());
				itemsDetalle.add(itemMap);
			}

			Map<String, Object> row = new LinkedHashMap<>();
			row.put("idPedido", p.getIdPedido());
			row.put("numero", "#V-" + String.format("%04d", p.getIdPedido()));
			row.put("idCliente", p.getIdCliente());
			row.put("cliente", cli != null ? cli.getNombre() : (dom != null && dom.getDestinatario() != null && !dom.getDestinatario().isBlank() ? dom.getDestinatario() : "Cliente mostrador"));
			row.put("fecha", p.getFecha());
			row.put("cantidadItems", cantidadItems);
			row.put("tipoPedido", p.getTipoPedido().valor);
			row.put("idMesa", p.getIdMesa());
			row.put("mesa", p.getIdMesa() != null ? numerosMesa.get(p.getIdMesa()) : null);
			row.put("metodoPago", pago != null && pago.getMetodoPago() != null ? pago.getMetodoPago().valor : "Efectivo");
			row.put("direccion", dom != null ? dom.getDireccion() : null);
			row.put("referencia", dom != null ? dom.getReferenciaDireccion() : null);
			row.put("telefono", dom != null ? dom.getTelefono() : (cli != null ? cli.getTelefono() : null));
			row.put("observaciones", p.getObservaciones() != null ? p.getObservaciones() : "");
			row.put("total", p.getTotal());
			row.put("estado", p.getEstado().valor);
			row.put("items", itemsDetalle);
			lista.add(row);
		}

		Map<String, Object> res = new LinkedHashMap<>();
		res.put("ventasDia", totalDia);
		res.put("ventasSemana", totalSemana);
		res.put("ventasMes", totalMes);
		res.put("ventas", lista);
		return res;
	}

	@PostMapping("/ventas")
	public Map<String, Object> registrarVenta(@RequestBody Map<String, Object> body, HttpSession session) {
		Integer idProducto = enteroOpcional(body.get("idProducto"));
		int cantidad = entero(body.get("cantidad"), 1);
		if (idProducto == null || cantidad <= 0) {
			throw new OperacionException("Selecciona un producto y cantidad válida");
		}
		Integer idCliente = enteroOpcional(body.get("idCliente"));
		PedidoTipoPedidoEnum tipo = parsearTipoPedido(texto(body.get("tipo_pedido")));
		PagoMetodoPagoEnum metodo = parsearMetodoPago(texto(body.get("payment")));
		Integer idMesa = enteroOpcional(body.get("idMesa"));

		Pedido pedido = pedidoService
				.registrarPedido(new PedidoService.SolicitudPedido(tipo, idCliente, null, texto(body.get("telefono")),
						texto(body.get("direccion")), null, idMesa, metodo, obtenerUsuarioSesionOAdmin(session),
						"Venta POS", List.of(new PedidoService.ItemSolicitud(idProducto, cantidad))));

		return Map.of("ok", true, "idPedido", pedido.getIdPedido(), "total", pedido.getTotal());
	}

	// =========================================================================
	// 2. CLIENTES
	// =========================================================================

	@GetMapping("/clientes")
	public Map<String, Object> listarClientes() {
		List<Cliente> todos = clientes.findAllByOrderByFechaRegistroDesc();
		Map<Integer, List<Pedido>> pedidosPorCliente = pedidos.findAll().stream()
				.filter(p -> p.getIdCliente() != null && p.getEstado() != PedidoEstadoEnum.CANCELADO)
				.collect(Collectors.groupingBy(Pedido::getIdCliente));

		LocalDate inicioMes = LocalDate.now().withDayOfMonth(1);
		int nuevosMes = 0;
		int frecuentes = 0;
		List<Map<String, Object>> lista = new ArrayList<>();

		for (Cliente c : todos) {
			List<Pedido> pedCliente = pedidosPorCliente.getOrDefault(c.getIdCliente(), List.of());
			BigDecimal totalCompras = pedCliente.stream().map(Pedido::getTotal).reduce(BigDecimal.ZERO,
					BigDecimal::add);
			if (c.getFechaRegistro() != null && !c.getFechaRegistro().toLocalDate().isBefore(inicioMes)) {
				nuevosMes++;
			}
			if (pedCliente.size() >= 3 || c.getTipoCliente() == ClienteTipoClienteEnum.CORPORATIVO) {
				frecuentes++;
			}
			Map<String, Object> row = new LinkedHashMap<>();
			row.put("idCliente", c.getIdCliente());
			row.put("nombre", c.getNombre());
			row.put("correo", c.getCorreo() != null ? c.getCorreo() : "—");
			row.put("telefono", c.getTelefono() != null ? c.getTelefono() : "—");
			row.put("direccion", c.getDireccion() != null ? c.getDireccion() : "—");
			row.put("tipoCliente", c.getTipoCliente().valor);
			row.put("pedidosCount", pedCliente.size());
			row.put("totalCompras", totalCompras);
			row.put("estado", "Activo");
			row.put("fechaRegistro", c.getFechaRegistro());
			lista.add(row);
		}

		Map<String, Object> res = new LinkedHashMap<>();
		res.put("totalClientes", todos.size());
		res.put("nuevosMes", nuevosMes);
		res.put("frecuentes", frecuentes);
		res.put("clientes", lista);
		return res;
	}

	@GetMapping("/clientes/{id}")
	public Map<String, Object> detalleCliente(@PathVariable Integer id) {
		Cliente c = clientes.findById(id).orElseThrow(() -> new OperacionException("Cliente no encontrado"));
		List<Pedido> pedCliente = pedidos.findByIdClienteOrderByFechaDesc(id);
		Map<Integer, String> nombresProd = productos.findAll().stream()
				.collect(Collectors.toMap(Producto::getIdProducto, Producto::getNombre, (a, b) -> a));

		List<Integer> ids = pedCliente.stream().map(Pedido::getIdPedido).toList();
		Map<Integer, List<DetallePedido>> mapaDetalles = ids.isEmpty() ? Map.of()
				: detallesPedido.findByIdPedidoIn(ids).stream()
						.collect(Collectors.groupingBy(DetallePedido::getIdPedido));

		BigDecimal total = BigDecimal.ZERO;
		List<Map<String, Object>> historial = new ArrayList<>();
		for (Pedido p : pedCliente) {
			if (p.getEstado() != PedidoEstadoEnum.CANCELADO) {
				total = total.add(p.getTotal());
			}
			List<DetallePedido> dets = mapaDetalles.getOrDefault(p.getIdPedido(), List.of());
			String resumenProd = dets.stream()
					.map(d -> nombresProd.getOrDefault(d.getIdProducto(), "Producto") + " ×" + d.getCantidad())
					.collect(Collectors.joining(", "));
			Map<String, Object> h = new LinkedHashMap<>();
			h.put("idPedido", p.getIdPedido());
			h.put("numero", "#V-" + String.format("%04d", p.getIdPedido()));
			h.put("fecha", p.getFecha());
			h.put("productos", resumenProd.isEmpty() ? p.getTipoPedido().valor : resumenProd);
			h.put("total", p.getTotal());
			h.put("estado", p.getEstado().valor);
			historial.add(h);
		}

		Map<String, Object> res = new LinkedHashMap<>();
		res.put("idCliente", c.getIdCliente());
		res.put("nombre", c.getNombre());
		res.put("correo", c.getCorreo() != null ? c.getCorreo() : "—");
		res.put("telefono", c.getTelefono() != null ? c.getTelefono() : "—");
		res.put("direccion", c.getDireccion() != null ? c.getDireccion() : "—");
		res.put("fechaRegistro", c.getFechaRegistro());
		res.put("pedidosCount", pedCliente.size());
		res.put("totalCompras", total);
		res.put("historial", historial);
		return res;
	}

	@PostMapping("/clientes")
	@Transactional
	public Map<String, Object> crearCliente(@RequestBody Map<String, Object> body) {
		String nombre = texto(body.get("nombre"));
		if (nombre.isEmpty()) {
			throw new OperacionException("El nombre del cliente es obligatorio");
		}
		String correo = texto(body.get("correo"));
		if (!correo.isEmpty() && clientes.findByCorreoIgnoreCase(correo).isPresent()) {
			throw new OperacionException("Ya existe un cliente registrado con ese correo");
		}
		Cliente c = new Cliente();
		c.setNombre(nombre);
		c.setCorreo(correo.isEmpty() ? null : correo);
		c.setTelefono(texto(body.get("telefono")));
		c.setDireccion(texto(body.get("direccion")));
		c.setTipoCliente(
				"Corporativo".equalsIgnoreCase(texto(body.get("tipo_cliente"))) ? ClienteTipoClienteEnum.CORPORATIVO
						: ClienteTipoClienteEnum.NORMAL);
		c.setPuntosFidelidad(0);
		c.setFechaRegistro(LocalDateTime.now());
		Cliente guardado = clientes.save(c);
		return Map.of("ok", true, "idCliente", guardado.getIdCliente(), "nombre", guardado.getNombre());
	}

	// =========================================================================
	// 3. EMPLEADOS / USUARIOS
	// =========================================================================

	@GetMapping("/empleados")
	public Map<String, Object> listarEmpleados() {
		Map<Integer, String> mapaRoles = roles.findAll().stream()
				.collect(Collectors.toMap(Rol::getIdRol, Rol::getNombreRol, (a, b) -> a));

		List<Usuario> todos = usuarios.findAllByOrderByIdUsuarioAsc().stream()
				.filter(u -> !"Cliente".equalsIgnoreCase(mapaRoles.getOrDefault(u.getIdRol(), ""))).toList();

		long activos = todos.stream().filter(u -> u.getEstado() == UsuarioEstadoEnum.ACTIVO).count();
		long inactivos = todos.size() - activos;

		List<Map<String, Object>> lista = todos.stream().map(u -> {
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("idUsuario", u.getIdUsuario());
			m.put("usuario", u.getUsuario());
			m.put("nombre", u.getNombre());
			m.put("apellido", u.getApellido());
			m.put("nombreCompleto", (u.getNombre() + " " + u.getApellido()).trim());
			m.put("correo", u.getCorreo() != null ? u.getCorreo() : "—");
			m.put("cargo", mapaRoles.getOrDefault(u.getIdRol(), "Empleado"));
			m.put("fechaCreacion", u.getFechaCreacion());
			m.put("estado", u.getEstado().valor);
			return m;
		}).toList();

		return Map.of("total", todos.size(), "activos", activos, "inactivos", inactivos, "empleados", lista);
	}

	@GetMapping("/empleados/{id}")
	public Map<String, Object> obtenerEmpleado(@PathVariable Integer id) {
		Usuario u = usuarios.findById(id).orElseThrow(() -> new OperacionException("Empleado no encontrado"));
		String rolNombre = roles.findById(u.getIdRol()).map(Rol::getNombreRol).orElse("Empleado");
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("idUsuario", u.getIdUsuario());
		m.put("nombre", u.getNombre());
		m.put("apellido", u.getApellido());
		m.put("usuario", u.getUsuario());
		m.put("correo", u.getCorreo() != null ? u.getCorreo() : "");
		m.put("idRol", rolNombre);
		m.put("estado", u.getEstado().valor);
		return m;
	}

	@PostMapping("/empleados")
	@Transactional
	public Map<String, Object> crearEmpleado(@RequestBody Map<String, Object> body) {
		Usuario u = new Usuario();
		return guardarEmpleado(u, body, true);
	}

	@PutMapping("/empleados/{id}")
	@Transactional
	public Map<String, Object> actualizarEmpleado(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
		Usuario u = usuarios.findById(id).orElseThrow(() -> new OperacionException("Empleado no encontrado"));
		return guardarEmpleado(u, body, false);
	}

	private Map<String, Object> guardarEmpleado(Usuario u, Map<String, Object> body, boolean esNuevo) {
		String nombre = texto(body.get("nombre"));
		String apellido = texto(body.get("apellido"));
		String usuarioNom = texto(body.get("usuario"));
		String correo = texto(body.get("correo"));
		String pass = texto(body.get("contrasena"));
		if (nombre.isEmpty() || apellido.isEmpty() || usuarioNom.isEmpty() || correo.isEmpty()) {
			throw new OperacionException("Completa nombre, apellido, usuario y correo");
		}
		if (esNuevo && usuarios.findByUsuarioIgnoreCase(usuarioNom).isPresent()) {
			throw new OperacionException("El nombre de usuario ya existe");
		}
		if (esNuevo && usuarios.findByCorreoIgnoreCase(correo).isPresent()) {
			throw new OperacionException("El correo ya está registrado");
		}
		String rolSolicitado = texto(body.get("idRol"));
		String rolNombre = "Administrador".equalsIgnoreCase(rolSolicitado) ? "Administrador" : "Empleado";
		Rol rol = roles.findByNombreRolIgnoreCase(rolNombre)
				.orElseThrow(() -> new OperacionException("Rol no encontrado"));

		u.setNombre(nombre);
		u.setApellido(apellido);
		u.setUsuario(usuarioNom);
		u.setCorreo(correo);
		u.setIdRol(rol.getIdRol());
		u.setEstado("Inactivo".equalsIgnoreCase(texto(body.get("estado"))) ? UsuarioEstadoEnum.INACTIVO
				: UsuarioEstadoEnum.ACTIVO);
		if (!pass.isEmpty()) {
			u.setContrasenaHash(pass);
		} else if (esNuevo) {
			u.setContrasenaHash("Empleado123*");
		}
		if (u.getFechaCreacion() == null) {
			u.setFechaCreacion(LocalDateTime.now());
		}
		Usuario guardado = usuarios.save(u);
		return Map.of("ok", true, "idUsuario", guardado.getIdUsuario());
	}

	// =========================================================================
	// 4. GASTOS
	// =========================================================================

	@GetMapping("/gastos")
	public Map<String, Object> listarGastos() {
		List<Gasto> todos = gastos.findAllByOrderByFechaDesc();
		Map<Integer, String> mapaUsuarios = usuarios.findAll().stream().collect(
				Collectors.toMap(Usuario::getIdUsuario, u -> u.getNombre() + " " + u.getApellido(), (a, b) -> a));

		LocalDate hoy = LocalDate.now();
		LocalDate inicioSemana = hoy.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
		LocalDate inicioMes = hoy.withDayOfMonth(1);

		BigDecimal dia = BigDecimal.ZERO;
		BigDecimal semana = BigDecimal.ZERO;
		BigDecimal mes = BigDecimal.ZERO;
		List<Map<String, Object>> lista = new ArrayList<>();

		for (Gasto g : todos) {
			LocalDate f = g.getFecha().toLocalDate();
			if (f.equals(hoy))
				dia = dia.add(g.getValor());
			if (!f.isBefore(inicioSemana))
				semana = semana.add(g.getValor());
			if (!f.isBefore(inicioMes))
				mes = mes.add(g.getValor());

			Map<String, Object> m = new LinkedHashMap<>();
			m.put("idGasto", g.getIdGasto());
			m.put("fecha", g.getFecha());
			m.put("concepto", g.getDescripcion());
			m.put("tipo", g.getTipo());
			m.put("valor", g.getValor());
			m.put("responsable", mapaUsuarios.getOrDefault(g.getIdUsuario(), "Administradora"));
			lista.add(m);
		}

		return Map.of("gastosDia", dia, "gastosSemana", semana, "gastosMes", mes, "gastos", lista);
	}

	@PostMapping("/gastos")
	@Transactional
	public Map<String, Object> registrarGasto(@RequestBody Map<String, Object> body, HttpSession session) {
		String concepto = texto(body.get("concepto"));
		String desc = texto(body.get("descripcion"));
		String textoFinal = !concepto.isEmpty() && !desc.isEmpty() ? concepto + " — " + desc
				: !concepto.isEmpty() ? concepto : desc;
		if (textoFinal.isEmpty()) {
			throw new OperacionException("Ingresa el concepto del gasto");
		}
		BigDecimal valor = new BigDecimal(String.valueOf(body.get("valor")));
		if (valor.signum() <= 0) {
			throw new OperacionException("El valor del gasto debe ser mayor que cero");
		}
		String tipo = texto(body.get("tipo"));
		if (tipo.isEmpty())
			tipo = "Otros";

		LocalDateTime fecha = LocalDateTime.now();
		String fechaStr = texto(body.get("fecha"));
		if (!fechaStr.isEmpty()) {
			fecha = LocalDate.parse(fechaStr).atTime(LocalTime.now());
		}

		Integer usuarioId = obtenerUsuarioSesionOAdmin(session);
		Caja cajaAbierta = cajas.findFirstByEstadoOrderByFechaAperturaDesc(CajaEstadoEnum.ABIERTA).orElse(null);

		Gasto g = new Gasto();
		g.setDescripcion(textoFinal.length() > 200 ? textoFinal.substring(0, 200) : textoFinal);
		g.setValor(valor);
		g.setFecha(fecha);
		g.setTipo(tipo);
		g.setIdUsuario(usuarioId);
		g.setIdCaja(cajaAbierta != null ? cajaAbierta.getIdCaja() : null);
		gastos.save(g);

		if (cajaAbierta != null) {
			cajaAbierta.setTotalEgresos(cajaAbierta.getTotalEgresos().add(valor));
			cajas.save(cajaAbierta);
		}

		return Map.of("ok", true, "idGasto", g.getIdGasto());
	}

	// =========================================================================
	// 5. INVENTARIO Y CAJA
	// =========================================================================

	@GetMapping("/inventario")
	public Map<String, Object> listarInventario() {
		return inventarioService.listarInventario();
	}

	@PostMapping("/inventario/movimiento")
	public Map<String, Object> moverInventario(@RequestBody Map<String, Object> body, HttpSession session) {
		String claveItem = texto(body.get("idProducto"));
		String tipo = texto(body.get("tipo"));
		BigDecimal cantidad = new BigDecimal(String.valueOf(body.get("cantidad")));
		String observaciones = texto(body.get("observaciones"));
		return inventarioService.registrarMovimiento(claveItem, tipo, cantidad, observaciones,
				obtenerUsuarioSesionOAdmin(session));
	}

	@GetMapping("/caja/actual")
	public Map<String, Object> cajaActual() {
		return cajaService.obtenerResumenActual();
	}

	@PostMapping("/caja/abrir")
	public Map<String, Object> abrirCaja(@RequestBody(required = false) Map<String, Object> body, HttpSession session) {
		BigDecimal base = body != null && body.get("dineroBase") != null
				? new BigDecimal(String.valueOf(body.get("dineroBase")))
				: new BigDecimal("200000.00");
		Caja c = cajaService.abrirCaja(base, obtenerUsuarioSesionOAdmin(session));
		return Map.of("ok", true, "idCaja", c.getIdCaja());
	}

	@PostMapping("/caja/cerrar")
	public Map<String, Object> cerrarCaja(@RequestBody Map<String, Object> body) {
		BigDecimal contado = new BigDecimal(String.valueOf(body.get("dineroContado")));
		String obs = texto(body.get("observaciones"));
		Map<String, Object> res = new LinkedHashMap<>(cajaService.cerrarCaja(contado, obs));
		res.put("ok", true);
		return res;
	}

	// =========================================================================
	// 6. DASHBOARDS Y REPORTES
	// =========================================================================

	@GetMapping("/dashboard/admin")
	public Map<String, Object> dashboardAdmin() {
		LocalDate hoy = LocalDate.now();
		List<Pedido> todosPedidos = pedidos.findAllByOrderByFechaDesc();
		List<Gasto> todosGastos = gastos.findAllByOrderByFechaDesc();
		Map<Integer, Cliente> mapaClientes = clientes.findAll().stream()
				.collect(Collectors.toMap(Cliente::getIdCliente, c -> c, (a, b) -> a));

		BigDecimal ventasHoy = BigDecimal.ZERO;
		int pedidosHoy = 0;
		for (Pedido p : todosPedidos) {
			if (p.getEstado() != PedidoEstadoEnum.CANCELADO && p.getFecha().toLocalDate().equals(hoy)) {
				ventasHoy = ventasHoy.add(p.getTotal());
				pedidosHoy++;
			}
		}

		BigDecimal gastosHoy = BigDecimal.ZERO;
		int gastosHoyCount = 0;
		for (Gasto g : todosGastos) {
			if (g.getFecha().toLocalDate().equals(hoy)) {
				gastosHoy = gastosHoy.add(g.getValor());
				gastosHoyCount++;
			}
		}

		// Ventas por día de la semana (L-D)
		LocalDate lunes = hoy.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
		BigDecimal[] porDia = new BigDecimal[7];
		Arrays.fill(porDia, BigDecimal.ZERO);
		for (Pedido p : todosPedidos) {
			if (p.getEstado() == PedidoEstadoEnum.CANCELADO)
				continue;
			LocalDate f = p.getFecha().toLocalDate();
			if (!f.isBefore(lunes) && !f.isAfter(lunes.plusDays(6))) {
				int idx = f.getDayOfWeek().getValue() - 1;
				porDia[idx] = porDia[idx].add(p.getTotal());
			}
		}
		BigDecimal maxDia = Arrays.stream(porDia).max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
		List<Integer> semanaPorcentajes = Arrays
				.stream(porDia).map(
						v -> maxDia.signum() == 0 ? 15
								: Math.max(12,
										v.multiply(BigDecimal.valueOf(100))
												.divide(maxDia, 0, java.math.RoundingMode.HALF_UP).intValue()))
				.toList();

		// Distribución por categoría desde detallepedido
		Map<Integer, Producto> mapaProd = productos.findAll().stream()
				.collect(Collectors.toMap(Producto::getIdProducto, p -> p, (a, b) -> a));
		Map<Integer, String> mapaCat = categorias.findAll().stream().collect(
				Collectors.toMap(CategoriaProducto::getIdCategoria, CategoriaProducto::getNombre, (a, b) -> a));
		Map<String, Integer> conteoPorCat = new LinkedHashMap<>();
		for (DetallePedido d : detallesPedido.findAll()) {
			Producto prod = mapaProd.get(d.getIdProducto());
			String cat = prod != null ? mapaCat.getOrDefault(prod.getIdCategoria(), "Otras") : "Otras";
			conteoPorCat.merge(cat, d.getCantidad(), Integer::sum);
		}
		int totalUnidades = conteoPorCat.values().stream().mapToInt(Integer::intValue).sum();
		List<Map<String, Object>> categoriasResumen = new ArrayList<>();
		if (totalUnidades > 0) {
			conteoPorCat.forEach((k, v) -> categoriasResumen
					.add(Map.of("nombre", k, "porcentaje", Math.round((v * 100.0) / totalUnidades))));
		}

		List<Map<String, Object>> recientes = todosPedidos.stream().limit(5).map(p -> {
			Cliente c = p.getIdCliente() != null ? mapaClientes.get(p.getIdCliente()) : null;
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("numero", "#V-" + String.format("%04d", p.getIdPedido()));
			m.put("cliente", c != null ? c.getNombre() : "Cliente mostrador");
			m.put("total", p.getTotal());
			m.put("estado", p.getEstado().valor);
			return m;
		}).toList();

		@SuppressWarnings("unchecked")
		List<Map<String, Object>> pocoStock = ((List<Map<String, Object>>) inventarioService.listarInventario()
				.get("items")).stream()
				.filter(i -> "Stock bajo".equals(i.get("estado")) || "Sin stock".equals(i.get("estado"))).limit(5)
				.toList();

		Map<String, Object> res = new LinkedHashMap<>();
		res.put("ventasHoy", ventasHoy);
		res.put("gastosHoy", gastosHoy);
		res.put("gastosHoyCount", gastosHoyCount);
		res.put("gananciasHoy", ventasHoy.subtract(gastosHoy));
		res.put("pedidosHoy", pedidosHoy);
		res.put("semanaPorcentajes", semanaPorcentajes);
		res.put("hoyIndex", hoy.getDayOfWeek().getValue() - 1);
		res.put("categoriasResumen", categoriasResumen);
		res.put("pedidosRecientes", recientes);
		res.put("pocoStock", pocoStock);
		return res;
	}

	@GetMapping("/dashboard/empleado")
	public Map<String, Object> dashboardEmpleado() {
		LocalDate hoy = LocalDate.now();
		List<Pedido> todos = pedidos.findAllByOrderByFechaDesc();
		Map<Integer, Cliente> mapaClientes = clientes.findAll().stream()
				.collect(Collectors.toMap(Cliente::getIdCliente, c -> c, (a, b) -> a));

		int ventasHoyCount = 0;
		BigDecimal recaudadoHoy = BigDecimal.ZERO;
		long pendientes = 0;
		for (Pedido p : todos) {
			if (p.getEstado() == PedidoEstadoEnum.PENDIENTE || p.getEstado() == PedidoEstadoEnum.PREPARANDO) {
				pendientes++;
			}
			if (p.getEstado() != PedidoEstadoEnum.CANCELADO && p.getFecha().toLocalDate().equals(hoy)) {
				ventasHoyCount++;
				recaudadoHoy = recaudadoHoy.add(p.getTotal());
			}
		}

		Map<String, Object> caja = cajaService.obtenerResumenActual();
		List<Map<String, Object>> recientes = todos.stream().limit(5).map(p -> {
			Cliente c = p.getIdCliente() != null ? mapaClientes.get(p.getIdCliente()) : null;
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("numero", "#V-" + String.format("%04d", p.getIdPedido()));
			m.put("cliente", c != null ? c.getNombre() : "Cliente mostrador");
			m.put("fecha", p.getFecha());
			m.put("total", p.getTotal());
			return m;
		}).toList();

		@SuppressWarnings("unchecked")
		List<Map<String, Object>> pocoStock = ((List<Map<String, Object>>) inventarioService.listarInventario()
				.get("items")).stream()
				.filter(i -> "Stock bajo".equals(i.get("estado")) || "Sin stock".equals(i.get("estado"))).limit(5)
				.toList();

		Map<String, Object> res = new LinkedHashMap<>();
		res.put("ventasHoyCount", ventasHoyCount);
		res.put("recaudadoHoy", recaudadoHoy);
		res.put("cajaAbierta", caja.get("abierta"));
		res.put("cajaApertura", caja.get("fechaApertura"));
		res.put("pedidosPendientes", pendientes);
		res.put("ventasRecientes", recientes);
		res.put("pocoStock", pocoStock);
		return res;
	}

	@GetMapping("/reportes")
	public Map<String, Object> reportes(@RequestParam(required = false) String desde,
			@RequestParam(required = false) String hasta) {
		LocalDate fechaDesde = desde != null && !desde.isBlank() ? LocalDate.parse(desde) : null;
		LocalDate fechaHasta = hasta != null && !hasta.isBlank() ? LocalDate.parse(hasta) : null;

		List<Pedido> pedidosFiltrados = pedidos.findAllByOrderByFechaDesc().stream()
				.filter(p -> p.getEstado() != PedidoEstadoEnum.CANCELADO)
				.filter(p -> fechaDesde == null || !p.getFecha().toLocalDate().isBefore(fechaDesde))
				.filter(p -> fechaHasta == null || !p.getFecha().toLocalDate().isAfter(fechaHasta)).toList();

		List<Gasto> gastosFiltrados = gastos.findAllByOrderByFechaDesc().stream()
				.filter(g -> fechaDesde == null || !g.getFecha().toLocalDate().isBefore(fechaDesde))
				.filter(g -> fechaHasta == null || !g.getFecha().toLocalDate().isAfter(fechaHasta)).toList();

		BigDecimal totalVentas = pedidosFiltrados.stream().map(Pedido::getTotal).reduce(BigDecimal.ZERO,
				BigDecimal::add);
		BigDecimal totalGastos = gastosFiltrados.stream().map(Gasto::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);

		List<Integer> ids = pedidosFiltrados.stream().map(Pedido::getIdPedido).toList();
		List<DetallePedido> dets = ids.isEmpty() ? List.of() : detallesPedido.findByIdPedidoIn(ids);
		int productosVendidos = dets.stream().mapToInt(DetallePedido::getCantidad).sum();

		Map<Integer, String> nombresProd = productos.findAll().stream()
				.collect(Collectors.toMap(Producto::getIdProducto, Producto::getNombre, (a, b) -> a));
		Map<String, Integer> rankingMap = new HashMap<>();
		for (DetallePedido d : dets) {
			rankingMap.merge(nombresProd.getOrDefault(d.getIdProducto(), "Producto"), d.getCantidad(), Integer::sum);
		}
		int maxVendido = rankingMap.values().stream().max(Integer::compareTo).orElse(1);
		List<Map<String, Object>> topProductos = rankingMap.entrySet().stream()
				.sorted(Map.Entry.<String, Integer>comparingByValue().reversed()).limit(5)
				.map(e -> Map.<String, Object>of("nombre", e.getKey(), "unidades", e.getValue(), "porcentaje",
						Math.max(10, Math.round((e.getValue() * 100.0) / maxVendido))))
				.toList();

		// 4 semanas del mes actual
		LocalDate inicioMes = LocalDate.now().withDayOfMonth(1);
		BigDecimal[] semanas = { BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO };
		for (Pedido p : pedidosFiltrados) {
			LocalDate f = p.getFecha().toLocalDate();
			if (!f.isBefore(inicioMes)) {
				int s = Math.min(3, (f.getDayOfMonth() - 1) / 7);
				semanas[s] = semanas[s].add(p.getTotal());
			}
		}
		BigDecimal maxSem = Arrays.stream(semanas).max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
		List<Integer> barrasMes = Arrays
				.stream(semanas).map(
						v -> maxSem.signum() == 0 ? 15
								: Math.max(12,
										v.multiply(BigDecimal.valueOf(100))
												.divide(maxSem, 0, java.math.RoundingMode.HALF_UP).intValue()))
				.toList();

		Map<String, Object> res = new LinkedHashMap<>();
		res.put("totalVentas", totalVentas);
		res.put("totalGastos", totalGastos);
		res.put("ganancias", totalVentas.subtract(totalGastos));
		res.put("productosVendidos", productosVendidos);
		res.put("barrasMes", barrasMes);
		res.put("topProductos", topProductos);
		res.put("pedidosCount", pedidosFiltrados.size());
		res.put("gastosCount", gastosFiltrados.size());
		return res;
	}

	// =========================================================================
	// 7. MENSAJES DE CONTACTO Y MIGRACIÓN IDEMPOTENTE DESDE LOCALSTORAGE
	// =========================================================================

	@PostMapping("/mensajes")
	@Transactional
	public Map<String, Object> guardarMensaje(@RequestBody Map<String, Object> body) {
		String nombre = texto(body.get("nombre"));
		String correo = texto(body.get("correo"));
		String msg = texto(body.get("mensaje"));
		if (nombre.isEmpty() || correo.isEmpty() || msg.isEmpty()) {
			throw new OperacionException("Completa nombre, correo y mensaje");
		}
		MensajeContacto m = new MensajeContacto();
		m.setNombre(nombre);
		m.setCorreo(correo);
		m.setMensaje(msg);
		m.setFechaEnvio(LocalDateTime.now());
		mensajes.save(m);
		return Map.of("ok", true, "idMensaje", m.getIdMensaje());
	}

	@SuppressWarnings("unchecked")
	@PostMapping("/migracion/localstorage")
	@Transactional
	public Map<String, Object> migrarLocalStorage(@RequestBody Map<String, Object> payload, HttpSession session) {
		int importados = 0;

		Object prodsObj = payload.get("productos");
		if (prodsObj instanceof List<?> lista) {
			CategoriaProducto catDefecto = categorias.findAll().stream().findFirst().orElse(null);
			for (Object item : lista) {
				if (!(item instanceof Map<?, ?> raw))
					continue;
				String nombre = texto(raw.get("nombre"));
				if (nombre.isEmpty() || productos.findByNombreIgnoreCase(nombre).isPresent())
					continue;
				String catNombre = texto(raw.get("idCategoria"));
				CategoriaProducto cat = categorias.findAll().stream()
						.filter(c -> normalizar(c.getNombre()).equals(normalizar(catNombre))).findFirst()
						.orElse(catDefecto);
				if (cat == null)
					continue;
				Producto p = new Producto();
				p.setNombre(nombre);
				p.setDescripcion(texto(raw.get("descripcion")));
				p.setPrecioUnitario(new BigDecimal(
						String.valueOf(raw.get("precio_unitario") != null ? raw.get("precio_unitario") : 0)));
				int stock = raw.get("stock") != null ? Integer.parseInt(String.valueOf(raw.get("stock"))) : 0;
				int stockMin = raw.get("stock_minimo") != null
						? Integer.parseInt(String.valueOf(raw.get("stock_minimo")))
						: 3;
				p.setStock(Math.max(0, stock));
				p.setStockMinimo(Math.max(0, stockMin));
				p.setImagenUrl(texto(raw.get("imagen_url")));
				String est = texto(raw.get("estado"));
				p.setEstado("Inactivo".equalsIgnoreCase(est) ? ProductoEstadoEnum.INACTIVO
						: p.getStock() == 0 ? ProductoEstadoEnum.AGOTADO : ProductoEstadoEnum.DISPONIBLE);
				p.setIdCategoria(cat.getIdCategoria());
				productoService.guardar(p);
				importados++;
			}
		}

		Object datosObj = payload.get("datos");
		if (datosObj instanceof Map<?, ?> datos) {
			Object clientesObj = datos.get("clientes");
			if (clientesObj instanceof List<?> listaClientes) {
				for (Object item : listaClientes) {
					if (!(item instanceof Map<?, ?> reg))
						continue;
					List<Map<String, Object>> campos = (List<Map<String, Object>>) reg.get("campos");
					if (campos == null || campos.isEmpty())
						continue;
					String nombre = texto(campos.get(0).get("valor"));
					if (nombre.isEmpty() || clientes.findByNombreIgnoreCase(nombre).isPresent())
						continue;
					Cliente c = new Cliente();
					c.setNombre(nombre);
					if (campos.size() > 1)
						c.setCorreo(texto(campos.get(1).get("valor")));
					if (campos.size() > 2)
						c.setTelefono(texto(campos.get(2).get("valor")));
					c.setTipoCliente(ClienteTipoClienteEnum.NORMAL);
					c.setPuntosFidelidad(0);
					c.setFechaRegistro(LocalDateTime.now());
					clientes.save(c);
					importados++;
				}
			}
		}

		return Map.of("ok", true, "importados", importados);
	}

	// =========================================================================
	// UTILIDADES INTERNAS
	// =========================================================================

	private Integer obtenerUsuarioSesionOAdmin(HttpSession session) {
		Object idObj = session.getAttribute(AuthApiController.SESION_USUARIO_ID);
		if (idObj instanceof Integer id && usuarios.existsById(id)) {
			return id;
		}
		return usuarios.findAllByOrderByIdUsuarioAsc().stream().findFirst().map(Usuario::getIdUsuario).orElse(null);
	}

	private PedidoTipoPedidoEnum parsearTipoPedido(String valor) {
		String n = normalizar(valor);
		if ("mesa".equals(n))
			return PedidoTipoPedidoEnum.MESA;
		if ("domicilio".equals(n))
			return PedidoTipoPedidoEnum.DOMICILIO;
		return PedidoTipoPedidoEnum.LLEVAR;
	}

	private PagoMetodoPagoEnum parsearMetodoPago(String valor) {
		String n = normalizar(valor);
		if (n.contains("tarjeta"))
			return PagoMetodoPagoEnum.TARJETA;
		if (n.contains("transferencia"))
			return PagoMetodoPagoEnum.TRANSFERENCIA;
		if (n.contains("qr"))
			return PagoMetodoPagoEnum.QR;
		return PagoMetodoPagoEnum.EFECTIVO;
	}

	private String normalizar(String s) {
		if (s == null)
			return "";
		return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).trim();
	}

	private String texto(Object v) {
		return v == null ? "" : String.valueOf(v).trim();
	}

	private Integer enteroOpcional(Object v) {
		if (v == null || String.valueOf(v).isBlank())
			return null;
		try {
			return Integer.valueOf(String.valueOf(v).trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private int entero(Object v, int def) {
		Integer res = enteroOpcional(v);
		return res != null ? res : def;
	}
}

package com.sena.luttandonuts.service;

import com.sena.luttandonuts.exception.OperacionException;
import com.sena.luttandonuts.model.*;
import com.sena.luttandonuts.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PedidoService {
	private static final BigDecimal COSTO_ENVIO_ESTANDAR = new BigDecimal("3500.00");

	private final ProductoRepository productos;
	private final PedidoRepository pedidos;
	private final DetallePedidoRepository detalles;
	private final MovimientoInventarioRepository movimientos;
	private final ClienteRepository clientes;
	private final MesaRepository mesas;
	private final DomicilioRepository domicilios;
	private final PagoRepository pagos;
	private final CajaRepository cajas;

	public record ItemSolicitud(Integer idProducto, int cantidad) {
	}

	public record SolicitudPedido(
			PedidoTipoPedidoEnum tipoPedido,
			Integer idCliente,
			String nombreCliente,
			String telefonoCliente,
			String direccion,
			String referenciaDireccion,
			Integer numeroMesa,
			PagoMetodoPagoEnum metodoPago,
			Integer idUsuario,
			String observaciones,
			List<ItemSolicitud> items) {
	}

	@Transactional
	public Integer confirmar(Map<Integer, Integer> carrito) {
		if (carrito == null || carrito.isEmpty())
			throw new OperacionException("El carrito está vacío");
		List<ItemSolicitud> items = new TreeMap<>(carrito).entrySet().stream()
				.map(e -> new ItemSolicitud(e.getKey(), e.getValue()))
				.toList();
		Pedido pedido = registrarPedido(new SolicitudPedido(
				PedidoTipoPedidoEnum.LLEVAR,
				null,
				null,
				null,
				null,
				null,
				null,
				PagoMetodoPagoEnum.EFECTIVO,
				null,
				"Pedido de tienda",
				items));
		return pedido.getIdPedido();
	}

	@Transactional
	public Pedido registrarPedido(SolicitudPedido req) {
		if (req.items() == null || req.items().isEmpty()) {
			throw new OperacionException("Agrega al menos un producto al pedido");
		}
		PedidoTipoPedidoEnum tipo = req.tipoPedido() != null ? req.tipoPedido() : PedidoTipoPedidoEnum.LLEVAR;

		Integer idCliente = resolverCliente(req);
		Integer idMesa = resolverMesa(tipo, req.numeroMesa());

		if (tipo == PedidoTipoPedidoEnum.DOMICILIO) {
			if (req.direccion() == null || req.direccion().isBlank() || req.telefonoCliente() == null
					|| req.telefonoCliente().isBlank()) {
				throw new OperacionException("Dirección y teléfono son obligatorios para domicilio");
			}
		}

		Pedido pedido = new Pedido();
		pedido.setFecha(LocalDateTime.now());
		pedido.setTipoPedido(tipo);
		pedido.setEstado(PedidoEstadoEnum.PENDIENTE);
		pedido.setObservaciones(req.observaciones());
		pedido.setIdCliente(idCliente);
		pedido.setIdMesa(idMesa);
		pedido.setIdUsuario(req.idUsuario());
		pedido.setTotal(BigDecimal.ZERO);
		pedidos.save(pedido);

		// Consolidar cantidades por producto en orden determinístico para evitar deadlocks
		Map<Integer, Integer> cantidades = new TreeMap<>();
		for (ItemSolicitud item : req.items()) {
			if (item.idProducto() == null || item.cantidad() <= 0) {
				throw new OperacionException("Producto o cantidad inválida");
			}
			cantidades.merge(item.idProducto(), item.cantidad(), Integer::sum);
		}

		BigDecimal totalProductos = BigDecimal.ZERO;
		for (var entry : cantidades.entrySet()) {
			Producto producto = productos.bloquear(entry.getKey())
					.orElseThrow(() -> new OperacionException("Producto no encontrado"));
			int cantidad = entry.getValue();
			int anterior = producto.getStock();
			if (producto.getEstado() != ProductoEstadoEnum.DISPONIBLE || cantidad > anterior) {
				throw new OperacionException("Stock insuficiente: " + producto.getNombre());
			}

			DetallePedido detalle = new DetallePedido();
			detalle.setIdPedido(pedido.getIdPedido());
			detalle.setIdProducto(producto.getIdProducto());
			detalle.setPresentacion(DetallePedidoPresentacionEnum.UNIDAD);
			detalle.setCantidad(cantidad);
			detalle.setPrecio(producto.getPrecioUnitario());
			detalle.setSubtotal(producto.getPrecioUnitario().multiply(BigDecimal.valueOf(cantidad)));
			detalles.save(detalle);

			totalProductos = totalProductos.add(detalle.getSubtotal());

			int nuevoStock = anterior - cantidad;
			producto.setStock(nuevoStock);
			if (nuevoStock == 0) {
				producto.setEstado(ProductoEstadoEnum.AGOTADO);
			}
			productos.save(producto);

			MovimientoInventario mov = new MovimientoInventario();
			mov.setFecha(LocalDateTime.now());
			mov.setTipo(MovimientoInventarioTipoEnum.SALIDA);
			mov.setCantidad(BigDecimal.valueOf(cantidad));
			mov.setStockAnterior(BigDecimal.valueOf(anterior));
			mov.setStockNuevo(BigDecimal.valueOf(nuevoStock));
			mov.setIdProducto(producto.getIdProducto());
			mov.setIdPedido(pedido.getIdPedido());
			mov.setIdUsuario(req.idUsuario());
			mov.setMotivo("Pedido #" + pedido.getIdPedido());
			movimientos.save(mov);
		}

		BigDecimal envio = tipo == PedidoTipoPedidoEnum.DOMICILIO ? COSTO_ENVIO_ESTANDAR : BigDecimal.ZERO;
		BigDecimal totalFinal = totalProductos.add(envio);
		pedido.setTotal(totalFinal);
		pedidos.save(pedido);

		if (tipo == PedidoTipoPedidoEnum.DOMICILIO) {
			Domicilio dom = new Domicilio();
			dom.setIdPedido(pedido.getIdPedido());
			dom.setDestinatario(req.nombreCliente());
			dom.setDireccion(req.direccion().trim());
			dom.setReferenciaDireccion(req.referenciaDireccion());
			dom.setTelefono(req.telefonoCliente().trim());
			dom.setCostoEnvio(envio);
			dom.setEstado(DomicilioEstadoEnum.PENDIENTE);
			domicilios.save(dom);
		}

		if (req.metodoPago() != null && totalFinal.signum() > 0) {
			Caja cajaAbierta = cajas.findFirstByEstadoOrderByFechaAperturaDesc(CajaEstadoEnum.ABIERTA).orElse(null);
			Pago pago = new Pago();
			pago.setIdPedido(pedido.getIdPedido());
			pago.setIdCaja(cajaAbierta != null ? cajaAbierta.getIdCaja() : null);
			pago.setMetodoPago(req.metodoPago());
			pago.setValorPagado(totalFinal);
			pago.setCambio(BigDecimal.ZERO);
			pago.setFechaPago(LocalDateTime.now());
			pago.setEstado(PagoEstadoEnum.REGISTRADO);
			pago.setReferencia("Pedido #" + pedido.getIdPedido());
			pagos.save(pago);

			if (cajaAbierta != null) {
				cajaAbierta.setTotalIngresos(cajaAbierta.getTotalIngresos().add(totalFinal));
				cajas.save(cajaAbierta);
			}
		}

		return pedido;
	}

	private Integer resolverCliente(SolicitudPedido req) {
		if (req.idCliente() != null) {
			return clientes.findById(req.idCliente()).map(Cliente::getIdCliente).orElse(null);
		}
		if (req.nombreCliente() == null || req.nombreCliente().isBlank()) {
			return null;
		}
		if (req.telefonoCliente() != null && !req.telefonoCliente().isBlank()) {
			Optional<Cliente> existente = clientes.findFirstByTelefono(req.telefonoCliente().trim());
			if (existente.isPresent()) {
				return existente.get().getIdCliente();
			}
		}
		Optional<Cliente> porNombre = clientes.findByNombreIgnoreCase(req.nombreCliente().trim());
		if (porNombre.isPresent()) {
			return porNombre.get().getIdCliente();
		}
		Cliente nuevo = new Cliente();
		nuevo.setNombre(req.nombreCliente().trim());
		nuevo.setTelefono(req.telefonoCliente() != null ? req.telefonoCliente().trim() : null);
		nuevo.setDireccion(req.direccion() != null ? req.direccion().trim() : null);
		nuevo.setTipoCliente(ClienteTipoClienteEnum.NORMAL);
		nuevo.setPuntosFidelidad(0);
		nuevo.setFechaRegistro(LocalDateTime.now());
		return clientes.save(nuevo).getIdCliente();
	}

	private Integer resolverMesa(PedidoTipoPedidoEnum tipo, Integer numeroMesa) {
		if (tipo != PedidoTipoPedidoEnum.MESA) {
			return null;
		}
		if (numeroMesa == null) {
			throw new OperacionException("Selecciona una mesa para pedidos en mesa");
		}
		return mesas.findById(numeroMesa)
				.or(() -> mesas.findByNumero(numeroMesa))
				.map(Mesa::getIdMesa)
				.orElseThrow(() -> new OperacionException("Mesa no encontrada"));
	}
}

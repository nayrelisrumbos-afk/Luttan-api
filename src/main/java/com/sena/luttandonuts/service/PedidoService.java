package com.sena.luttandonuts.service;

import com.sena.luttandonuts.model.*;
import com.sena.luttandonuts.repository.*;
import com.sena.luttandonuts.exception.OperacionException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class PedidoService {
	private final ProductoRepository productos;
	private final PedidoRepository pedidos;
	private final DetallePedidoRepository detalles;
	private final MovimientoInventarioRepository movimientos;

	@Transactional
	public Integer confirmar(Map<Integer, Integer> carrito) {
		if (carrito.isEmpty())
			throw new OperacionException("El carrito está vacío");
		Pedido pedido = new Pedido();
		pedido.setFecha(LocalDateTime.now());
		pedido.setTipoPedido(PedidoTipoPedidoEnum.LLEVAR);
		pedido.setEstado(PedidoEstadoEnum.PENDIENTE);
		pedido.setTotal(BigDecimal.ZERO);
		pedidos.save(pedido);
		BigDecimal total = BigDecimal.ZERO;
		for (var linea : new TreeMap<>(carrito).entrySet()) {
			Producto producto = productos.bloquear(linea.getKey())
					.orElseThrow(() -> new OperacionException("Producto no encontrado"));
			int cantidad = linea.getValue();
			int anterior = producto.getStock();
			if (cantidad <= 0 || cantidad > anterior || producto.getEstado() != ProductoEstadoEnum.DISPONIBLE)
				throw new OperacionException("Stock insuficiente: " + producto.getNombre());
			DetallePedido detalle = new DetallePedido();
			detalle.setIdPedido(pedido.getIdPedido());
			detalle.setIdProducto(producto.getIdProducto());
			detalle.setPresentacion(DetallePedidoPresentacionEnum.UNIDAD);
			detalle.setCantidad(cantidad);
			detalle.setPrecio(producto.getPrecioUnitario());
			detalle.setSubtotal(detalle.getPrecio().multiply(BigDecimal.valueOf(cantidad)));
			detalles.save(detalle);
			total = total.add(detalle.getSubtotal());
			producto.setStock(anterior - cantidad);
			if (producto.getStock() == 0)
				producto.setEstado(ProductoEstadoEnum.AGOTADO);
			MovimientoInventario movimiento = new MovimientoInventario();
			movimiento.setFecha(LocalDateTime.now());
			movimiento.setTipo(MovimientoInventarioTipoEnum.SALIDA);
			movimiento.setCantidad(BigDecimal.valueOf(cantidad));
			movimiento.setStockAnterior(BigDecimal.valueOf(anterior));
			movimiento.setStockNuevo(BigDecimal.valueOf(producto.getStock()));
			movimiento.setIdProducto(producto.getIdProducto());
			movimiento.setIdPedido(pedido.getIdPedido());
			movimiento.setMotivo("Pedido de tienda");
			movimientos.save(movimiento);
		}
		pedido.setTotal(total);
		return pedido.getIdPedido();
	}
}

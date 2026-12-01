package com.sena.luttandonuts.controller.api;

import com.sena.luttandonuts.exception.OperacionException;
import com.sena.luttandonuts.model.Producto;
import com.sena.luttandonuts.model.ProductoEstadoEnum;
import com.sena.luttandonuts.service.ProductoService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;


@RestController
@RequestMapping("/api/carrito")
@RequiredArgsConstructor
public class CarritoApiController {

	private final ProductoService productos;

	@SuppressWarnings("unchecked")
	private Map<Integer, Integer> obtenerMapaCarrito(HttpSession session) {
		Object obj = session.getAttribute("carrito");
		if (obj == null) {
			obj = new LinkedHashMap<Integer, Integer>();
			session.setAttribute("carrito", obj);
		}
		return (Map<Integer, Integer>) obj;
	}

	@GetMapping
	public Map<String, Object> verCarrito(HttpSession session) {
		Map<Integer, Integer> carrito = obtenerMapaCarrito(session);
		List<Map<String, Object>> items = new ArrayList<>();
		BigDecimal subtotal = BigDecimal.ZERO;
		int totalItems = 0;

		Iterator<Map.Entry<Integer, Integer>> it = carrito.entrySet().iterator();
		while (it.hasNext()) {
			var entry = it.next();
			try {
				Producto p = productos.buscar(entry.getKey());
				int cantidad = entry.getValue();
				boolean disponible = p.getEstado() == ProductoEstadoEnum.DISPONIBLE && p.getStock() >= cantidad && cantidad > 0;
				BigDecimal lineaTotal = p.getPrecioUnitario().multiply(BigDecimal.valueOf(cantidad));
				if (disponible) {
					subtotal = subtotal.add(lineaTotal);
				}
				totalItems += cantidad;

				Map<String, Object> item = new LinkedHashMap<>();
				item.put("idProducto", p.getIdProducto());
				item.put("nombre", p.getNombre());
				item.put("precioUnitario", p.getPrecioUnitario());
				item.put("cantidad", cantidad);
				item.put("stock", p.getStock());
				item.put("imagenUrl", p.getImagenUrl() != null ? p.getImagenUrl() : "");
				item.put("subtotal", lineaTotal);
				item.put("disponible", disponible);
				items.add(item);
			} catch (OperacionException ex) {
				it.remove();
			}
		}

		Map<String, Object> res = new LinkedHashMap<>();
		res.put("items", items);
		res.put("totalItems", totalItems);
		res.put("subtotal", subtotal);
		return res;
	}

	@PostMapping("/agregar")
	public Map<String, Object> agregar(@RequestBody Map<String, Object> body, HttpSession session) {
		Integer idProducto = Integer.valueOf(String.valueOf(body.get("idProducto")));
		int cantidad = body.get("cantidad") != null ? Integer.parseInt(String.valueOf(body.get("cantidad"))) : 1;
		if (cantidad <= 0) {
			throw new OperacionException("Cantidad inválida");
		}
		Producto p = productos.buscar(idProducto);
		if (p.getEstado() != ProductoEstadoEnum.DISPONIBLE || p.getStock() <= 0) {
			throw new OperacionException("Producto no disponible");
		}
		Map<Integer, Integer> carrito = obtenerMapaCarrito(session);
		int nuevaCantidad = carrito.getOrDefault(idProducto, 0) + cantidad;
		if (nuevaCantidad > p.getStock()) {
			throw new OperacionException("No hay suficientes existencias disponibles");
		}
		carrito.put(idProducto, nuevaCantidad);
		return verCarrito(session);
	}

	@PutMapping("/actualizar")
	public Map<String, Object> actualizar(@RequestBody Map<String, Object> body, HttpSession session) {
		Integer idProducto = Integer.valueOf(String.valueOf(body.get("idProducto")));
		int cantidad = Integer.parseInt(String.valueOf(body.get("cantidad")));
		if (cantidad <= 0) {
			obtenerMapaCarrito(session).remove(idProducto);
			return verCarrito(session);
		}
		Producto p = productos.buscar(idProducto);
		if (p.getEstado() != ProductoEstadoEnum.DISPONIBLE || cantidad > p.getStock()) {
			throw new OperacionException("Cantidad no disponible en inventario");
		}
		obtenerMapaCarrito(session).put(idProducto, cantidad);
		return verCarrito(session);
	}

	@DeleteMapping("/item/{idProducto}")
	public Map<String, Object> quitar(@PathVariable Integer idProducto, HttpSession session) {
		obtenerMapaCarrito(session).remove(idProducto);
		return verCarrito(session);
	}
}

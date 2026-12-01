package com.sena.luttandonuts.controller.api;

import com.sena.luttandonuts.exception.OperacionException;
import com.sena.luttandonuts.model.*;
import com.sena.luttandonuts.repository.*;
import com.sena.luttandonuts.service.ProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;


@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CatalogoApiController {

	private final ProductoService productoService;
	private final CategoriaProductoRepository categorias;
	private final MesaRepository mesas;

	@GetMapping("/productos")
	public List<Map<String, Object>> listarProductos(
			@RequestParam(required = false, defaultValue = "false") boolean disponibles,
			@RequestParam(required = false) String q) {
		Map<Integer, String> mapaCategorias = new HashMap<>();
		categorias.findAll().forEach(c -> mapaCategorias.put(c.getIdCategoria(), c.getNombre()));

		List<Producto> lista = disponibles ? productoService.listarDisponibles() : productoService.listar();
		String filtro = q != null ? q.trim().toLowerCase(Locale.ROOT) : "";

		return lista.stream()
				.filter(p -> filtro.isEmpty() || p.getNombre().toLowerCase(Locale.ROOT).contains(filtro))
				.map(p -> aMapaProducto(p, mapaCategorias.getOrDefault(p.getIdCategoria(), "Clásicas")))
				.toList();
	}

	@GetMapping("/productos/{id}")
	public Map<String, Object> obtenerProducto(@PathVariable Integer id) {
		Producto p = productoService.buscar(id);
		String cat = categorias.findById(p.getIdCategoria()).map(CategoriaProducto::getNombre).orElse("Clásicas");
		return aMapaProducto(p, cat);
	}

	@PostMapping("/productos")
	public Map<String, Object> crearProducto(@RequestBody Map<String, Object> body) {
		Producto p = construirProducto(new Producto(), body);
		Producto guardado = productoService.guardar(p);
		String cat = categorias.findById(guardado.getIdCategoria()).map(CategoriaProducto::getNombre).orElse("Clásicas");
		return aMapaProducto(guardado, cat);
	}

	@PutMapping("/productos/{id}")
	public Map<String, Object> actualizarProducto(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
		Producto existente = productoService.buscar(id);
		Producto actualizado = productoService.guardar(construirProducto(existente, body));
		String cat = categorias.findById(actualizado.getIdCategoria()).map(CategoriaProducto::getNombre).orElse("Clásicas");
		return aMapaProducto(actualizado, cat);
	}

	@PatchMapping("/productos/{id}/estado")
	public Map<String, Object> alternarEstado(@PathVariable Integer id) {
		Producto actualizado = productoService.alternarEstado(id);
		String cat = categorias.findById(actualizado.getIdCategoria()).map(CategoriaProducto::getNombre).orElse("Clásicas");
		return aMapaProducto(actualizado, cat);
	}

	@GetMapping("/categorias")
	public List<Map<String, Object>> listarCategorias() {
		return categorias.findAll().stream().map(c -> {
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("idCategoria", c.getIdCategoria());
			m.put("nombre", c.getNombre());
			m.put("descripcion", c.getDescripcion());
			m.put("estado", c.getEstado().valor);
			return m;
		}).toList();
	}

	@GetMapping("/mesas")
	public List<Map<String, Object>> listarMesas() {
		return mesas.findAllByOrderByNumeroAsc().stream().map(mesa -> {
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("idMesa", mesa.getIdMesa());
			m.put("numero", mesa.getNumero());
			m.put("capacidad", mesa.getCapacidad());
			m.put("estado", mesa.getEstado().valor);
			return m;
		}).toList();
	}

	private Producto construirProducto(Producto target, Map<String, Object> body) {
		target.setNombre(texto(body.get("nombre")));
		target.setDescripcion(texto(body.get("descripcion")));
		target.setImagenUrl(texto(body.get("imagenUrl")));
		target.setPrecioUnitario(decimal(body.get("precioUnitario")));
		target.setPrecioCaja(decimalOpcional(body.get("precioCaja")));
		target.setUnidadesPorCaja(enteroOpcional(body.get("unidadesPorCaja")));
		target.setStock(entero(body.get("stock"), 0));
		target.setStockMinimo(entero(body.get("stockMinimo"), 0));

		Object catObj = body.get("idCategoria");
		if (catObj != null && !String.valueOf(catObj).isBlank()) {
			target.setIdCategoria(Integer.valueOf(String.valueOf(catObj)));
		} else if (target.getIdCategoria() == null) {
			Integer primera = categorias.findAll().stream().findFirst()
					.map(CategoriaProducto::getIdCategoria)
					.orElseThrow(() -> new OperacionException("No hay categorías disponibles"));
			target.setIdCategoria(primera);
		}

		String estadoStr = texto(body.get("estado"));
		if (!estadoStr.isEmpty()) {
			for (ProductoEstadoEnum e : ProductoEstadoEnum.values()) {
				if (e.name().equalsIgnoreCase(estadoStr) || e.valor.equalsIgnoreCase(estadoStr)) {
					target.setEstado(e);
					break;
				}
			}
		}
		if (target.getEstado() == null) {
			target.setEstado(ProductoEstadoEnum.DISPONIBLE);
		}
		return target;
	}

	private Map<String, Object> aMapaProducto(Producto p, String categoriaNombre) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("idProducto", p.getIdProducto());
		m.put("nombre", p.getNombre());
		m.put("descripcion", p.getDescripcion() != null ? p.getDescripcion() : "");
		m.put("precioUnitario", p.getPrecioUnitario());
		m.put("precioCaja", p.getPrecioCaja());
		m.put("unidadesPorCaja", p.getUnidadesPorCaja());
		m.put("stock", p.getStock());
		m.put("stockMinimo", p.getStockMinimo());
		m.put("imagenUrl", p.getImagenUrl() != null ? p.getImagenUrl() : "");
		m.put("estado", p.getEstado().valor);
		m.put("estadoEnum", p.getEstado().name());
		m.put("idCategoria", p.getIdCategoria());
		m.put("categoriaNombre", categoriaNombre);
		m.put("disponible", p.getEstado() == ProductoEstadoEnum.DISPONIBLE && p.getStock() > 0);
		return m;
	}

	private String texto(Object v) {
		return v == null ? "" : String.valueOf(v).trim();
	}

	private BigDecimal decimal(Object v) {
		if (v == null || String.valueOf(v).isBlank()) {
			throw new OperacionException("Precio obligatorio");
		}
		return new BigDecimal(String.valueOf(v));
	}

	private BigDecimal decimalOpcional(Object v) {
		if (v == null || String.valueOf(v).isBlank()) return null;
		return new BigDecimal(String.valueOf(v));
	}

	private Integer enteroOpcional(Object v) {
		if (v == null || String.valueOf(v).isBlank()) return null;
		return Integer.valueOf(String.valueOf(v));
	}

	private Integer entero(Object v, int def) {
		if (v == null || String.valueOf(v).isBlank()) return def;
		return Integer.valueOf(String.valueOf(v));
	}
}

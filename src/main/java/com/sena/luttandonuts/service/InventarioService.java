package com.sena.luttandonuts.service;

import com.sena.luttandonuts.exception.OperacionException;
import com.sena.luttandonuts.model.*;
import com.sena.luttandonuts.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Servicio para consultar el inventario unificado (productos e insumos)
 * y registrar entradas, salidas, ajustes o pérdidas con trazabilidad.
 */
@Service
@RequiredArgsConstructor
public class InventarioService {

	private final ProductoRepository productos;
	private final CategoriaProductoRepository categorias;
	private final MateriaPrimaRepository materiasPrimas;
	private final MovimientoInventarioRepository movimientos;

	public Map<String, Object> listarInventario() {
		Map<Integer, String> mapaCategorias = new HashMap<>();
		categorias.findAll().forEach(c -> mapaCategorias.put(c.getIdCategoria(), c.getNombre()));

		List<Map<String, Object>> items = new ArrayList<>();
		int disponibles = 0;
		int stockBajo = 0;
		int sinStock = 0;

		for (Producto p : productos.findAllByOrderByIdProductoAsc()) {
			String estadoTexto;
			if (p.getEstado() == ProductoEstadoEnum.INACTIVO) {
				estadoTexto = "Inactivo";
			} else if (p.getStock() <= 0) {
				estadoTexto = "Sin stock";
				sinStock++;
			} else if (p.getStock() <= p.getStockMinimo()) {
				estadoTexto = "Stock bajo";
				stockBajo++;
			} else {
				estadoTexto = "Disponible";
				disponibles++;
			}
			Map<String, Object> row = new LinkedHashMap<>();
			row.put("clave", "producto:" + p.getIdProducto());
			row.put("tipoItem", "producto");
			row.put("id", p.getIdProducto());
			row.put("nombre", p.getNombre());
			row.put("categoria", mapaCategorias.getOrDefault(p.getIdCategoria(), "Donas"));
			row.put("stock", p.getStock());
			row.put("stockMinimo", p.getStockMinimo());
			row.put("unidad", "unid");
			row.put("estado", estadoTexto);
			items.add(row);
		}

		for (MateriaPrima m : materiasPrimas.findAllByOrderByIdMateriaPrimaAsc()) {
			BigDecimal s = m.getStock() != null ? m.getStock() : BigDecimal.ZERO;
			BigDecimal min = m.getStockMinimo() != null ? m.getStockMinimo() : BigDecimal.ZERO;
			String estadoTexto;
			if (m.getEstado() == MateriaPrimaEstadoEnum.INACTIVA) {
				estadoTexto = "Inactivo";
			} else if (s.compareTo(BigDecimal.ZERO) <= 0) {
				estadoTexto = "Sin stock";
				sinStock++;
			} else if (s.compareTo(min) <= 0) {
				estadoTexto = "Stock bajo";
				stockBajo++;
			} else {
				estadoTexto = "Disponible";
				disponibles++;
			}
			String cat = m.getUnidadMedida().equalsIgnoreCase("unid") ? "Empaque" : "Insumos";
			Map<String, Object> row = new LinkedHashMap<>();
			row.put("clave", "materia:" + m.getIdMateriaPrima());
			row.put("tipoItem", "materia");
			row.put("id", m.getIdMateriaPrima());
			row.put("nombre", m.getNombre());
			row.put("categoria", cat);
			row.put("stock", s);
			row.put("stockMinimo", min);
			row.put("unidad", m.getUnidadMedida());
			row.put("estado", estadoTexto);
			items.add(row);
		}

		Map<String, Object> resumen = new LinkedHashMap<>();
		resumen.put("disponibles", disponibles);
		resumen.put("stockBajo", stockBajo);
		resumen.put("sinStock", sinStock);
		resumen.put("items", items);
		return resumen;
	}

	@Transactional
	public Map<String, Object> registrarMovimiento(String claveItem, String tipoTexto, BigDecimal cantidad, String motivo,
			Integer idUsuario) {
		if (claveItem == null || claveItem.isBlank()) {
			throw new OperacionException("Selecciona un producto o insumo");
		}
		if (cantidad == null || cantidad.compareTo(BigDecimal.ZERO) < 0) {
			throw new OperacionException("La cantidad no puede ser negativa");
		}
		MovimientoInventarioTipoEnum tipo = parsearTipo(tipoTexto);
		if (tipo != MovimientoInventarioTipoEnum.AJUSTE && cantidad.compareTo(BigDecimal.ZERO) <= 0) {
			throw new OperacionException("La cantidad debe ser mayor que cero");
		}

		String tipoItem = "producto";
		int id;
		if (claveItem.contains(":")) {
			String[] partes = claveItem.split(":", 2);
			tipoItem = partes[0];
			id = Integer.parseInt(partes[1]);
		} else {
			id = Integer.parseInt(claveItem);
		}

		MovimientoInventario mov = new MovimientoInventario();
		mov.setFecha(LocalDateTime.now());
		mov.setTipo(tipo);
		mov.setMotivo(motivo != null && !motivo.isBlank() ? motivo.trim() : "Actualización manual");
		mov.setIdUsuario(idUsuario);

		if ("materia".equalsIgnoreCase(tipoItem)) {
			MateriaPrima m = materiasPrimas.findById(id)
					.orElseThrow(() -> new OperacionException("Insumo no encontrado"));
			BigDecimal anterior = m.getStock();
			BigDecimal nuevo = calcularNuevoStock(anterior, cantidad, tipo);
			BigDecimal delta = tipo == MovimientoInventarioTipoEnum.AJUSTE
					? nuevo.subtract(anterior).abs()
					: cantidad;
			if (delta.compareTo(BigDecimal.ZERO) == 0) {
				delta = BigDecimal.ONE;
			}
			m.setStock(nuevo);
			materiasPrimas.save(m);

			mov.setIdMateriaPrima(m.getIdMateriaPrima());
			mov.setCantidad(delta);
			mov.setStockAnterior(anterior);
			mov.setStockNuevo(nuevo);
			movimientos.save(mov);
			return Map.of("ok", true, "stockNuevo", nuevo, "nombre", m.getNombre());
		}

		Producto p = productos.bloquear(id).orElseThrow(() -> new OperacionException("Producto no encontrado"));
		BigDecimal anterior = BigDecimal.valueOf(p.getStock());
		BigDecimal nuevo = calcularNuevoStock(anterior, cantidad, tipo);
		int nuevoInt = nuevo.intValue();
		BigDecimal delta = tipo == MovimientoInventarioTipoEnum.AJUSTE
				? nuevo.subtract(anterior).abs()
				: cantidad;
		if (delta.compareTo(BigDecimal.ZERO) == 0) {
			delta = BigDecimal.ONE;
		}
		p.setStock(nuevoInt);
		if (p.getEstado() != ProductoEstadoEnum.INACTIVO) {
			p.setEstado(nuevoInt == 0 ? ProductoEstadoEnum.AGOTADO : ProductoEstadoEnum.DISPONIBLE);
		}
		productos.save(p);

		mov.setIdProducto(p.getIdProducto());
		mov.setCantidad(delta);
		mov.setStockAnterior(anterior);
		mov.setStockNuevo(BigDecimal.valueOf(nuevoInt));
		movimientos.save(mov);
		return Map.of("ok", true, "stockNuevo", nuevoInt, "nombre", p.getNombre());
	}

	private BigDecimal calcularNuevoStock(BigDecimal anterior, BigDecimal cantidad, MovimientoInventarioTipoEnum tipo) {
		BigDecimal nuevo = switch (tipo) {
			case ENTRADA -> anterior.add(cantidad);
			case SALIDA, PERDIDA -> anterior.subtract(cantidad);
			case AJUSTE -> cantidad;
		};
		if (nuevo.compareTo(BigDecimal.ZERO) < 0) {
			throw new OperacionException("Stock insuficiente para realizar la salida");
		}
		return nuevo;
	}

	private MovimientoInventarioTipoEnum parsearTipo(String texto) {
		String n = Normalizer.normalize(texto == null ? "" : texto, Normalizer.Form.NFD)
				.replaceAll("\\p{M}", "")
				.toLowerCase(Locale.ROOT)
				.trim();
		return switch (n) {
			case "entrada" -> MovimientoInventarioTipoEnum.ENTRADA;
			case "salida" -> MovimientoInventarioTipoEnum.SALIDA;
			case "ajuste" -> MovimientoInventarioTipoEnum.AJUSTE;
			case "perdida" -> MovimientoInventarioTipoEnum.PERDIDA;
			default -> throw new OperacionException("Tipo de movimiento inválido: " + texto);
		};
	}
}

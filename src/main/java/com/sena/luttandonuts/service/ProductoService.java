package com.sena.luttandonuts.service;

import com.sena.luttandonuts.exception.OperacionException;
import com.sena.luttandonuts.model.Producto;
import com.sena.luttandonuts.model.ProductoEstadoEnum;
import com.sena.luttandonuts.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductoService {
	private final ProductoRepository repositorio;

	public ProductoService(ProductoRepository repositorio) {
		this.repositorio = repositorio;
	}

	public Producto buscar(Integer id) {
		return repositorio.findById(id).orElseThrow(() -> new OperacionException("Producto no encontrado"));
	}

	@Transactional
	public void desactivar(Integer id) {
		buscar(id).setEstado(ProductoEstadoEnum.INACTIVO);
	}

	@Transactional
	public Producto alternarEstado(Integer id) {
		Producto producto = buscar(id);
		if (producto.getEstado() == ProductoEstadoEnum.INACTIVO) {
			producto.setEstado(producto.getStock() != null && producto.getStock() > 0
					? ProductoEstadoEnum.DISPONIBLE
					: ProductoEstadoEnum.AGOTADO);
		} else {
			producto.setEstado(ProductoEstadoEnum.INACTIVO);
		}
		return repositorio.save(producto);
	}

	public List<Producto> listar() {
		return repositorio.findAllByOrderByIdProductoAsc();
	}

	public List<Producto> listarDisponibles() {
		return repositorio.findByEstadoAndStockGreaterThanOrderByIdProductoAsc(ProductoEstadoEnum.DISPONIBLE, 0);
	}

	@Transactional
	public Producto guardar(Producto producto) {
		if (producto.getStock() == null || producto.getStock() < 0)
			throw new OperacionException("El stock no puede ser negativo");
		if (producto.getNombre() == null || producto.getNombre().isBlank() || producto.getPrecioUnitario() == null
				|| producto.getPrecioUnitario().signum() < 0 || producto.getStockMinimo() == null
				|| producto.getStockMinimo() < 0 || producto.getIdCategoria() == null)
			throw new OperacionException("Datos incompletos");
		if (producto.getPrecioCaja() != null && producto.getUnidadesPorCaja() == null
				|| producto.getPrecioCaja() == null && producto.getUnidadesPorCaja() != null)
			throw new OperacionException("Precio por caja y unidades por caja deben completarse juntos");
		if (producto.getEstado() == null) {
			producto.setEstado(ProductoEstadoEnum.DISPONIBLE);
		}
		if (producto.getEstado() != ProductoEstadoEnum.INACTIVO) {
			producto.setEstado(producto.getStock() == 0 ? ProductoEstadoEnum.AGOTADO : ProductoEstadoEnum.DISPONIBLE);
		}
		return repositorio.save(producto);
	}

	@Transactional
	public void descontar(Integer id, int cantidad) {
		if (cantidad <= 0)
			throw new OperacionException("Cantidad incorrecta");
		Producto p = repositorio.findById(id).orElseThrow(() -> new OperacionException("Producto no encontrado"));
		if (p.getStock() < cantidad)
			throw new OperacionException("Stock insuficiente");
		p.setStock(p.getStock() - cantidad);
	}
}

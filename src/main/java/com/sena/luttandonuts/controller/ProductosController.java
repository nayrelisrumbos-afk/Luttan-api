package com.sena.luttandonuts.controller;

import com.sena.luttandonuts.model.*;
import com.sena.luttandonuts.repository.CategoriaProductoRepository;
import com.sena.luttandonuts.service.ProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProductosController {
	private final ProductoService servicio;
	private final CategoriaProductoRepository categorias;

	public ProductosController(ProductoService servicio, CategoriaProductoRepository categorias) {
		this.servicio = servicio;
		this.categorias = categorias;
	}

	@GetMapping({ "/tienda/productos", "/cliente/catalogo/index.html" })
	public String tienda(Model m) {
		m.addAttribute("productos", servicio.listar().stream()
				.filter(p -> p.getEstado() == ProductoEstadoEnum.DISPONIBLE && p.getStock() > 0).toList());
		return "cliente/catalogo/index";
	}

	@GetMapping("/administrador/productos/index.html")
	public String lista(Model m) {
		m.addAttribute("productos", servicio.listar());
		return "administrador/productos/index";
	}

	@GetMapping("/administrador/nuevo-producto/index.html")
	public String formulario(@RequestParam(required = false) Integer id, Model m) {
		m.addAttribute("producto", id == null ? new Producto() : servicio.buscar(id));
		m.addAttribute("categorias", categorias.findAll());
		return "administrador/nuevo-producto/index";
	}

	@PostMapping("/administrador/productos/guardar")
	public String guardar(@ModelAttribute Producto producto, RedirectAttributes r) {
		try {
			servicio.guardar(producto);
			r.addFlashAttribute("mensaje", "Producto guardado");
		} catch (RuntimeException e) {
			r.addFlashAttribute("mensaje", "No se pudo guardar: revise los datos del producto");
		}
		return "redirect:/administrador/productos/index.html";
	}

	@PostMapping("/administrador/productos/desactivar")
	public String desactivar(@RequestParam Integer id) {
		servicio.desactivar(id);
		return "redirect:/administrador/productos/index.html";
	}
}

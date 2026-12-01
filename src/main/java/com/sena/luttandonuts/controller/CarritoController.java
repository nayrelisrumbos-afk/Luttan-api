package com.sena.luttandonuts.controller;

import com.sena.luttandonuts.service.*;
import com.sena.luttandonuts.exception.OperacionException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;
import java.util.*;

@Controller
@RequiredArgsConstructor
public class CarritoController {
	private final ProductoService productos;
	private final PedidoService pedidos;

	@SuppressWarnings("unchecked")
	private Map<Integer, Integer> carrito(HttpSession s) {
		Object c = s.getAttribute("carrito");
		if (c == null) {
			c = new LinkedHashMap<Integer, Integer>();
			s.setAttribute("carrito", c);
		}
		return (Map<Integer, Integer>) c;
	}

	@PostMapping("/carrito/agregar")
	public String agregar(@RequestParam Integer id, @RequestParam(defaultValue = "1") int cantidad, HttpSession s,
			RedirectAttributes r) {
		try {
			var p = productos.buscar(id);
			int n = Math.addExact(carrito(s).getOrDefault(id, 0), cantidad);
			if (cantidad <= 0 || n > p.getStock())
				throw new OperacionException("Cantidad no disponible");
			carrito(s).put(id, n);
			r.addFlashAttribute("mensaje", "Producto agregado");
		} catch (RuntimeException e) {
			r.addFlashAttribute("mensaje", "No se pudo agregar el producto");
		}
		return "redirect:/cliente/catalogo/index.html";
	}

	@GetMapping("/carrito")
	public String ver(HttpSession s, Model m) {
		m.addAttribute("lineas", carrito(s).entrySet().stream()
				.map(e -> new Linea(productos.buscar(e.getKey()), e.getValue())).toList());
		return "cliente/carrito";
	}

	@PostMapping("/carrito/quitar")
	public String quitar(@RequestParam Integer id, HttpSession s) {
		carrito(s).remove(id);
		return "redirect:/carrito";
	}

	@PostMapping("/carrito/confirmar")
	public String confirmar(HttpSession s, RedirectAttributes r) {
		try {
			int id = pedidos.confirmar(new LinkedHashMap<>(carrito(s)));
			carrito(s).clear();
			r.addFlashAttribute("mensaje", "Pedido registrado: " + id);
		} catch (RuntimeException e) {
			r.addFlashAttribute("mensaje",
					e instanceof OperacionException ? e.getMessage() : "No se pudo registrar el pedido");
		}
		return "redirect:/carrito";
	}

	public record Linea(com.sena.luttandonuts.model.Producto producto, Integer cantidad) {
	}
}

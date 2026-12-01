package com.sena.luttandonuts.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PaginasController {
	@GetMapping("/")
	public String inicio() {
		return "index";
	}

	@GetMapping("/administrador/ventas/index.html")
	public String pagina1() {
		return "administrador/ventas/index";
	}

	@GetMapping("/administrador/caja/index.html")
	public String pagina2() {
		return "administrador/caja/index";
	}

	@GetMapping("/administrador/clientes/index.html")
	public String pagina3() {
		return "administrador/clientes/index";
	}

	@GetMapping("/administrador/registrar-gasto/index.html")
	public String pagina4() {
		return "administrador/registrar-gasto/index";
	}

	@GetMapping("/administrador/inventario/index.html")
	public String pagina6() {
		return "administrador/inventario/index";
	}

	@GetMapping("/administrador/perfil-cliente/index.html")
	public String pagina7() {
		return "administrador/perfil-cliente/index";
	}

	@GetMapping("/administrador/nuevo-empleado/index.html")
	public String pagina8() {
		return "administrador/nuevo-empleado/index";
	}

	@GetMapping("/administrador/cierre-caja/index.html")
	public String pagina9() {
		return "administrador/cierre-caja/index";
	}

	@GetMapping("/administrador/nuevo-cliente/index.html")
	public String pagina10() {
		return "administrador/nuevo-cliente/index";
	}

	@GetMapping("/administrador/inicio-sesion/index.html")
	public String pagina11() {
		return "administrador/inicio-sesion/index";
	}

	@GetMapping("/administrador/reportes/index.html")
	public String pagina12() {
		return "administrador/reportes/index";
	}

	@GetMapping("/administrador/perfil/index.html")
	public String pagina13() {
		return "administrador/perfil/index";
	}

	@GetMapping("/administrador/gastos/index.html")
	public String pagina14() {
		return "administrador/gastos/index";
	}

	@GetMapping("/administrador/inicio/index.html")
	public String pagina15() {
		return "administrador/inicio/index";
	}

	@GetMapping("/administrador/actualizar-inventario/index.html")
	public String pagina16() {
		return "administrador/actualizar-inventario/index";
	}

	@GetMapping("/administrador/cambiar-contrasena/index.html")
	public String pagina17() {
		return "administrador/cambiar-contrasena/index";
	}

	@GetMapping("/administrador/empleados/index.html")
	public String pagina18() {
		return "administrador/empleados/index";
	}

	@GetMapping("/empleado/ventas/index.html")
	public String pagina19() {
		return "empleado/ventas/index";
	}

	@GetMapping("/empleado/caja/index.html")
	public String pagina20() {
		return "empleado/caja/index";
	}

	@GetMapping("/empleado/clientes/index.html")
	public String pagina21() {
		return "empleado/clientes/index";
	}

	@GetMapping("/empleado/inventario/index.html")
	public String pagina22() {
		return "empleado/inventario/index";
	}

	@GetMapping("/empleado/perfil-cliente/index.html")
	public String pagina23() {
		return "empleado/perfil-cliente/index";
	}

	@GetMapping("/empleado/cierre-caja/index.html")
	public String pagina24() {
		return "empleado/cierre-caja/index";
	}

	@GetMapping("/empleado/nuevo-cliente/index.html")
	public String pagina25() {
		return "empleado/nuevo-cliente/index";
	}

	@GetMapping("/empleado/inicio-sesion/index.html")
	public String pagina26() {
		return "empleado/inicio-sesion/index";
	}

	@GetMapping("/empleado/nueva-venta/index.html")
	public String pagina27() {
		return "empleado/nueva-venta/index";
	}

	@GetMapping("/empleado/inicio/index.html")
	public String pagina28() {
		return "empleado/inicio/index";
	}

	@GetMapping("/empleado/cambiar-contrasena/index.html")
	public String pagina29() {
		return "empleado/cambiar-contrasena/index";
	}

	@GetMapping("/cliente/finalizar-compra/index.html")
	public String pagina30() {
		return "cliente/finalizar-compra/index";
	}

	@GetMapping("/cliente/detalle-producto/index.html")
	public String pagina31() {
		return "cliente/detalle-producto/index";
	}

	@GetMapping("/cliente/inicio/index.html")
	public String pagina33() {
		return "cliente/inicio/index";
	}

	@GetMapping("/cliente/nosotros/index.html")
	public String pagina34() {
		return "cliente/nosotros/index";
	}
}

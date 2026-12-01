package com.sena.luttandonuts.config;

import com.sena.luttandonuts.model.*;
import com.sena.luttandonuts.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;


@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

	private final RolRepository roles;
	private final UsuarioRepository usuarios;
	private final CategoriaProductoRepository categorias;
	private final ProductoRepository productos;
	private final ClienteRepository clientes;
	private final MateriaPrimaRepository materiasPrimas;
	private final MesaRepository mesas;
	private final CajaRepository cajas;

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		Rol rolAdmin = asegurarRol("Administrador", "Gestiona productos, categorías, reportes, inventario y configuración general");
		Rol rolEmp = asegurarRol("Empleado", "Atiende ventas, pedidos, caja y operaciones del punto de venta");
		asegurarRol("Cliente", "Realiza compras o pedidos y consulta su información asociada");

		Usuario admin = asegurarUsuario("admin_luttan", "admin@luttandonuts.com", "Admin123*", "Aixa", "Sanchez", rolAdmin);
		asegurarUsuario("empleado_caja1", "empleado@luttandonuts.com", "Empleado123*", "Isabella", "Castañeda", rolEmp);
		asegurarUsuario("alucia", "alucia@luttan.com", "Empleado123*", "Adriana", "Lucia", rolEmp);
		asegurarUsuario("dherrera", "dherrera@luttan.com", "Empleado123*", "Diego", "Herrera", rolEmp);

		CategoriaProducto catClasicas = asegurarCategoria("Clásicas", "Donas tradicionales");
		CategoriaProducto catRellenas = asegurarCategoria("Rellenas", "Donas con relleno");
		CategoriaProducto catEspeciales = asegurarCategoria("Especiales", "Donas de preparación especial");
		CategoriaProducto catCajas = asegurarCategoria("Cajas", "Presentaciones en caja");

		asegurarProducto("Dona de Fresa", "Glaseado de fresa y lluvia de colores.", 4500, 3, 3,
				"https://images.unsplash.com/photo-1626094309830-abbb0c99da4a?crop=entropy&cs=tinysrgb&fit=crop&fm=jpg&q=85&w=600",
				ProductoEstadoEnum.DISPONIBLE, catClasicas.getIdCategoria());
		asegurarProducto("Dona de Chocolate", "Cacao intenso y cobertura cremosa.", 4500, 5, 3,
				"https://images.unsplash.com/photo-1562945431-ce2b63d5a7fe?crop=entropy&cs=tinysrgb&fit=crop&fm=jpg&q=85&w=600",
				ProductoEstadoEnum.DISPONIBLE, catClasicas.getIdCategoria());
		asegurarProducto("Dona Glaseada", "Dona clásica suave con glaseado dulce.", 3800, 24, 3,
				"https://images.unsplash.com/photo-1570727624862-3008fe67a6be?crop=entropy&cs=tinysrgb&fit=crop&fm=jpg&q=85&w=600",
				ProductoEstadoEnum.DISPONIBLE, catClasicas.getIdCategoria());
		asegurarProducto("Caja Surtida x6", "Una selección para compartir y disfrutar.", 26000, 12, 3,
				"https://images.unsplash.com/photo-1514517521153-1be72277b32f?crop=entropy&cs=tinysrgb&fit=crop&fm=jpg&q=85&w=600",
				ProductoEstadoEnum.DISPONIBLE, catCajas.getIdCategoria());
		asegurarProducto("Dona de Arequipe", "Dona esponjosa rellena de arequipe.", 5500, 12, 3,
				"https://images.unsplash.com/photo-1626094309830-abbb0c99da4a?crop=entropy&cs=tinysrgb&fit=crop&fm=jpg&q=85&w=600",
				ProductoEstadoEnum.DISPONIBLE, catRellenas.getIdCategoria());
		asegurarProducto("Dona de Crema Pastelera", "Rellena con suave crema pastelera artesanal.", 5500, 12, 3,
				"https://images.unsplash.com/photo-1570727624862-3008fe67a6be?crop=entropy&cs=tinysrgb&fit=crop&fm=jpg&q=85&w=600",
				ProductoEstadoEnum.DISPONIBLE, catRellenas.getIdCategoria());
		asegurarProducto("Dona de Frutos Rojos", "Relleno frutal con toque ácido y dulce.", 5800, 12, 3,
				"https://images.unsplash.com/photo-1626094309830-abbb0c99da4a?crop=entropy&cs=tinysrgb&fit=crop&fm=jpg&q=85&w=600",
				ProductoEstadoEnum.DISPONIBLE, catRellenas.getIdCategoria());
		asegurarProducto("Dona de Oreo", "Cobertura cremosa con trozos de galleta Oreo.", 6500, 12, 3,
				"https://images.unsplash.com/photo-1562945431-ce2b63d5a7fe?crop=entropy&cs=tinysrgb&fit=crop&fm=jpg&q=85&w=600",
				ProductoEstadoEnum.DISPONIBLE, catEspeciales.getIdCategoria());
		asegurarProducto("Dona de Chocofresa", "Combinación especial de chocolate y fresa.", 6500, 12, 3,
				"https://images.unsplash.com/photo-1626094309830-abbb0c99da4a?crop=entropy&cs=tinysrgb&fit=crop&fm=jpg&q=85&w=600",
				ProductoEstadoEnum.DISPONIBLE, catEspeciales.getIdCategoria());
		asegurarProducto("Dona de Confeti", "Glaseado festivo con chispas de colores.", 6200, 12, 3,
				"https://images.unsplash.com/photo-1514517521153-1be72277b32f?crop=entropy&cs=tinysrgb&fit=crop&fm=jpg&q=85&w=600",
				ProductoEstadoEnum.DISPONIBLE, catEspeciales.getIdCategoria());
		asegurarProducto("Caja Surtida x12", "Docena de donas artesanales surtidas.", 49000, 12, 3,
				"https://images.unsplash.com/photo-1514517521153-1be72277b32f?crop=entropy&cs=tinysrgb&fit=crop&fm=jpg&q=85&w=600",
				ProductoEstadoEnum.DISPONIBLE, catCajas.getIdCategoria());
		asegurarProducto("Caja de Clásicas x6", "Seis donas clásicas recién horneadas.", 24000, 12, 3,
				"https://images.unsplash.com/photo-1514517521153-1be72277b32f?crop=entropy&cs=tinysrgb&fit=crop&fm=jpg&q=85&w=600",
				ProductoEstadoEnum.DISPONIBLE, catCajas.getIdCategoria());
		asegurarProducto("Dona de Arándano", "Edición especial con glaseado de arándano.", 5200, 0, 3,
				"https://images.unsplash.com/photo-1626094309830-abbb0c99da4a?crop=entropy&cs=tinysrgb&fit=crop&fm=jpg&q=85&w=600",
				ProductoEstadoEnum.INACTIVO, catEspeciales.getIdCategoria());

		asegurarCliente("María López", "mlopez@email.com", "300-456-7890", "Calle 10 #15-20", ClienteTipoClienteEnum.NORMAL);
		asegurarCliente("Carlos Ruiz", "cruiz@email.com", "311-234-5678", "Carrera 8 #22-14", ClienteTipoClienteEnum.NORMAL);
		asegurarCliente("Juan Mora", "jmora@email.com", "320-345-6789", "Avenida 5 #11-40", ClienteTipoClienteEnum.NORMAL);

		asegurarMateriaPrima("Crema pastelera", "kg", "0.50", "2.00");
		asegurarMateriaPrima("Bolsas kraft", "unid", "0.00", "30.00");
		asegurarMateriaPrima("Harina premium", "kg", "1.20", "5.00");

		for (int numero : List.of(1, 2, 3, 4)) {
			if (mesas.findByNumero(numero).isEmpty()) {
				Mesa mesa = new Mesa();
				mesa.setNumero(numero);
				mesa.setCapacidad(4);
				mesa.setEstado(MesaEstadoEnum.LIBRE);
				mesas.save(mesa);
			}
		}

		if (cajas.count() == 0) {
			Caja caja = new Caja();
			caja.setFechaApertura(LocalDateTime.now());
			caja.setDineroBase(new BigDecimal("200000.00"));
			caja.setTotalIngresos(BigDecimal.ZERO);
			caja.setTotalEgresos(BigDecimal.ZERO);
			caja.setEstado(CajaEstadoEnum.ABIERTA);
			caja.setIdUsuario(admin.getIdUsuario());
			cajas.save(caja);
		}
	}

	private Rol asegurarRol(String nombre, String descripcion) {
		return roles.findByNombreRolIgnoreCase(nombre).orElseGet(() -> {
			Rol r = new Rol();
			r.setNombreRol(nombre);
			r.setDescripcion(descripcion);
			return roles.save(r);
		});
	}

	private Usuario asegurarUsuario(String usuarioNombre, String correo, String contrasena, String nombre, String apellido, Rol rol) {
		return usuarios.findByUsuarioIgnoreCase(usuarioNombre)
				.or(() -> usuarios.findByCorreoIgnoreCase(correo))
				.orElseGet(() -> {
					Usuario u = new Usuario();
					u.setUsuario(usuarioNombre);
					u.setCorreo(correo);
					u.setContrasenaHash(contrasena);
					u.setNombre(nombre);
					u.setApellido(apellido);
					u.setEstado(UsuarioEstadoEnum.ACTIVO);
					u.setIdRol(rol.getIdRol());
					u.setFechaCreacion(LocalDateTime.now());
					return usuarios.save(u);
				});
	}

	private CategoriaProducto asegurarCategoria(String nombre, String descripcion) {
		String objetivo = normalizar(nombre);
		return categorias.findAll().stream()
				.filter(c -> normalizar(c.getNombre()).equals(objetivo))
				.findFirst()
				.orElseGet(() -> {
					CategoriaProducto c = new CategoriaProducto();
					c.setNombre(nombre);
					c.setDescripcion(descripcion);
					c.setEstado(CategoriaProductoEstadoEnum.ACTIVA);
					return categorias.save(c);
				});
	}

	private void asegurarProducto(String nombre, String descripcion, int precio, int stock, int stockMinimo,
			String imagenUrl, ProductoEstadoEnum estado, Integer idCategoria) {
		if (productos.findByNombreIgnoreCase(nombre).isPresent()) {
			return;
		}
		Producto p = new Producto();
		p.setNombre(nombre);
		p.setDescripcion(descripcion);
		p.setPrecioUnitario(BigDecimal.valueOf(precio));
		p.setStock(stock);
		p.setStockMinimo(stockMinimo);
		p.setImagenUrl(imagenUrl);
		p.setEstado(estado);
		p.setIdCategoria(idCategoria);
		productos.save(p);
	}

	private void asegurarCliente(String nombre, String correo, String telefono, String direccion, ClienteTipoClienteEnum tipo) {
		if (clientes.findByCorreoIgnoreCase(correo).isPresent() || clientes.findByNombreIgnoreCase(nombre).isPresent()) {
			return;
		}
		Cliente c = new Cliente();
		c.setNombre(nombre);
		c.setCorreo(correo);
		c.setTelefono(telefono);
		c.setDireccion(direccion);
		c.setTipoCliente(tipo);
		c.setPuntosFidelidad(0);
		c.setFechaRegistro(LocalDateTime.now());
		clientes.save(c);
	}

	private void asegurarMateriaPrima(String nombre, String unidad, String stock, String stockMinimo) {
		if (materiasPrimas.findByNombreIgnoreCase(nombre).isPresent()) {
			return;
		}
		MateriaPrima m = new MateriaPrima();
		m.setNombre(nombre);
		m.setUnidadMedida(unidad);
		m.setStock(new BigDecimal(stock));
		m.setStockMinimo(new BigDecimal(stockMinimo));
		m.setEstado(MateriaPrimaEstadoEnum.ACTIVA);
		materiasPrimas.save(m);
	}

	private String normalizar(String texto) {
		if (texto == null) {
			return "";
		}
		return Normalizer.normalize(texto, Normalizer.Form.NFD)
				.replaceAll("\\p{M}", "")
				.toLowerCase(Locale.ROOT)
				.trim();
	}
}

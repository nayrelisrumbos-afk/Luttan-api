package com.sena.luttandonuts.controller.api;

import com.sena.luttandonuts.exception.OperacionException;
import com.sena.luttandonuts.model.Rol;
import com.sena.luttandonuts.model.Usuario;
import com.sena.luttandonuts.model.UsuarioEstadoEnum;
import com.sena.luttandonuts.repository.RolRepository;
import com.sena.luttandonuts.repository.UsuarioRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;


@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthApiController {

	public static final String SESION_USUARIO_ID = "luttan_usuario_id";

	private final UsuarioRepository usuarios;
	private final RolRepository roles;

	@PostMapping("/login")
	public Map<String, Object> login(@RequestBody Map<String, Object> body, HttpSession session) {
		String correoInput = texto(body.get("correo"));
		String identificador = correoInput.isEmpty() ? texto(body.get("usuario")) : correoInput;
		String contrasena = texto(body.get("contrasena"));
		String rolEsperado = texto(body.get("rol"));

		if (identificador.isEmpty() || contrasena.isEmpty()) {
			throw new OperacionException("Ingresa correo/usuario y contraseña");
		}

		Usuario usuario = usuarios.findByCorreoIgnoreCase(identificador)
				.or(() -> usuarios.findByUsuarioIgnoreCase(identificador))
				.orElseThrow(() -> new OperacionException("Credenciales incorrectas"));

		if (usuario.getEstado() != UsuarioEstadoEnum.ACTIVO) {
			throw new OperacionException("El usuario está inactivo");
		}

		if (!contrasena.equals(usuario.getContrasenaHash())) {
			throw new OperacionException("Credenciales incorrectas");
		}

		String rolNombre = roles.findById(usuario.getIdRol()).map(Rol::getNombreRol).orElse("Empleado");
		if ("administrador".equalsIgnoreCase(rolEsperado) && !"Administrador".equalsIgnoreCase(rolNombre)) {
			throw new OperacionException("Este usuario no tiene rol Administrador");
		}

		session.setAttribute(SESION_USUARIO_ID, usuario.getIdUsuario());
		Map<String, Object> res = aMapaUsuario(usuario, rolNombre);
		res.put("autenticado", true);
		return res;
	}

	@PostMapping("/logout")
	public Map<String, Object> logout(HttpSession session) {
		session.removeAttribute(SESION_USUARIO_ID);
		return Map.of("ok", true);
	}

	@GetMapping("/actual")
	public Map<String, Object> actual(@RequestParam(required = false) String rol, HttpSession session) {
		Object idObj = session.getAttribute(SESION_USUARIO_ID);
		if (idObj instanceof Integer id) {
			Optional<Usuario> encontrado = usuarios.findById(id);
			if (encontrado.isPresent()) {
				Usuario u = encontrado.get();
				String rolNombre = roles.findById(u.getIdRol()).map(Rol::getNombreRol).orElse("Empleado");
				Map<String, Object> res = aMapaUsuario(u, rolNombre);
				res.put("autenticado", true);
				return res;
			}
		}

		String rolObjetivo = "empleado".equalsIgnoreCase(rol) ? "Empleado" : "Administrador";
		Optional<Rol> r = roles.findByNombreRolIgnoreCase(rolObjetivo);
		Optional<Usuario> fallback = usuarios.findAllByOrderByIdUsuarioAsc().stream()
				.filter(u -> u.getEstado() == UsuarioEstadoEnum.ACTIVO
						&& r.map(x -> x.getIdRol().equals(u.getIdRol())).orElse(true))
				.findFirst();

		if (fallback.isEmpty()) {
			return Map.of("autenticado", false);
		}
		Usuario u = fallback.get();
		String rolNombre = roles.findById(u.getIdRol()).map(Rol::getNombreRol).orElse(rolObjetivo);
		Map<String, Object> res = aMapaUsuario(u, rolNombre);
		res.put("autenticado", false);
		return res;
	}

	@PutMapping("/perfil")
	public Map<String, Object> actualizarPerfil(@RequestBody Map<String, Object> body, HttpSession session) {
		Usuario u = resolverUsuarioActivo(session, "Administrador");
		String nombreCompleto = texto(body.get("nombreCompleto"));
		if (!nombreCompleto.isEmpty()) {
			String[] partes = nombreCompleto.split("\\s+", 2);
			u.setNombre(partes[0]);
			if (partes.length > 1) {
				u.setApellido(partes[1]);
			}
		}
		String correo = texto(body.get("correo"));
		if (!correo.isEmpty()) {
			u.setCorreo(correo);
		}
		usuarios.save(u);
		String rolNombre = roles.findById(u.getIdRol()).map(Rol::getNombreRol).orElse("Administrador");
		Map<String, Object> res = aMapaUsuario(u, rolNombre);
		res.put("ok", true);
		return res;
	}

	@PostMapping("/cambiar-contrasena")
	public Map<String, Object> cambiarContrasena(@RequestBody Map<String, Object> body, HttpSession session) {
		String nueva = texto(body.get("nueva"));
		String confirmar = texto(body.get("confirmar"));
		String rol = texto(body.get("rol"));
		if (nueva.length() < 4 || !nueva.equals(confirmar)) {
			throw new OperacionException("Las contraseñas no coinciden o son muy cortas");
		}
		Usuario u = resolverUsuarioActivo(session, "empleado".equalsIgnoreCase(rol) ? "Empleado" : "Administrador");
		u.setContrasenaHash(nueva);
		usuarios.save(u);
		return Map.of("ok", true, "mensaje", "Contraseña actualizada correctamente en MySQL.");
	}

	private Usuario resolverUsuarioActivo(HttpSession session, String rolDefecto) {
		Object idObj = session.getAttribute(SESION_USUARIO_ID);
		if (idObj instanceof Integer id) {
			Optional<Usuario> encontrado = usuarios.findById(id);
			if (encontrado.isPresent()) {
				return encontrado.get();
			}
		}
		Optional<Rol> r = roles.findByNombreRolIgnoreCase(rolDefecto);
		return usuarios.findAllByOrderByIdUsuarioAsc().stream()
				.filter(u -> r.map(x -> x.getIdRol().equals(u.getIdRol())).orElse(true))
				.findFirst()
				.orElseThrow(() -> new OperacionException("Usuario no encontrado"));
	}

	private Map<String, Object> aMapaUsuario(Usuario u, String rolNombre) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("idUsuario", u.getIdUsuario());
		m.put("usuario", u.getUsuario());
		m.put("nombre", u.getNombre());
		m.put("apellido", u.getApellido());
		m.put("nombreCompleto", (u.getNombre() + " " + u.getApellido()).trim());
		m.put("correo", u.getCorreo() != null ? u.getCorreo() : "");
		m.put("rol", rolNombre);
		String ini = (u.getNombre().isEmpty() ? "" : u.getNombre().substring(0, 1))
				+ (u.getApellido().isEmpty() ? "" : u.getApellido().substring(0, 1));
		m.put("iniciales", ini.toUpperCase());
		return m;
	}

	private String texto(Object v) {
		return v == null ? "" : String.valueOf(v).trim();
	}
}

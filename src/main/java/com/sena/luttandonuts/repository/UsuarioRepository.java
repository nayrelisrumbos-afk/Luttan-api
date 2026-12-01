package com.sena.luttandonuts.repository;

import com.sena.luttandonuts.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
	Optional<Usuario> findByUsuarioIgnoreCase(String usuario);

	Optional<Usuario> findByCorreoIgnoreCase(String correo);

	List<Usuario> findAllByOrderByIdUsuarioAsc();
}

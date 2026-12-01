package com.sena.luttandonuts.repository;

import com.sena.luttandonuts.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
}

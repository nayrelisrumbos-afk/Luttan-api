package com.sena.luttandonuts.repository;

import com.sena.luttandonuts.model.CategoriaProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CategoriaProductoRepository extends JpaRepository<CategoriaProducto, Integer> {
	Optional<CategoriaProducto> findByNombreIgnoreCase(String nombre);
}

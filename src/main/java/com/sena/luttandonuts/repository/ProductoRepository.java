package com.sena.luttandonuts.repository;

import com.sena.luttandonuts.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {
	@org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
	@org.springframework.data.jpa.repository.Query("select p from Producto p where p.idProducto = :id")
	java.util.Optional<Producto> bloquear(@org.springframework.data.repository.query.Param("id") Integer id);
}

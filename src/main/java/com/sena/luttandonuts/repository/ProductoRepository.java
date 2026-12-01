package com.sena.luttandonuts.repository;

import com.sena.luttandonuts.model.Producto;
import com.sena.luttandonuts.model.ProductoEstadoEnum;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select p from Producto p where p.idProducto = :id")
	Optional<Producto> bloquear(@Param("id") Integer id);

	Optional<Producto> findByNombreIgnoreCase(String nombre);

	List<Producto> findAllByOrderByIdProductoAsc();

	List<Producto> findByEstadoAndStockGreaterThanOrderByIdProductoAsc(ProductoEstadoEnum estado, Integer stock);
}

package com.sena.luttandonuts.repository;

import com.sena.luttandonuts.model.Gasto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GastoRepository extends JpaRepository<Gasto, Integer> {
	List<Gasto> findAllByOrderByFechaDesc();

	List<Gasto> findByIdCajaOrderByFechaDesc(Integer idCaja);
}

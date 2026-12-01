package com.sena.luttandonuts.repository;

import com.sena.luttandonuts.model.Caja;
import com.sena.luttandonuts.model.CajaEstadoEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CajaRepository extends JpaRepository<Caja, Integer> {
	Optional<Caja> findFirstByEstadoOrderByFechaAperturaDesc(CajaEstadoEnum estado);

	List<Caja> findAllByOrderByFechaAperturaDesc();
}

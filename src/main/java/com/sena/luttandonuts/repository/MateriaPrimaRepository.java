package com.sena.luttandonuts.repository;

import com.sena.luttandonuts.model.MateriaPrima;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MateriaPrimaRepository extends JpaRepository<MateriaPrima, Integer> {
	Optional<MateriaPrima> findByNombreIgnoreCase(String nombre);

	List<MateriaPrima> findAllByOrderByIdMateriaPrimaAsc();
}

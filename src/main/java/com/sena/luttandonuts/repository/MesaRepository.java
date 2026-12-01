package com.sena.luttandonuts.repository;

import com.sena.luttandonuts.model.Mesa;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MesaRepository extends JpaRepository<Mesa, Integer> {
	List<Mesa> findAllByOrderByNumeroAsc();

	Optional<Mesa> findByNumero(Integer numero);
}

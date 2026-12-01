package com.sena.luttandonuts.repository;

import com.sena.luttandonuts.model.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PagoRepository extends JpaRepository<Pago, Integer> {
	List<Pago> findByIdCajaOrderByFechaPagoDesc(Integer idCaja);

	List<Pago> findByIdPedido(Integer idPedido);
}

package com.sena.luttandonuts.repository;

import com.sena.luttandonuts.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {
	List<Pedido> findAllByOrderByFechaDesc();

	List<Pedido> findByIdClienteOrderByFechaDesc(Integer idCliente);
}

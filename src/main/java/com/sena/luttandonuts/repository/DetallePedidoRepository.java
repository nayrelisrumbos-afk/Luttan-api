package com.sena.luttandonuts.repository;

import com.sena.luttandonuts.model.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Integer> {
	List<DetallePedido> findByIdPedido(Integer idPedido);

	List<DetallePedido> findByIdPedidoIn(List<Integer> idsPedido);
}

package com.sena.luttandonuts.repository;

import com.sena.luttandonuts.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {
}

package com.sena.luttandonuts.repository;

import com.sena.luttandonuts.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Integer> {
}

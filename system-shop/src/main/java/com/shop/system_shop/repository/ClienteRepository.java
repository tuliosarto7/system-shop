package com.shop.system_shop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.shop.system_shop.model.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

}
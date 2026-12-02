package com.shop.system_shop.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shop.system_shop.model.UsoCredito;

public interface UsoCreditoRepository extends JpaRepository<UsoCredito, Long> {
    List<UsoCredito> findByVendaId(Long vendaId);
}

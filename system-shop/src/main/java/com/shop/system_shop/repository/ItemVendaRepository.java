package com.shop.system_shop.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.shop.system_shop.model.ItemVenda;

public interface ItemVendaRepository extends JpaRepository<ItemVenda, Long> {
    List<ItemVenda> findByVendaId(Long vendaId);
}
package com.shop.system_shop.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import com.shop.system_shop.model.Venda;

public interface VendaRepository extends JpaRepository<Venda, Long> {

    @Override
    @EntityGraph(attributePaths = {"itens", "itens.produto"})
    List<Venda> findAll();

    List<Venda> findByDataGreaterThanEqualAndDataLessThan(LocalDateTime inicio, LocalDateTime fim);
}
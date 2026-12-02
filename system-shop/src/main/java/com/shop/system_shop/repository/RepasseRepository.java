package com.shop.system_shop.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.shop.system_shop.model.Repasse;

public interface RepasseRepository extends JpaRepository<Repasse, Long> {
    List<Repasse> findByItemVendaVendaId(Long vendaId);

    List<Repasse> findByPagoEmGreaterThanEqualAndPagoEmLessThan(LocalDateTime inicio, LocalDateTime fim);
}

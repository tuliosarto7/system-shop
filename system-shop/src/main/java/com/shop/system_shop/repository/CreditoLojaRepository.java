package com.shop.system_shop.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shop.system_shop.model.CreditoLoja;

import jakarta.persistence.LockModeType;

public interface CreditoLojaRepository extends JpaRepository<CreditoLoja, Long> {

    List<CreditoLoja> findByCriadoEmGreaterThanEqualAndCriadoEmLessThan(LocalDateTime inicio, LocalDateTime fim);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from CreditoLoja c where c.cliente.id = :clienteId and c.venceEm >= :hoje and c.saldo > 0 order by c.venceEm, c.id")
    List<CreditoLoja> buscarDisponiveisParaConsumo(@Param("clienteId") Long clienteId, @Param("hoje") LocalDate hoje);
}

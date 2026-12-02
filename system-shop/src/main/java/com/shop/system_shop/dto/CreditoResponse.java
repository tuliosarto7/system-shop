package com.shop.system_shop.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.shop.system_shop.model.Cliente;
import com.shop.system_shop.model.CreditoLoja;

public record CreditoResponse(
        Long id,
        Cliente cliente,
        BigDecimal valor,
        BigDecimal saldo,
        String observacao,
        LocalDateTime criadoEm,
        LocalDate venceEm,
        boolean vencido,
        boolean usado
) {

    public static CreditoResponse de(CreditoLoja credito) {
        return new CreditoResponse(
                credito.getId(),
                credito.getCliente(),
                credito.getValor(),
                credito.getSaldo(),
                credito.getObservacao(),
                credito.getCriadoEm(),
                credito.getVenceEm(),
                credito.estaVencido(LocalDate.now()),
                credito.foiUsado()
        );
    }
}

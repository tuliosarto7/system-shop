package com.shop.system_shop.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import com.shop.system_shop.model.FormaPagamento;

public record ResumoCaixaResponse(
        LocalDate data,
        int quantidadeVendas,
        BigDecimal totalVendido,
        Map<FormaPagamento, BigDecimal> recebidoPorForma,
        BigDecimal creditoTrocaUsado,
        int quantidadeTrocas,
        BigDecimal creditoConcedido,
        int quantidadeRepassesPagos,
        BigDecimal repassesPagos
) {
}

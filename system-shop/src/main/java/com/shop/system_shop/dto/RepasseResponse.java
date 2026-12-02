package com.shop.system_shop.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.shop.system_shop.model.Cliente;
import com.shop.system_shop.model.Repasse;
import com.shop.system_shop.model.StatusRepasse;
import com.shop.system_shop.model.Venda;

public record RepasseResponse(
        Long id,
        Cliente consignante,
        String produtoNome,
        Long vendaId,
        LocalDateTime vendidoEm,
        BigDecimal valor,
        StatusRepasse status,
        LocalDateTime pagoEm
) {

    public static RepasseResponse de(Repasse repasse) {
        Venda venda = repasse.getItemVenda().getVenda();

        return new RepasseResponse(
                repasse.getId(),
                repasse.getConsignante(),
                repasse.getItemVenda().getProduto().getNome(),
                venda.getId(),
                venda.getData(),
                repasse.getValor(),
                repasse.getStatus(),
                repasse.getPagoEm()
        );
    }
}

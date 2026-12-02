package com.shop.system_shop;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.test.util.ReflectionTestUtils;

import com.shop.system_shop.dto.ItemVendaDTO;
import com.shop.system_shop.dto.VendaDTO;
import com.shop.system_shop.model.Cliente;
import com.shop.system_shop.model.FormaPagamento;
import com.shop.system_shop.model.Produto;

final class VendaDeTeste {

    private VendaDeTeste() {}

    static VendaDTO dto(Cliente cliente, Produto produto, String creditoUsado, FormaPagamento formaPagamento) {
        ItemVendaDTO item = new ItemVendaDTO();
        item.setProdutoId(produto.getId());
        item.setQuantidade(1);
        item.setPreco_unitario(produto.getPreco());

        VendaDTO dto = new VendaDTO();
        ReflectionTestUtils.setField(dto, "clienteId", cliente.getId());
        ReflectionTestUtils.setField(dto, "itens", List.of(item));
        ReflectionTestUtils.setField(dto, "creditoUsado", new BigDecimal(creditoUsado));
        ReflectionTestUtils.setField(dto, "formaPagamento", formaPagamento);
        return dto;
    }

    static void assertValor(String esperado, BigDecimal obtido) {
        assertEquals(0, new BigDecimal(esperado).compareTo(obtido), "esperado " + esperado + ", obtido " + obtido);
    }
}

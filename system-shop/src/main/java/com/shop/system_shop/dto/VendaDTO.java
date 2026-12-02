package com.shop.system_shop.dto;

import java.math.BigDecimal;
import java.util.List;

import com.shop.system_shop.model.FormaPagamento;

public class VendaDTO {

    private Long clienteId;

    public Long getClienteId() {
        return clienteId;
    }

    private BigDecimal creditoUsado;

    public BigDecimal getCreditoUsado() {
        return creditoUsado;
    }

    private FormaPagamento formaPagamento;

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    private List<ItemVendaDTO> itens;

    public List<ItemVendaDTO> getItens() {
        return itens;
    }



}

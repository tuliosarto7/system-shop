package com.shop.system_shop.dto;

import java.util.List;

public class VendaDTO {

    private Long clienteId;

    public Long getClienteId() {
        return clienteId;
    }

    private List<ItemVendaDTO> itens;

    public List<ItemVendaDTO> getItens() {
        return itens;
    }



}

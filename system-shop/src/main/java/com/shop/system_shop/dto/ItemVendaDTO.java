package com.shop.system_shop.dto;

public class ItemVendaDTO {

    private Long produtoId;
    private Integer quantidade;

      public void setProdutoId(Long produtoId) {
        this.produtoId = produtoId;
    }

    public Long getProdutoId() {
        return produtoId;
    }
    

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public Integer getQuantidade() {
        return quantidade;
    }
    
}

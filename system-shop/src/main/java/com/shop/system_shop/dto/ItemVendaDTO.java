package com.shop.system_shop.dto;

import java.math.BigDecimal;

public class ItemVendaDTO {

    private Long produtoId;
    private Integer quantidade;
    private BigDecimal preco_unitario;


      public BigDecimal getPreco_unitario() {
        return preco_unitario;
    }

    public void setPreco_unitario(BigDecimal preco_unitario) {
        this.preco_unitario = preco_unitario;
    }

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

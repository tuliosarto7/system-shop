package com.shop.system_shop.dto;

import java.math.BigDecimal;

import com.shop.system_shop.model.EstadoPeca;
import com.shop.system_shop.model.GeneroPeca;
import com.shop.system_shop.model.OrigemProduto;

public class ProdutoDTO {

    private String nome;
    private String descricao;
    private BigDecimal preco;
    private Integer estoque;
    private OrigemProduto origem;
    private Long consignanteId;
    private BigDecimal valorRepasse;

    private String tamanho;
    private String marca;
    private GeneroPeca genero;
    private EstadoPeca estado;

    public String getTamanho() {
        return tamanho;
    }

    public void setTamanho(String tamanho) {
        this.tamanho = tamanho;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public GeneroPeca getGenero() {
        return genero;
    }

    public void setGenero(GeneroPeca genero) {
        this.genero = genero;
    }

    public EstadoPeca getEstado() {
        return estado;
    }

    public void setEstado(EstadoPeca estado) {
        this.estado = estado;
    }

    public OrigemProduto getOrigem() {
        return origem;
    }

    public void setOrigem(OrigemProduto origem) {
        this.origem = origem;
    }

    public Long getConsignanteId() {
        return consignanteId;
    }

    public void setConsignanteId(Long consignanteId) {
        this.consignanteId = consignanteId;
    }

    public BigDecimal getValorRepasse() {
        return valorRepasse;
    }

    public void setValorRepasse(BigDecimal valorRepasse) {
        this.valorRepasse = valorRepasse;
    }

    public Integer getEstoque() {
        return estoque;
    }

    public void setEstoque(Integer estoque) {
        this.estoque = estoque;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }
}
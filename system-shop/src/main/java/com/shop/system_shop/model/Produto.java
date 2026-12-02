package com.shop.system_shop.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name="produto")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    private String descricao;

    private BigDecimal preco;

    private Integer estoque;

    @Enumerated(EnumType.STRING)
    private OrigemProduto origem;

    @ManyToOne
    @JoinColumn(name = "consignante_id")
    private Cliente consignante;

    private BigDecimal valorRepasse;

    @Version
    @Column(nullable = false)
    private long versao;

    private String tamanho;

    private String marca;

    @Enumerated(EnumType.STRING)
    private GeneroPeca genero;

    @Enumerated(EnumType.STRING)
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
        return origem == null ? OrigemProduto.PROPRIA : origem;
    }

    public void setOrigem(OrigemProduto origem) {
        this.origem = origem;
    }

    public Cliente getConsignante() {
        return consignante;
    }

    public void setConsignante(Cliente consignante) {
        this.consignante = consignante;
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


    public Produto() {}

    
    public Long getId() {
        return id;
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

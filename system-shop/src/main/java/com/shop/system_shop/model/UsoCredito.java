package com.shop.system_shop.model;

import java.math.BigDecimal;

import jakarta.persistence.*;

@Entity
@Table(name = "uso_credito")
public class UsoCredito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "venda_id", nullable = false)
    private Venda venda;

    @ManyToOne
    @JoinColumn(name = "credito_id", nullable = false)
    private CreditoLoja credito;

    @Column(nullable = false)
    private BigDecimal valor;

    protected UsoCredito() {}

    public UsoCredito(Venda venda, CreditoLoja credito, BigDecimal valor) {
        this.venda = venda;
        this.credito = credito;
        this.valor = valor;
    }

    public CreditoLoja getCredito() {
        return credito;
    }

    public BigDecimal getValor() {
        return valor;
    }
}

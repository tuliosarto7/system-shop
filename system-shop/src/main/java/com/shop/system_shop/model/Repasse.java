package com.shop.system_shop.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "repasse")
public class Repasse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "consignante_id")
    private Cliente consignante;

    @ManyToOne
    @JoinColumn(name = "itemvenda_id")
    private ItemVenda itemVenda;

    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    private StatusRepasse status;

    private LocalDateTime pagoEm;

    public Long getId() {
        return id;
    }

    public Cliente getConsignante() {
        return consignante;
    }

    public void setConsignante(Cliente consignante) {
        this.consignante = consignante;
    }

    public ItemVenda getItemVenda() {
        return itemVenda;
    }

    public void setItemVenda(ItemVenda itemVenda) {
        this.itemVenda = itemVenda;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public StatusRepasse getStatus() {
        return status;
    }

    public void setStatus(StatusRepasse status) {
        this.status = status;
    }

    public LocalDateTime getPagoEm() {
        return pagoEm;
    }

    public void setPagoEm(LocalDateTime pagoEm) {
        this.pagoEm = pagoEm;
    }
}

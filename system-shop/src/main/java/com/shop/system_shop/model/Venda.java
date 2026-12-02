package com.shop.system_shop.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


import jakarta.persistence.*;

@Entity
@Table(name="venda")
public class Venda {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime data;

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;


    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Long getId() {
        return id;
    }

    @OneToMany(mappedBy = "venda")
    private List<ItemVenda> itens = new ArrayList<>();

    public List<ItemVenda> getItens() {
        return itens;
    }


    @Column(nullable = false)
    private BigDecimal totalVenda;

    public BigDecimal getTotalVenda() {
        return totalVenda;
    }

    public void setTotalVenda(BigDecimal totalVenda) {
        this.totalVenda = totalVenda;
    }

    private BigDecimal creditoUsado;

    public BigDecimal getCreditoUsado() {
        return creditoUsado == null ? BigDecimal.ZERO : creditoUsado;
    }

    public void setCreditoUsado(BigDecimal creditoUsado) {
        this.creditoUsado = creditoUsado;
    }

    @Enumerated(EnumType.STRING)
    private FormaPagamento formaPagamento;

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(FormaPagamento formaPagamento) {
        this.formaPagamento = formaPagamento;
    }

    public LocalDateTime getData(){
        return data;
    }
    
    public void setData(LocalDateTime data) {
        this.data = data;
    }

}

package com.shop.system_shop.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;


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

    public Long getId(Long id) {
        return id;
    }


    @Column(nullable = false)
    private BigDecimal totalVenda;

    public BigDecimal getTotalVenda() {
        return totalVenda;
    }

    public void setTotalVenda(BigDecimal totalVenda) {
        this.totalVenda = totalVenda;
    }

    public LocalDateTime getData(){
        return data;
    }
    
    public void setData(LocalDateTime data) {
        this.data = data;
    }

}

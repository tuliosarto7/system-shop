package com.shop.system_shop.exception;

public class EstoqueInsuficienteException extends RuntimeException {

    public EstoqueInsuficienteException(){
        super("Estoque insuficiente para realizar a venda");
    }

}
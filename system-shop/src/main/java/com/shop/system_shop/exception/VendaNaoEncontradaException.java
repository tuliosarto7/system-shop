package com.shop.system_shop.exception;

public class VendaNaoEncontradaException extends RuntimeException {

    public VendaNaoEncontradaException(Long id){
        super("Venda não encontrada com id: " + id);
    }

}

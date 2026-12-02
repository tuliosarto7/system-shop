package com.shop.system_shop.exception;

public class CreditoNaoEncontradoException extends RuntimeException {

    public CreditoNaoEncontradoException(Long id){
        super("Crédito não encontrado com ID: " + id);
    }

}

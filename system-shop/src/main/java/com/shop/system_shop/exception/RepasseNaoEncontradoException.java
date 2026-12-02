package com.shop.system_shop.exception;

public class RepasseNaoEncontradoException extends RuntimeException {

    public RepasseNaoEncontradoException(Long id){
        super("Repasse não encontrado com id: " + id);
    }

}

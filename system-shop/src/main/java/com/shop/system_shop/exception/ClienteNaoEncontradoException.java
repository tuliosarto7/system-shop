package com.shop.system_shop.exception;

public class ClienteNaoEncontradoException extends RuntimeException {

    public ClienteNaoEncontradoException(Long id){
        super("Cliente não encontrado com id: " + id);
    }

}
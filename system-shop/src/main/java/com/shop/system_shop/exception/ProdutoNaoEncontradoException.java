package com.shop.system_shop.exception;

public class ProdutoNaoEncontradoException extends RuntimeException {

    public ProdutoNaoEncontradoException(Long id){
        super("Produto não encontrado com id: " + id);
    }

}
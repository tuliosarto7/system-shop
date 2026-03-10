package com.shop.system_shop.service;


import com.shop.system_shop.dto.ProdutoDTO;
import com.shop.system_shop.exception.ProdutoNaoEncontradoException;
import com.shop.system_shop.model.Produto;
import com.shop.system_shop.repository.ProdutoRepository;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;

    public ProdutoService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    
    public List<Produto> listarProdutos(){
        return produtoRepository.findAll();
    }

    public Produto buscarPorId(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado"));
    }

    public void deleteProduto(Long id) {

        Produto produto = produtoRepository.findById(id)
        .orElseThrow(()-> new RuntimeException("Produto não encontrado"));

        produtoRepository.delete(produto);
    }

    public Produto criarProduto(ProdutoDTO dto){

        Produto produto = new Produto();
        produto.setNome(dto.getNome());
        produto.setDescricao(dto.getDescricao());
        produto.setPreco(dto.getPreco());
        produto.setEstoque(dto.getEstoque());

        return produtoRepository.save(produto);
    }

     public Produto atualizarProduto(Long id, ProdutoDTO dto) {

        Produto produto = buscarPorId(id);

        produto.setNome(dto.getNome());
        produto.setDescricao(dto.getDescricao());
        produto.setPreco(dto.getPreco());

        return produtoRepository.save(produto);
    }

    public Produto adicionarEstoque(Long id, Integer quantidade){

    Produto produto = produtoRepository.findById(id)
            .orElseThrow(() -> new ProdutoNaoEncontradoException(id));

    produto.setEstoque(
            produto.getEstoque() + quantidade
    );

    return produtoRepository.save(produto);
    }

}
package com.shop.system_shop.service;


import com.shop.system_shop.dto.ProdutoDTO;
import com.shop.system_shop.exception.ProdutoNaoEncontradoException;
import com.shop.system_shop.exception.RegraDeNegocioException;
import com.shop.system_shop.model.OrigemProduto;
import com.shop.system_shop.model.Produto;
import com.shop.system_shop.repository.ProdutoRepository;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final ClienteService clienteService;

    public ProdutoService(ProdutoRepository produtoRepository, ClienteService clienteService) {
        this.produtoRepository = produtoRepository;
        this.clienteService = clienteService;
    }

    
    public List<Produto> listarProdutos(){
        return produtoRepository.findAll();
    }

    public Produto buscarPorId(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new ProdutoNaoEncontradoException(id));
    }

    public void deleteProduto(Long id) {

        Produto produto = produtoRepository.findById(id)
        .orElseThrow(()-> new ProdutoNaoEncontradoException(id));

        produtoRepository.delete(produto);
    }

    public Produto criarProduto(ProdutoDTO dto){

        Produto produto = new Produto();
        aplicarDados(produto, dto);
        produto.setEstoque(produto.getOrigem() == OrigemProduto.CONSIGNADA ? 1 : dto.getEstoque());

        return produtoRepository.save(produto);
    }

    private void aplicarDados(Produto produto, ProdutoDTO dto) {
        produto.setNome(dto.getNome());
        produto.setDescricao(dto.getDescricao());
        produto.setPreco(dto.getPreco());
        produto.setTamanho(dto.getTamanho());
        produto.setMarca(dto.getMarca());
        produto.setGenero(dto.getGenero());
        produto.setEstado(dto.getEstado());
        aplicarOrigem(produto, dto);
    }

    private void aplicarOrigem(Produto produto, ProdutoDTO dto) {

        if (dto.getOrigem() != OrigemProduto.CONSIGNADA) {
            produto.setOrigem(OrigemProduto.PROPRIA);
            produto.setConsignante(null);
            produto.setValorRepasse(null);
            return;
        }

        if (dto.getConsignanteId() == null) {
            throw new RegraDeNegocioException("Informe a consignante do produto consignado");
        }

        if (dto.getValorRepasse() == null || dto.getValorRepasse().signum() <= 0) {
            throw new RegraDeNegocioException("Informe um valor de repasse maior que zero");
        }

        if (dto.getPreco() == null || dto.getValorRepasse().compareTo(dto.getPreco()) > 0) {
            throw new RegraDeNegocioException("O valor de repasse não pode ser maior que o preço de venda");
        }

        produto.setOrigem(OrigemProduto.CONSIGNADA);
        produto.setConsignante(clienteService.buscarPorId(dto.getConsignanteId()));
        produto.setValorRepasse(dto.getValorRepasse());
    }

     public Produto atualizarProduto(Long id, ProdutoDTO dto) {

        Produto produto = buscarPorId(id);

        aplicarDados(produto, dto);

        if (produto.getOrigem() == OrigemProduto.CONSIGNADA && produto.getEstoque() > 1) {
            throw new RegraDeNegocioException("Produto consignado tem estoque único: este produto tem mais de 1 unidade em estoque");
        }

        return produtoRepository.save(produto);
    }

    public Produto adicionarEstoque(Long id, Integer quantidade){

    Produto produto = produtoRepository.findById(id)
            .orElseThrow(() -> new ProdutoNaoEncontradoException(id));

    if (produto.getOrigem() == OrigemProduto.CONSIGNADA) {
        throw new RegraDeNegocioException("Produto consignado tem estoque único");
    }

    produto.setEstoque(
            produto.getEstoque() + quantidade
    );

    return produtoRepository.save(produto);
    }

}
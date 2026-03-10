package com.shop.system_shop.controller;

import com.shop.system_shop.dto.ProdutoDTO;
import com.shop.system_shop.dto.EstoqueDTO;
import com.shop.system_shop.model.Produto;
import com.shop.system_shop.service.ProdutoService;

import java.util.List;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/produto")
public class ProdutoController {

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    
    }
    
    @GetMapping
    public List<Produto> listar() {
        return produtoService.listarProdutos();
    }

    @PostMapping
    public Produto criarProduto(@RequestBody ProdutoDTO dto){
        return produtoService.criarProduto(dto);
    }

    @PutMapping("/{id}")
    public Produto atualizar(@PathVariable Long id, @RequestBody ProdutoDTO dto) {
        return produtoService.atualizarProduto(id, dto);
    }

    @DeleteMapping("/{id}")
    public void deletar(@PathVariable Long id) {
        produtoService.deleteProduto(id);
    }

    @PutMapping("/{id}/entrada-estoque")
        public Produto adicionarEstoque(
            @PathVariable Long id,
            @RequestBody EstoqueDTO dto){

                return produtoService.adicionarEstoque(id, dto.getQuantidade());

            }
            
}
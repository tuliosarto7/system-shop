package com.shop.system_shop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;

import com.shop.system_shop.model.Produto;
import com.shop.system_shop.repository.ProdutoRepository;

@SpringBootTest
@ActiveProfiles("h2")
class EstoqueConcorrenteTests {

    @Autowired
    private ProdutoRepository produtoRepository;

    @Test
    void segundaBaixaSobreOMesmoEstoqueLidoERecusada() {
        Produto produto = new Produto();
        produto.setNome("Bebê conforto");
        produto.setPreco(new BigDecimal("400.00"));
        produto.setEstoque(1);
        Long id = produtoRepository.save(produto).getId();

        Produto leituraDaPrimeiraVenda = produtoRepository.findById(id).orElseThrow();
        Produto leituraDaSegundaVenda = produtoRepository.findById(id).orElseThrow();

        leituraDaPrimeiraVenda.setEstoque(0);
        produtoRepository.save(leituraDaPrimeiraVenda);

        leituraDaSegundaVenda.setEstoque(0);
        assertThrows(ObjectOptimisticLockingFailureException.class, () -> produtoRepository.save(leituraDaSegundaVenda));
        assertEquals(0, produtoRepository.findById(id).orElseThrow().getEstoque());
    }
}

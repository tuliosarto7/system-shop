package com.shop.system_shop;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.shop.system_shop.dto.CreditoDTO;
import com.shop.system_shop.dto.ResumoCaixaResponse;
import com.shop.system_shop.model.Cliente;
import com.shop.system_shop.model.FormaPagamento;
import com.shop.system_shop.model.OrigemProduto;
import com.shop.system_shop.model.Produto;
import com.shop.system_shop.model.Venda;
import com.shop.system_shop.repository.ClienteRepository;
import com.shop.system_shop.repository.ProdutoRepository;
import com.shop.system_shop.repository.RepasseRepository;
import com.shop.system_shop.service.CaixaService;
import com.shop.system_shop.service.CreditoService;
import com.shop.system_shop.service.RepasseService;
import com.shop.system_shop.service.VendaService;

@SpringBootTest
@ActiveProfiles("h2")
class ResumoDeCaixaTests {

    @Autowired
    private CaixaService caixaService;

    @Autowired
    private VendaService vendaService;

    @Autowired
    private CreditoService creditoService;

    @Autowired
    private RepasseService repasseService;

    @Autowired
    private RepasseRepository repasseRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Test
    void resumoSomaVendasTrocasERepassesDoDia() {
        Cliente cliente = new Cliente();
        cliente.setNome("Ana");
        cliente = clienteRepository.save(cliente);

        Produto carrinho = new Produto();
        carrinho.setNome("Carrinho");
        carrinho.setPreco(new BigDecimal("300.00"));
        carrinho.setEstoque(1);
        carrinho.setOrigem(OrigemProduto.CONSIGNADA);
        carrinho.setConsignante(cliente);
        carrinho.setValorRepasse(new BigDecimal("200.00"));
        carrinho = produtoRepository.save(carrinho);

        ResumoCaixaResponse antes = caixaService.resumoDoDia(LocalDate.now());

        creditoService.lancarCredito(new CreditoDTO(cliente.getId(), new BigDecimal("50.00"), "3 bodies"));
        Venda venda = vendaService.criarVenda(VendaDeTeste.dto(cliente, carrinho, "50.00", FormaPagamento.PIX));
        repasseService.pagar(repasseRepository.findByItemVendaVendaId(venda.getId()).get(0).getId());

        ResumoCaixaResponse depois = caixaService.resumoDoDia(LocalDate.now());

        assertEquals(antes.quantidadeVendas() + 1, depois.quantidadeVendas());
        assertDiferenca("300.00", antes.totalVendido(), depois.totalVendido());
        assertDiferenca("250.00", antes.recebidoPorForma().get(FormaPagamento.PIX), depois.recebidoPorForma().get(FormaPagamento.PIX));
        assertDiferenca("0.00", antes.recebidoPorForma().get(FormaPagamento.DINHEIRO), depois.recebidoPorForma().get(FormaPagamento.DINHEIRO));
        assertDiferenca("50.00", antes.creditoTrocaUsado(), depois.creditoTrocaUsado());
        assertEquals(antes.quantidadeTrocas() + 1, depois.quantidadeTrocas());
        assertDiferenca("50.00", antes.creditoConcedido(), depois.creditoConcedido());
        assertEquals(antes.quantidadeRepassesPagos() + 1, depois.quantidadeRepassesPagos());
        assertDiferenca("200.00", antes.repassesPagos(), depois.repassesPagos());

        assertEquals(0, caixaService.resumoDoDia(LocalDate.now().minusDays(1)).quantidadeVendas());
    }

    private static void assertDiferenca(String esperada, BigDecimal antes, BigDecimal depois) {
        VendaDeTeste.assertValor(esperada, depois.subtract(antes));
    }
}

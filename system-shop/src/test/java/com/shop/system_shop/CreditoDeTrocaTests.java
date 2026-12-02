package com.shop.system_shop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;

import com.shop.system_shop.dto.CreditoDTO;
import com.shop.system_shop.dto.CreditoResponse;
import com.shop.system_shop.dto.ItemVendaDTO;
import com.shop.system_shop.dto.VendaDTO;
import com.shop.system_shop.exception.RegraDeNegocioException;
import com.shop.system_shop.model.Cliente;
import com.shop.system_shop.model.CreditoLoja;
import com.shop.system_shop.model.FormaPagamento;
import com.shop.system_shop.model.Produto;
import com.shop.system_shop.model.Venda;
import com.shop.system_shop.repository.ClienteRepository;
import com.shop.system_shop.repository.CreditoLojaRepository;
import com.shop.system_shop.repository.ProdutoRepository;
import com.shop.system_shop.service.CreditoService;
import com.shop.system_shop.service.VendaService;

@SpringBootTest
@ActiveProfiles("h2")
class CreditoDeTrocaTests {

    @Autowired
    private CreditoService creditoService;

    @Autowired
    private VendaService vendaService;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private CreditoLojaRepository creditoRepository;

    private Cliente cliente;
    private Produto produto;

    @BeforeEach
    void criarClienteEProduto() {
        cliente = new Cliente();
        cliente.setNome("Maria");
        cliente = clienteRepository.save(cliente);

        produto = new Produto();
        produto.setNome("Macacão");
        produto.setPreco(new BigDecimal("80.00"));
        produto.setEstoque(5);
        produto = produtoRepository.save(produto);
    }

    @Test
    void creditoAbateAVendaEORestoExigeFormaDePagamento() {
        lancar("50.00");

        Venda venda = vendaService.criarVenda(venda("50.00", FormaPagamento.PIX));

        assertValor("80.00", venda.getTotalVenda());
        assertValor("50.00", venda.getCreditoUsado());
        assertEquals(FormaPagamento.PIX, venda.getFormaPagamento());
        assertValor("0.00", saldoDoCliente());

        assertThrows(RegraDeNegocioException.class, () -> vendaService.criarVenda(venda("0.00", null)));
    }

    @Test
    void creditoQueCobreAVendaDispensaFormaDePagamento() {
        lancar("100.00");

        Venda venda = vendaService.criarVenda(venda("80.00", FormaPagamento.DINHEIRO));

        assertNull(venda.getFormaPagamento());
        assertValor("20.00", saldoDoCliente());
    }

    @Test
    void vendaRecusadaNaoMexeNoSaldoNemNoEstoque() {
        lancar("30.00");

        assertThrows(RegraDeNegocioException.class, () -> vendaService.criarVenda(venda("50.00", FormaPagamento.PIX)));
        assertThrows(RegraDeNegocioException.class, () -> vendaService.criarVenda(venda("90.00", null)));

        assertValor("30.00", saldoDoCliente());
        assertEquals(5, produtoRepository.findById(produto.getId()).orElseThrow().getEstoque());
    }

    @Test
    void creditoVencidoNaoPodeSerUsado() {
        CreditoResponse lancado = lancar("50.00");
        CreditoLoja credito = creditoRepository.findById(lancado.id()).orElseThrow();
        credito.setVenceEm(LocalDate.now().minusDays(1));
        creditoRepository.save(credito);

        assertThrows(RegraDeNegocioException.class, () -> vendaService.criarVenda(venda("50.00", FormaPagamento.PIX)));
    }

    @Test
    void consomePrimeiroOCreditoQueVenceAntes() {
        CreditoResponse maisNovo = lancar("40.00");
        CreditoResponse maisAntigo = lancar("40.00");
        CreditoLoja antigo = creditoRepository.findById(maisAntigo.id()).orElseThrow();
        antigo.setVenceEm(LocalDate.now().plusDays(10));
        creditoRepository.save(antigo);

        vendaService.criarVenda(venda("50.00", FormaPagamento.PIX));

        assertValor("0.00", creditoRepository.findById(maisAntigo.id()).orElseThrow().getSaldo());
        assertValor("30.00", creditoRepository.findById(maisNovo.id()).orElseThrow().getSaldo());
    }

    @Test
    void cancelarAVendaDevolveOCreditoELiberaAExclusao() {
        CreditoResponse lancado = lancar("50.00");
        Venda venda = vendaService.criarVenda(venda("50.00", FormaPagamento.PIX));

        assertThrows(RegraDeNegocioException.class, () -> creditoService.excluirCredito(lancado.id()));

        vendaService.cancelarVenda(venda.getId());

        assertValor("50.00", saldoDoCliente());
        creditoService.excluirCredito(lancado.id());
        assertValor("0.00", saldoDoCliente());
    }

    @Test
    void valorDoCreditoPrecisaSerPositivo() {
        assertThrows(RegraDeNegocioException.class, () -> lancar("0.00"));
    }

    private CreditoResponse lancar(String valor) {
        return creditoService.lancarCredito(new CreditoDTO(cliente.getId(), new BigDecimal(valor), "2 bodies"));
    }

    private VendaDTO venda(String creditoUsado, FormaPagamento formaPagamento) {
        ItemVendaDTO item = new ItemVendaDTO();
        item.setProdutoId(produto.getId());
        item.setQuantidade(1);
        item.setPreco_unitario(produto.getPreco());

        VendaDTO dto = new VendaDTO();
        ReflectionTestUtils.setField(dto, "clienteId", cliente.getId());
        ReflectionTestUtils.setField(dto, "itens", List.of(item));
        ReflectionTestUtils.setField(dto, "creditoUsado", new BigDecimal(creditoUsado));
        ReflectionTestUtils.setField(dto, "formaPagamento", formaPagamento);
        return dto;
    }

    private BigDecimal saldoDoCliente() {
        return creditoService.listarCreditos().stream()
                .filter(credito -> credito.cliente().getId().equals(cliente.getId()))
                .map(CreditoResponse::saldo)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static void assertValor(String esperado, BigDecimal obtido) {
        assertEquals(0, new BigDecimal(esperado).compareTo(obtido), "esperado " + esperado + ", obtido " + obtido);
    }
}

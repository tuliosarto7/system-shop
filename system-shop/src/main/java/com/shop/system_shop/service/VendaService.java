package com.shop.system_shop.service;

import com.shop.system_shop.dto.ItemVendaDTO;
import com.shop.system_shop.dto.VendaDTO;
import com.shop.system_shop.exception.ClienteNaoEncontradoException;
import com.shop.system_shop.exception.EstoqueInsuficienteException;
import com.shop.system_shop.exception.ProdutoNaoEncontradoException;
import com.shop.system_shop.exception.RegraDeNegocioException;
import com.shop.system_shop.exception.VendaComRepassePagoException;
import com.shop.system_shop.exception.VendaNaoEncontradaException;
import com.shop.system_shop.model.ItemVenda;
import com.shop.system_shop.model.OrigemProduto;
import com.shop.system_shop.model.Produto;
import com.shop.system_shop.model.Repasse;
import com.shop.system_shop.model.StatusRepasse;
import com.shop.system_shop.model.Venda;
import com.shop.system_shop.repository.*;
import com.shop.system_shop.model.Cliente;

import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class VendaService {
    
    private final ProdutoRepository produtoRepository;
    private final VendaRepository vendaRepository;
    private final ItemVendaRepository itemVendaRepository;
    private final ClienteRepository clienteRepository;
    private final RepasseRepository repasseRepository;
    private final CreditoService creditoService;


    public VendaService(
            ProdutoRepository produtoRepository,
            VendaRepository vendaRepository,
            ItemVendaRepository itemVendaRepository,
            ClienteRepository clienteRepository,
            RepasseRepository repasseRepository,
            CreditoService creditoService
    ){
        this.creditoService = creditoService;
        this.produtoRepository = produtoRepository;
        this.vendaRepository = vendaRepository;
        this.itemVendaRepository = itemVendaRepository;
        this.clienteRepository = clienteRepository;
        this.repasseRepository = repasseRepository;
    }


    public List<Venda> listarVendas(){
        return vendaRepository.findAll();
    }

    public Venda buscarVendaPorId(Long id){
        return vendaRepository.findById(id)
        .orElseThrow(() -> new VendaNaoEncontradaException(id));
    }

    
   @Transactional
   public Venda criarVenda(VendaDTO dto){

    if(dto.getClienteId() == null){
        throw new RegraDeNegocioException("Informe o cliente da venda");
    }

    if(dto.getItens() == null || dto.getItens().isEmpty()){
        throw new RegraDeNegocioException("A venda precisa de pelo menos um item");
    }

    for(ItemVendaDTO itemDTO : dto.getItens()){
        if(itemDTO.getProdutoId() == null || itemDTO.getQuantidade() == null || itemDTO.getQuantidade() <= 0){
            throw new RegraDeNegocioException("Cada item precisa de um produto e de quantidade maior que zero");
        }
    }

    Venda venda = new Venda();
    venda.setData(LocalDateTime.now());

    Cliente cliente = clienteRepository.findById(dto.getClienteId())
            .orElseThrow(()-> new ClienteNaoEncontradoException(dto.getClienteId()));

    venda.setCliente(cliente);

    venda.setTotalVenda(BigDecimal.ZERO);

    venda = vendaRepository.save(venda);

    BigDecimal total = BigDecimal.ZERO;

    for(ItemVendaDTO itemDTO : dto.getItens()){

        Produto produto = produtoRepository.findById(itemDTO.getProdutoId())
                .orElseThrow(() ->new ProdutoNaoEncontradoException(itemDTO.getProdutoId()) );

        boolean consignado = produto.getOrigem() == OrigemProduto.CONSIGNADA;

        if(consignado && itemDTO.getQuantidade() != 1){
            throw new RegraDeNegocioException("Produto consignado só pode ser vendido com quantidade 1");
        }

        if(produto.getEstoque() < itemDTO.getQuantidade()){
            throw new EstoqueInsuficienteException();
        }

        BigDecimal subtotal = produto.getPreco()
                .multiply(BigDecimal.valueOf(itemDTO.getQuantidade()));

        total = total.add(subtotal);

        produto.setEstoque(produto.getEstoque() - itemDTO.getQuantidade());
        produtoRepository.save(produto);

        ItemVenda item = new ItemVenda();
        item.setVenda(venda);
        item.setProduto(produto);
        item.setQuantidade(itemDTO.getQuantidade());
        item.setPreco_unitario(produto.getPreco());

        itemVendaRepository.save(item);
        venda.getItens().add(item);

        if(consignado){
            Repasse repasse = new Repasse();
            repasse.setConsignante(produto.getConsignante());
            repasse.setItemVenda(item);
            repasse.setValor(produto.getValorRepasse());
            repasse.setStatus(StatusRepasse.PENDENTE);

            repasseRepository.save(repasse);
        }
    }

    BigDecimal creditoUsado = dto.getCreditoUsado() == null ? BigDecimal.ZERO : dto.getCreditoUsado();

    if(creditoUsado.signum() < 0 || creditoUsado.compareTo(total) > 0){
        throw new RegraDeNegocioException("O crédito usado deve ficar entre zero e o total da venda");
    }

    boolean restaPagar = total.compareTo(creditoUsado) > 0;

    if(restaPagar && dto.getFormaPagamento() == null){
        throw new RegraDeNegocioException("Informe a forma de pagamento");
    }

    if(creditoUsado.signum() > 0){
        creditoService.consumir(venda, creditoUsado);
    }

    venda.setTotalVenda(total);
    venda.setCreditoUsado(creditoUsado);
    venda.setFormaPagamento(restaPagar ? dto.getFormaPagamento() : null);

    return vendaRepository.save(venda);
    }

    @Transactional
    public void cancelarVenda(Long id) {
             Venda venda = vendaRepository.findById(id)
            .orElseThrow(() -> new VendaNaoEncontradaException(id));

    List<Repasse> repasses = repasseRepository.findByItemVendaVendaId(id);

    if(repasses.stream().anyMatch(repasse -> repasse.getStatus() == StatusRepasse.PAGO)){
        throw new VendaComRepassePagoException();
    }

    repasseRepository.deleteAll(repasses);

    if(venda.getCreditoUsado().signum() > 0){
        creditoService.devolver(id);
    }

    List<ItemVenda> itens = itemVendaRepository.findByVendaId(id);

    for(ItemVenda item : itens){

        Produto produto = item.getProduto();

        produto.setEstoque(
                produto.getEstoque() + item.getQuantidade()
        );

        produtoRepository.save(produto);
    }

    itemVendaRepository.deleteAll(itens);
    vendaRepository.delete(venda);
    }



}

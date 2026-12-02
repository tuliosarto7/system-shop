package com.shop.system_shop.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.shop.system_shop.dto.CreditoDTO;
import com.shop.system_shop.dto.CreditoResponse;
import com.shop.system_shop.exception.ClienteNaoEncontradoException;
import com.shop.system_shop.exception.CreditoNaoEncontradoException;
import com.shop.system_shop.exception.RegraDeNegocioException;
import com.shop.system_shop.model.Cliente;
import com.shop.system_shop.model.CreditoLoja;
import com.shop.system_shop.model.UsoCredito;
import com.shop.system_shop.model.Venda;
import com.shop.system_shop.repository.ClienteRepository;
import com.shop.system_shop.repository.CreditoLojaRepository;
import com.shop.system_shop.repository.UsoCreditoRepository;

import jakarta.transaction.Transactional;

@Service
public class CreditoService {

    private static final int VALIDADE_EM_DIAS = 90;

    private final CreditoLojaRepository creditoRepository;
    private final UsoCreditoRepository usoCreditoRepository;
    private final ClienteRepository clienteRepository;

    public CreditoService(
            CreditoLojaRepository creditoRepository,
            UsoCreditoRepository usoCreditoRepository,
            ClienteRepository clienteRepository
    ) {
        this.creditoRepository = creditoRepository;
        this.usoCreditoRepository = usoCreditoRepository;
        this.clienteRepository = clienteRepository;
    }

    public List<CreditoResponse> listarCreditos() {
        return creditoRepository.findAll(Sort.by(Sort.Direction.DESC, "criadoEm")).stream()
                .map(CreditoResponse::de)
                .toList();
    }

    public CreditoResponse lancarCredito(CreditoDTO dto) {
        if (dto.valor() == null || dto.valor().signum() <= 0) {
            throw new RegraDeNegocioException("O valor do crédito deve ser maior que zero");
        }

        if (dto.clienteId() == null) {
            throw new RegraDeNegocioException("Informe o cliente da troca");
        }

        Cliente cliente = clienteRepository.findById(dto.clienteId())
                .orElseThrow(() -> new ClienteNaoEncontradoException(dto.clienteId()));

        LocalDateTime agora = LocalDateTime.now();

        CreditoLoja credito = new CreditoLoja();
        credito.setCliente(cliente);
        credito.setValor(dto.valor());
        credito.setSaldo(dto.valor());
        credito.setObservacao(dto.observacao());
        credito.setCriadoEm(agora);
        credito.setVenceEm(agora.toLocalDate().plusDays(VALIDADE_EM_DIAS));

        return CreditoResponse.de(creditoRepository.save(credito));
    }

    public void excluirCredito(Long id) {
        CreditoLoja credito = creditoRepository.findById(id)
                .orElseThrow(() -> new CreditoNaoEncontradoException(id));

        if (credito.foiUsado()) {
            throw new RegraDeNegocioException("Este crédito já foi usado em uma venda e não pode ser excluído");
        }

        creditoRepository.delete(credito);
    }

    @Transactional
    public void consumir(Venda venda, BigDecimal valor) {
        BigDecimal restante = valor;

        for (CreditoLoja credito : creditoRepository.buscarDisponiveisParaConsumo(venda.getCliente().getId(), LocalDate.now())) {
            if (restante.signum() == 0) {
                break;
            }

            BigDecimal usado = restante.min(credito.getSaldo());
            credito.setSaldo(credito.getSaldo().subtract(usado));
            creditoRepository.save(credito);
            usoCreditoRepository.save(new UsoCredito(venda, credito, usado));

            restante = restante.subtract(usado);
        }

        if (restante.signum() > 0) {
            throw new RegraDeNegocioException("O crédito usado é maior que o saldo válido do cliente");
        }
    }

    @Transactional
    public void devolver(Long vendaId) {
        List<UsoCredito> usos = usoCreditoRepository.findByVendaId(vendaId);

        for (UsoCredito uso : usos) {
            CreditoLoja credito = uso.getCredito();
            credito.setSaldo(credito.getSaldo().add(uso.getValor()));
            creditoRepository.save(credito);
        }

        usoCreditoRepository.deleteAll(usos);
    }
}

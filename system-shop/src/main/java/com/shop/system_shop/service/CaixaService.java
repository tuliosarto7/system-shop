package com.shop.system_shop.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.springframework.stereotype.Service;

import com.shop.system_shop.dto.ResumoCaixaResponse;
import com.shop.system_shop.model.CreditoLoja;
import com.shop.system_shop.model.FormaPagamento;
import com.shop.system_shop.model.Repasse;
import com.shop.system_shop.model.Venda;
import com.shop.system_shop.repository.CreditoLojaRepository;
import com.shop.system_shop.repository.RepasseRepository;
import com.shop.system_shop.repository.VendaRepository;

@Service
public class CaixaService {

    private final VendaRepository vendaRepository;
    private final CreditoLojaRepository creditoRepository;
    private final RepasseRepository repasseRepository;

    public CaixaService(
            VendaRepository vendaRepository,
            CreditoLojaRepository creditoRepository,
            RepasseRepository repasseRepository
    ) {
        this.vendaRepository = vendaRepository;
        this.creditoRepository = creditoRepository;
        this.repasseRepository = repasseRepository;
    }

    public ResumoCaixaResponse resumoDoDia(LocalDate data) {
        LocalDateTime inicio = data.atStartOfDay();
        LocalDateTime fim = data.plusDays(1).atStartOfDay();

        List<Venda> vendas = vendaRepository.findByDataGreaterThanEqualAndDataLessThan(inicio, fim);
        List<CreditoLoja> trocas = creditoRepository.findByCriadoEmGreaterThanEqualAndCriadoEmLessThan(inicio, fim);
        List<Repasse> repasses = repasseRepository.findByPagoEmGreaterThanEqualAndPagoEmLessThan(inicio, fim);

        Map<FormaPagamento, BigDecimal> recebidoPorForma = new EnumMap<>(FormaPagamento.class);
        for (FormaPagamento forma : FormaPagamento.values()) {
            recebidoPorForma.put(forma, BigDecimal.ZERO);
        }
        for (Venda venda : vendas) {
            if (venda.getFormaPagamento() != null) {
                recebidoPorForma.merge(
                        venda.getFormaPagamento(),
                        venda.getTotalVenda().subtract(venda.getCreditoUsado()),
                        BigDecimal::add
                );
            }
        }

        return new ResumoCaixaResponse(
                data,
                vendas.size(),
                somar(vendas, Venda::getTotalVenda),
                recebidoPorForma,
                somar(vendas, Venda::getCreditoUsado),
                trocas.size(),
                somar(trocas, CreditoLoja::getValor),
                repasses.size(),
                somar(repasses, Repasse::getValor)
        );
    }

    private static <T> BigDecimal somar(List<T> itens, Function<T, BigDecimal> valor) {
        return itens.stream().map(valor).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

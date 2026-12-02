package com.shop.system_shop.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.shop.system_shop.dto.RepasseResponse;
import com.shop.system_shop.exception.RegraDeNegocioException;
import com.shop.system_shop.exception.RepasseNaoEncontradoException;
import com.shop.system_shop.model.Repasse;
import com.shop.system_shop.model.StatusRepasse;
import com.shop.system_shop.repository.RepasseRepository;

@Service
public class RepasseService {

    private final RepasseRepository repasseRepository;

    public RepasseService(RepasseRepository repasseRepository) {
        this.repasseRepository = repasseRepository;
    }

    public List<RepasseResponse> listarRepasses() {
        return repasseRepository.findAll().stream()
                .map(RepasseResponse::de)
                .sorted(Comparator.comparing(RepasseResponse::status)
                        .thenComparing(RepasseResponse::vendidoEm, Comparator.reverseOrder()))
                .toList();
    }

    public RepasseResponse pagar(Long id) {
        Repasse repasse = buscarPorId(id);

        if (repasse.getStatus() == StatusRepasse.PAGO) {
            throw new RegraDeNegocioException("Este repasse já está pago");
        }

        repasse.setStatus(StatusRepasse.PAGO);
        repasse.setPagoEm(LocalDateTime.now());

        return RepasseResponse.de(repasseRepository.save(repasse));
    }

    public RepasseResponse desfazerPagamento(Long id) {
        Repasse repasse = buscarPorId(id);

        if (repasse.getStatus() != StatusRepasse.PAGO) {
            throw new RegraDeNegocioException("Este repasse não está pago");
        }

        repasse.setStatus(StatusRepasse.PENDENTE);
        repasse.setPagoEm(null);

        return RepasseResponse.de(repasseRepository.save(repasse));
    }

    private Repasse buscarPorId(Long id) {
        return repasseRepository.findById(id)
                .orElseThrow(() -> new RepasseNaoEncontradoException(id));
    }
}

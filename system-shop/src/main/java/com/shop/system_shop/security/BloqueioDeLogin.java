package com.shop.system_shop.security;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

@Component
public class BloqueioDeLogin {

    public static final int MAXIMO_DE_TENTATIVAS = 5;
    public static final Duration DURACAO = Duration.ofMinutes(15);

    private static final int MAXIMO_DE_CHAVES = 10_000;

    private record Tentativas(int quantidade, Instant ultima) {

        boolean expirou() {
            return ultima.plus(DURACAO).isBefore(Instant.now());
        }
    }

    private final Map<String, Tentativas> tentativasPorOrigem = new ConcurrentHashMap<>();

    public boolean permitirTentativa(String email, String enderecoIp) {
        if (tentativasPorOrigem.size() >= MAXIMO_DE_CHAVES) {
            tentativasPorOrigem.values().removeIf(Tentativas::expirou);
        }
        if (tentativasPorOrigem.size() >= MAXIMO_DE_CHAVES) {
            tentativasPorOrigem.clear();
        }

        Tentativas atuais = tentativasPorOrigem.merge(chave(email, enderecoIp), new Tentativas(1, Instant.now()),
                (anteriores, nova) -> anteriores.expirou()
                        ? nova
                        : new Tentativas(anteriores.quantidade() + 1, nova.ultima()));

        return atuais.quantidade() <= MAXIMO_DE_TENTATIVAS;
    }

    public void limpar(String email, String enderecoIp) {
        tentativasPorOrigem.remove(chave(email, enderecoIp));
    }

    private static String chave(String email, String enderecoIp) {
        return email.trim().toLowerCase(Locale.ROOT) + "|" + enderecoIp;
    }
}

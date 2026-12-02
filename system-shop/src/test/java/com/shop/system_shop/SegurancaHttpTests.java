package com.shop.system_shop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.shop.system_shop.security.BloqueioDeLogin;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("h2")
class SegurancaHttpTests {

    private final HttpClient cliente = HttpClient.newHttpClient();

    @Value("${local.server.port}")
    private int porta;

    @Value("${app.admin.email}")
    private String email;

    @Value("${app.admin.senha}")
    private String senha;

    @Test
    void apiExigeLoginValidaEntradasEBloqueiaTentativasRepetidas() throws Exception {
        assertEquals(401, requisitar("GET", "/api/produto", null, null).statusCode());
        assertEquals(401, requisitar("GET", "/api/produto", "token-invalido", null).statusCode());
        HttpResponse<String> foraDaApi = requisitar("GET", "/produto", null, null);
        assertTrue(foraDaApi.headers().firstValue("Content-Security-Policy").isPresent());

        HttpResponse<String> login = entrar(senha);
        assertEquals(200, login.statusCode());
        String token = login.body().replaceAll(".*\"token\":\"([^\"]+)\".*", "$1");

        HttpResponse<String> produtos = requisitar("GET", "/api/produto", token, null);
        assertEquals(200, produtos.statusCode());
        assertTrue(produtos.headers().firstValue("Content-Security-Policy").orElse("").contains("default-src 'self'"));
        assertEquals("nosniff", produtos.headers().firstValue("X-Content-Type-Options").orElse(""));
        assertEquals("DENY", produtos.headers().firstValue("X-Frame-Options").orElse(""));

        assertEquals(400, requisitar("POST", "/api/venda", token, "{\"clienteId\":1,\"itens\":[]}").statusCode());
        assertEquals(400, requisitar("POST", "/api/venda", token,
                "{\"clienteId\":1,\"itens\":[{\"produtoId\":1,\"quantidade\":-3}]}").statusCode());
        assertEquals(400, requisitar("POST", "/api/produto", token,
                "{\"nome\":\"Body\",\"descricao\":\"\",\"preco\":-1,\"estoque\":1}").statusCode());

        for (int tentativa = 0; tentativa < BloqueioDeLogin.MAXIMO_DE_TENTATIVAS; tentativa++) {
            assertEquals(401, entrar("senha-errada").statusCode());
        }
        assertEquals(429, entrar(senha).statusCode());
    }

    private HttpResponse<String> entrar(String senha) throws IOException, InterruptedException {
        return requisitar("POST", "/api/auth/login", null, "{\"email\":\"" + email + "\",\"senha\":\"" + senha + "\"}");
    }

    private HttpResponse<String> requisitar(String metodo, String caminho, String token, String corpo)
            throws IOException, InterruptedException {
        HttpRequest.Builder requisicao = HttpRequest.newBuilder(URI.create("http://localhost:" + porta + caminho))
                .header("Content-Type", "application/json")
                .method(metodo, corpo == null
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(corpo));

        if (token != null) {
            requisicao.header("Authorization", "Bearer " + token);
        }

        return cliente.send(requisicao.build(), HttpResponse.BodyHandlers.ofString());
    }
}

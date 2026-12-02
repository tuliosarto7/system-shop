package com.shop.system_shop.controller;

import com.shop.system_shop.exception.ApiError;
import com.shop.system_shop.security.BloqueioDeLogin;
import com.shop.system_shop.security.JwtService;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final BloqueioDeLogin bloqueioDeLogin;

    public AuthController(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            BloqueioDeLogin bloqueioDeLogin
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.bloqueioDeLogin = bloqueioDeLogin;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials, HttpServletRequest request) {
        String username = credentials.get("email");
        String password = credentials.get("senha");
        String enderecoIp = request.getRemoteAddr();

        if (username == null || password == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (!bloqueioDeLogin.permitirTentativa(username, enderecoIp)) {
            log.warn("Login recusado por excesso de tentativas a partir de {}", enderecoIp);
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(new ApiError(
                    HttpStatus.TOO_MANY_REQUESTS.value(),
                    "Muitas tentativas de login. Aguarde " + BloqueioDeLogin.DURACAO.toMinutes()
                            + " minutos e tente de novo."));
        }

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password));
        } catch (AuthenticationException e) {
            log.warn("Tentativa de login com credenciais incorretas a partir de {}", enderecoIp);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        bloqueioDeLogin.limpar(username, enderecoIp);
        return ResponseEntity.ok(Map.of("token", jwtService.generateToken(username)));
    }
}

package com.shop.system_shop.config;

import com.shop.system_shop.model.User;
import com.shop.system_shop.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    private static final int TAMANHO_MINIMO_DA_SENHA = 12;

    @Bean
    public CommandLineRunner seedUsers(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.email}") String email,
            @Value("${app.admin.senha}") String senha
    ) {
        return args -> {
            if (userRepository.count() > 0) {
                return;
            }

            if (email.isBlank() || senha.length() < TAMANHO_MINIMO_DA_SENHA) {
                throw new IllegalStateException(
                        "Defina ADMIN_EMAIL e ADMIN_PASSWORD (mínimo de " + TAMANHO_MINIMO_DA_SENHA
                                + " caracteres) para criar o primeiro usuário");
            }

            User admin = new User();
            admin.setNome("Administrador");
            admin.setEmail(email.trim());
            admin.setSenha(passwordEncoder.encode(senha));
            admin.setTipoUser("ADMIN");
            userRepository.save(admin);
        };
    }
}

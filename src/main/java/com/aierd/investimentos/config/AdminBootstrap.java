package com.aierd.investimentos.config;

import com.aierd.investimentos.model.Admin;
import com.aierd.investimentos.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Configuration
public class AdminBootstrap {
    @Bean
    public ApplicationRunner bootstrapAdmin(
        AdminRepository adminRepository,
        PasswordEncoder passwordEncoder,
        @Value("${ADMIN_BOOTSTRAP_EMAIL:}") String email,
        @Value("${ADMIN_BOOTSTRAP_PASSWORD:}") String password,
        @Value("${ADMIN_BOOTSTRAP_NAME:Administrador}") String name
    ) {
        return args -> {
            if (adminRepository.count() > 0) {
                return;
            }
            if (email == null || email.isBlank() || password == null || password.isBlank()) {
                return;
            }
            Admin admin = new Admin();
            admin.setName(name);
            admin.setEmail(email.trim().toLowerCase());
            admin.setPasswordHash(passwordEncoder.encode(password));
            admin.setCreatedAt(LocalDateTime.now());
            adminRepository.save(admin);
        };
    }
}

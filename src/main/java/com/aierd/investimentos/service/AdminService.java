package com.aierd.investimentos.service;

import com.aierd.investimentos.model.Admin;
import com.aierd.investimentos.repository.AdminRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminService {
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(AdminRepository adminRepository, PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Admin authenticate(String email, String rawPassword) {
        String normalizedEmail = email.trim().toLowerCase();
        Admin admin = adminRepository.findByEmail(normalizedEmail)
            .orElseThrow(() -> new IllegalArgumentException("Credenciais inválidas."));
        if (!passwordEncoder.matches(rawPassword, admin.getPasswordHash())) {
            throw new IllegalArgumentException("Credenciais inválidas.");
        }
        return admin;
    }
}

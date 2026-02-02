package com.aierd.investimentos.controller.admin;

import com.aierd.investimentos.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminUserController {
    private final UserRepository userRepository;

    public AdminUserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/admin/usuarios")
    public String list(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "admin/users";
    }
}

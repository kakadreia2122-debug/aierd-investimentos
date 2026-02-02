package com.aierd.investimentos.controller;

import com.aierd.investimentos.model.User;
import com.aierd.investimentos.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {
    public static final String USER_SESSION_KEY = "USER_ID";

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/auth/register")
    public String register(
        @RequestParam String name,
        @RequestParam String email,
        @RequestParam String password,
        @RequestParam(required = false) String phone,
        HttpSession session
    ) {
        try {
            User user = authService.register(name, email, password, phone);
            session.setAttribute(USER_SESSION_KEY, user.getId());
            session.setAttribute("USER_NAME", user.getName());
            return "redirect:/";
        } catch (IllegalArgumentException ex) {
            return "redirect:/cadastro?erro=1";
        }
    }

    @PostMapping("/auth/login")
    public String login(
        @RequestParam String email,
        @RequestParam String password,
        HttpSession session
    ) {
        try {
            User user = authService.login(email, password);
            session.setAttribute(USER_SESSION_KEY, user.getId());
            session.setAttribute("USER_NAME", user.getName());
            return "redirect:/";
        } catch (IllegalArgumentException ex) {
            return "redirect:/login?erro=1";
        }
    }

    @PostMapping("/auth/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}

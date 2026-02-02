package com.aierd.investimentos.controller.admin;

import com.aierd.investimentos.config.AdminAuthInterceptor;
import com.aierd.investimentos.model.Admin;
import com.aierd.investimentos.service.AdminService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdminAuthController {
    private final AdminService adminService;

    public AdminAuthController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/admin/login")
    public String login(Model model) {
        return "admin/login";
    }

    @PostMapping("/admin/login")
    public String doLogin(@RequestParam String email, @RequestParam String password, HttpSession session) {
        try {
            Admin admin = adminService.authenticate(email, password);
            session.setAttribute(AdminAuthInterceptor.ADMIN_SESSION_KEY, admin.getId());
            session.setAttribute("ADMIN_NAME", admin.getName());
            return "redirect:/admin";
        } catch (IllegalArgumentException ex) {
            return "redirect:/admin/login?erro=1";
        }
    }

    @PostMapping("/admin/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/login";
    }
}

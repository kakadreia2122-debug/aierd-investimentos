package com.aierd.investimentos.controller.admin;

import com.aierd.investimentos.repository.OrderRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminOrderController {
    private final OrderRepository orderRepository;

    public AdminOrderController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @GetMapping("/admin/pedidos")
    public String list(Model model) {
        model.addAttribute("orders", orderRepository.findAll());
        return "admin/orders";
    }
}

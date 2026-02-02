package com.aierd.investimentos.controller.admin;

import com.aierd.investimentos.repository.OrderRepository;
import com.aierd.investimentos.repository.ProductRepository;
import com.aierd.investimentos.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;

@Controller
public class AdminDashboardController {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public AdminDashboardController(OrderRepository orderRepository,
                                    ProductRepository productRepository,
                                    UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/admin")
    public String dashboard(Model model) {
        BigDecimal totalSales = orderRepository.findAll().stream()
            .map(o -> o.getTotalAmount())
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("totalSales", totalSales);
        model.addAttribute("recentOrders", orderRepository.findAll().stream().limit(5).toList());
        model.addAttribute("productCount", productRepository.count());
        model.addAttribute("userCount", userRepository.count());
        return "admin/dashboard";
    }
}

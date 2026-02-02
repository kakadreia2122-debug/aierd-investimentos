package com.aierd.investimentos.controller;

import com.aierd.investimentos.model.Product;
import com.aierd.investimentos.service.CategoryService;
import com.aierd.investimentos.service.ProductService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Controller
public class PageController {
    private final ProductService productService;
    private final CategoryService categoryService;

    @Value("${app.store.name:Aierd Investimentos}")
    private String storeName;

    public PageController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<Product> products = productService.findActive();
        model.addAttribute("storeName", storeName);
        model.addAttribute("products", products.stream().limit(6).toList());
        model.addAttribute("categories", categoryService.findAll());
        return "home";
    }

    @GetMapping("/sobre")
    public String about(Model model) {
        model.addAttribute("storeName", storeName);
        return "about";
    }

    @GetMapping("/catalogo")
    public String catalog(Model model) {
        var products = productService.findActive();
        model.addAttribute("storeName", storeName);
        model.addAttribute("products", products);
        model.addAttribute("categories", categoryService.findAll());
        if (products.isEmpty()) {
            model.addAttribute("minPrice", 0);
            model.addAttribute("maxPrice", 0);
        } else {
            var minPrice = products.stream().map(p -> p.getPrice()).min(java.math.BigDecimal::compareTo).orElse(java.math.BigDecimal.ZERO);
            var maxPrice = products.stream().map(p -> p.getPrice()).max(java.math.BigDecimal::compareTo).orElse(java.math.BigDecimal.ZERO);
            model.addAttribute("minPrice", minPrice);
            model.addAttribute("maxPrice", maxPrice);
        }
        return "catalog";
    }

    @GetMapping("/produto/{id}")
    public String product(@PathVariable Long id, Model model) {
        model.addAttribute("storeName", storeName);
        model.addAttribute("product", productService.findById(id));
        model.addAttribute("products", productService.findActive());
        return "product";
    }

    @GetMapping("/carrinho")
    public String cart(Model model) {
        model.addAttribute("storeName", storeName);
        return "cart";
    }

    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("storeName", storeName);
        return "login";
    }

    @GetMapping("/cadastro")
    public String register(Model model) {
        model.addAttribute("storeName", storeName);
        return "register";
    }

    @GetMapping("/pedido/confirmado")
    public String orderConfirmed(Model model) {
        model.addAttribute("storeName", storeName);
        return "order-confirmed";
    }

    @GetMapping("/pagamento/pix")
    public String pixPayment(Model model) {
        model.addAttribute("storeName", storeName);
        return "pix-payment";
    }
}
